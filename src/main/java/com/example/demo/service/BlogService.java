package com.example.demo.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.BlogRequest;
import com.example.demo.dto.BlogResponse;
import com.example.demo.entity.Blog;
import com.example.demo.entity.User;
import com.example.demo.kafka.BlogKafkaProducer;
import com.example.demo.repository.BlogRepository;

import tools.jackson.databind.ObjectMapper;

@Service
public class BlogService {

	private static final Logger log = LoggerFactory.getLogger(BlogService.class);
	private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "title", "author", "createdAt");

	// Tiền tố tên key và thời gian sống (TTL) của cache trên Redis
	private static final String BLOG_CACHE_PREFIX = "blog:detail:";
	private static final String BLOG_VIEW_PREFIX = "blog:view:";
	private static final String BLOG_RANKING_KEY = "blog:ranking";
	private static final Duration BLOG_CACHE_TTL = Duration.ofSeconds(60);

	private final BlogRepository blogRepository;
	private final UserService userService;
	private final BlogKafkaProducer blogKafkaProducer;
	private final StringRedisTemplate redisTemplate; // Công cụ gửi lệnh (GET/SET/INCR/ZSet) sang Redis
	private final ObjectMapper objectMapper;         // Chuyển đổi Object Java <-> chuỗi JSON để lưu Redis
	private final LinkedList<BlogResponse> recentViewedBlogs = new LinkedList<>();

	public BlogService(BlogRepository blogRepository, UserService userService,
			BlogKafkaProducer blogKafkaProducer, StringRedisTemplate redisTemplate,
			ObjectMapper objectMapper) {
		this.blogRepository = blogRepository;
		this.userService = userService;
		this.blogKafkaProducer = blogKafkaProducer;
		this.redisTemplate = redisTemplate;
		this.objectMapper = objectMapper;
	}

	// Cache-Aside + TTL 60s + tự động đếm lượt xem & xếp hạng Top View trên Redis
	public BlogResponse getBlogById(Long id) {
		String cacheKey = BLOG_CACHE_PREFIX + id;        // Tạo key, vd: "blog:detail:1"
		BlogResponse response = readFromCache(cacheKey); // Bước 1: Hỏi Redis trước

		if (response != null) {
			// Cache HIT: có sẵn trong Redis -> trả về luôn, không cần query PostgreSQL
			log.info(">>> [Redis HIT] Lấy blog id={} từ Redis (không query PostgreSQL)", id);
		} else {
			// Cache MISS: chưa có hoặc hết TTL -> xuống PostgreSQL lấy rồi lưu lại vào Redis
			log.info(">>> [Redis MISS] Query blog id={} từ PostgreSQL rồi lưu Redis (TTL 60s)", id);
			response = toResponse(findBlogOrThrow(id));
			writeToCache(cacheKey, response);
		}

		recordViewInRedis(id); // Cộng +1 lượt xem và +1 điểm bảng xếp hạng
		return response;
	}

	// Lấy Top bài viết xem nhiều nhất từ Redis Sorted Set (ZSet)
	public Map<String, Double> getTopViewedBlogs(int limit) {
		int safeLimit = Math.min(Math.max(1, limit), 20); // Giới hạn tối đa 20 bài
		// Tương đương lệnh Redis: ZREVRANGE blog:ranking 0 (limit-1) WITHSCORES (xếp điểm cao -> thấp)
		Set<ZSetOperations.TypedTuple<String>> topEntries =
				redisTemplate.opsForZSet().reverseRangeWithScores(BLOG_RANKING_KEY, 0, safeLimit - 1L);

		// Dùng LinkedHashMap để giữ đúng thứ tự hạng 1 -> hạng 2 -> hạng 3 khi trả JSON
		Map<String, Double> ranking = new LinkedHashMap<>();
		if (topEntries != null) {
			for (ZSetOperations.TypedTuple<String> entry : topEntries) {
				if (entry.getValue() != null && entry.getScore() != null) {
					ranking.put(entry.getValue(), entry.getScore());
				}
			}
		}
		return ranking;
	}

	public List<BlogResponse> getAllBlogs() {
		return blogRepository.findAll()
				.stream()
				.map(this::toResponse)
				.toList();
	}

	public Page<BlogResponse> getBlogsPaginated(int page, int size, String sortBy, String direction) {
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(1, size), 50);
		String safeSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "id";

		Sort sort = "desc".equalsIgnoreCase(direction)
				? Sort.by(safeSortBy).descending()
				: Sort.by(safeSortBy).ascending();
		Pageable pageable = PageRequest.of(safePage, safeSize, sort);

		return blogRepository.findAll(pageable).map(this::toResponse);
	}

	public BlogResponse updateBlog(Long id, BlogRequest request) {
		Blog blog = findBlogOrThrow(id);
		applyBlogFields(blog, request);
		blog.setCreatedAt(LocalDateTime.now());
		System.out.println("========== BLOG ==========");
		System.out.println(blog);

		Blog updated = blogRepository.save(blog);
		evictBlogCache(id); // Xóa cache cũ trong Redis để lần đọc sau lấy dữ liệu mới từ DB
		return toResponse(updated);
	}

	public void deleteBlog(Long id) {
		if (!blogRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Blog not found with id: " + id);
		}
		blogRepository.deleteById(id);
		evictBlogCache(id);                                               // Xóa cache chi tiết bài viết
		redisTemplate.delete(BLOG_VIEW_PREFIX + id);                      // Xóa key đếm lượt xem
		redisTemplate.opsForZSet().remove(BLOG_RANKING_KEY, "blog:" + id); // Gỡ khỏi bảng xếp hạng Top View
	}

	public BlogResponse createBlog(BlogRequest request) {
		Blog blog = new Blog();
		applyBlogFields(blog, request);
		blog.setCreatedAt(LocalDateTime.now());

		Blog created = blogRepository.save(blog);
		BlogResponse response = toResponse(created);
		blogKafkaProducer.sendBlogCreated(response);
		return response;
	}

	public List<BlogResponse> getBlogsByUserId(Long userId) {
		userService.findUserOrThrow(userId);
		return blogRepository.findByUserId(userId)
				.stream()
				.map(this::toResponse)
				.toList();
	}

	// DB tự chạy SELECT COUNT(*) rồi trả về đúng 1 số long (không tải dữ liệu về Java)
	public long countBlogs(String author) {
		if (author == null || author.isBlank()) {
			return blogRepository.count();
		}
		return blogRepository.countByAuthorIgnoreCase(author.trim());
	}

	// Đếm số bài viết theo tác giả bằng SQL GROUP BY + COUNT(*), trả thẳng List không cần Map/for
	public List<BlogRepository.AuthorBlogCount> countBlogsByAuthor() {
		return blogRepository.countBlogsByAuthorInDb();
	}

	// SQL tự GROUP BY + ORDER BY DESC + LIMIT lấy thẳng Top N tác giả, bỏ hoàn toàn LinkedHashMap & vòng for
	public List<BlogRepository.AuthorBlogCount> getTopAuthors(int limit) {
		int safeLimit = Math.min(Math.max(1, limit), 20);
		return blogRepository.findTopAuthorsInDb(safeLimit);
	}

	// TreeMap: Tự động sắp xếp theo Key (ngày tăng dần từ cũ -> mới)
	public Map<LocalDate, Long> countBlogsByDate() {
		List<Blog> blogs = blogRepository.findAll();

		Map<LocalDate, Long> statsByDate = new TreeMap<>();
		for (Blog blog : blogs) {
			if (blog.getCreatedAt() != null) {
				LocalDate date = blog.getCreatedAt().toLocalDate();
				statsByDate.put(date, statsByDate.getOrDefault(date, 0L) + 1);
			}
		}
		return statsByDate;
	}

	// 1. ArrayList: Tìm kiếm bài viết theo từ khóa và gom kết quả vào danh sách động
	public List<BlogResponse> searchBlogs(String keyword) {
		List<BlogResponse> matched = new ArrayList<>();
		String normalizedKeyword = (keyword != null) ? keyword.trim().toLowerCase() : "";

		for (Blog blog : blogRepository.findAll()) {
			boolean titleMatch = blog.getTitle() != null && blog.getTitle().toLowerCase().contains(normalizedKeyword);
			boolean contentMatch = blog.getContent() != null && blog.getContent().toLowerCase().contains(normalizedKeyword);
			if (normalizedKeyword.isEmpty() || titleMatch || contentMatch) {
				matched.add(toResponse(blog));
			}
		}
		return matched;
	}

	// 2. LinkedList: Lưu tối đa 5 bài vừa xem gần nhất (chèn đầu addFirst, xóa cuối removeLast)
	public List<BlogResponse> viewBlogAndGetRecent(Long id) {
		Blog blog = findBlogOrThrow(id);
		BlogResponse viewed = toResponse(blog);

		synchronized (recentViewedBlogs) {
			recentViewedBlogs.removeIf(item -> item.getId().equals(id));
			recentViewedBlogs.addFirst(viewed);
			if (recentViewedBlogs.size() > 5) {
				recentViewedBlogs.removeLast();
			}
			return new ArrayList<>(recentViewedBlogs);
		}
	}

	// 3. HashSet: Loại bỏ ID trùng lặp trước khi query DB bằng findAllById
	public List<BlogResponse> getBlogsByIds(List<Long> ids) {
		if (ids == null || ids.isEmpty()) {
			return List.of();
		}
		Set<Long> uniqueIds = new HashSet<>(ids);
		return blogRepository.findAllById(uniqueIds)
				.stream()
				.map(this::toResponse)
				.toList();
	}

	// 4. LinkedHashSet: Lọc trùng tác giả nhưng vẫn giữ nguyên thứ tự bài mới đăng nhất đứng đầu
	public Set<String> getRecentAuthors() {
		return collectAuthors(blogRepository.findAllByOrderByCreatedAtDesc(), new LinkedHashSet<>());
	}

	// 5. TreeSet: Lọc trùng tác giả và tự động sắp xếp A -> Z
	public Set<String> getSortedAuthors() {
		return collectAuthors(blogRepository.findAll(), new TreeSet<>());
	}

	private Set<String> collectAuthors(List<Blog> blogs, Set<String> target) {
		for (Blog blog : blogs) {
			if (blog.getAuthor() != null && !blog.getAuthor().isBlank()) {
				target.add(blog.getAuthor());
			}
		}
		return target;
	}

	private Blog findBlogOrThrow(Long id) {
		return blogRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Blog not found with id: " + id));
	}

	private void applyBlogFields(Blog blog, BlogRequest request) {
		blog.setTitle(request.getTitle());
		blog.setContent(request.getContent());
		blog.setAuthor(request.getAuthor());

		if (request.getUserId() != null) {
			User user = userService.findUserOrThrow(request.getUserId());
			blog.setUser(user);
			if (request.getAuthor() == null || request.getAuthor().isBlank()) {
				blog.setAuthor(user.getName());
			}
		}
	}

	private BlogResponse toResponse(Blog blog) {
		User user = blog.getUser();
		return new BlogResponse(
				blog.getId(),
				blog.getTitle(),
				blog.getContent(),
				blog.getAuthor(),
				blog.getCreatedAt() != null ? blog.getCreatedAt().toString() : null,
				user != null ? user.getId() : null,
				user != null ? user.getName() : null);
	}

	// Xuất toàn bộ danh sách Blog ra file Excel (.xlsx) dưới dạng mảng byte[]
	public byte[] exportBlogsToExcel() throws IOException {
		List<BlogResponse> blogs = getAllBlogs();
		String[] headers = {"ID", "Tiêu đề", "Nội dung", "Tác giả", "Ngày tạo", "User ID", "Tên User"};

		try (Workbook workbook = new XSSFWorkbook();
				ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			Sheet sheet = workbook.createSheet("Blogs");

			CellStyle headerStyle = workbook.createCellStyle();
			Font headerFont = workbook.createFont();
			headerFont.setBold(true);
			headerStyle.setFont(headerFont);

			Row headerRow = sheet.createRow(0);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = headerRow.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
			}

			int rowIdx = 1;
			for (BlogResponse blog : blogs) {
				Row row = sheet.createRow(rowIdx++);
				row.createCell(0).setCellValue(blog.getId() != null ? blog.getId() : 0);
				row.createCell(1).setCellValue(nullToEmpty(blog.getTitle()));
				row.createCell(2).setCellValue(nullToEmpty(blog.getContent()));
				row.createCell(3).setCellValue(nullToEmpty(blog.getAuthor()));
				row.createCell(4).setCellValue(nullToEmpty(blog.getCreatedAt()));
				row.createCell(5).setCellValue(blog.getUserId() != null ? String.valueOf(blog.getUserId()) : "");
				row.createCell(6).setCellValue(nullToEmpty(blog.getUserName()));
			}

			for (int i = 0; i < headers.length; i++) {
				sheet.autoSizeColumn(i);
			}

			workbook.write(out);
			return out.toByteArray();
		}
	}

	private String nullToEmpty(String value) {
		return value != null ? value : "";
	}

	// Đọc chuỗi JSON từ Redis rồi chuyển ngược lại thành BlogResponse (lỗi thì fallback trả null)
	private BlogResponse readFromCache(String cacheKey) {
		try {
			String cachedJson = redisTemplate.opsForValue().get(cacheKey); // Lệnh Redis: GET cacheKey
			log.info(">>> [Redis DATA] key={}, value={}", cacheKey, cachedJson);
			return cachedJson != null ? objectMapper.readValue(cachedJson, BlogResponse.class) : null;
		} catch (Exception ex) {
			log.warn("Lỗi đọc cache Redis key={}: {}", cacheKey, ex.getMessage());
			return null;
		}
	}

	// Chuyển BlogResponse thành chuỗi JSON rồi lưu vào Redis kèm TTL 60 giây
	private void writeToCache(String cacheKey, BlogResponse response) {
		try {
			String json = objectMapper.writeValueAsString(response);
			redisTemplate.opsForValue().set(cacheKey, json, BLOG_CACHE_TTL); // Lệnh Redis: SET cacheKey json EX 60
			log.info(">>> [Redis SAVE] key={}, ttl={}s, value={}", cacheKey, BLOG_CACHE_TTL.getSeconds(), json);
		} catch (Exception ex) {
			log.warn("Lỗi ghi cache Redis key={}: {}", cacheKey, ex.getMessage());
		}
	}

	// Xóa key cache chi tiết bài viết khi có thay đổi (Cache Invalidation)
	private void evictBlogCache(Long id) {
		redisTemplate.delete(BLOG_CACHE_PREFIX + id); // Lệnh Redis: DEL blog:detail:{id}
		log.info(">>> [Redis EVICT] Đã xóa cache {}", BLOG_CACHE_PREFIX + id);
	}

	// Tăng bộ đếm lượt xem và cộng +1 điểm vào bảng xếp hạng Sorted Set
	private void recordViewInRedis(Long id) {
		Long views = redisTemplate.opsForValue().increment(BLOG_VIEW_PREFIX + id);              // INCR blog:view:{id}
		Double score = redisTemplate.opsForZSet().incrementScore(BLOG_RANKING_KEY, "blog:" + id, 1); // ZINCRBY blog:ranking 1 "blog:{id}"
		log.info(">>> [Redis VIEW] blogId={}, views={}, rankingScore={}", id, views, score);
	}
}