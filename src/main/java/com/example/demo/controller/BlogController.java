package com.example.demo.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.BlogRequest;
import com.example.demo.dto.BlogResponse;
import com.example.demo.kafka.BlogKafkaConsumer;
import com.example.demo.repository.BlogRepository;
import com.example.demo.service.BlogService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Blog API", description = "Quản lý bài viết, phân trang, thống kê Collections & Kafka")
@RestController
@RequestMapping("/api/blogs")
public class BlogController {
    private final BlogService blogService;
    private final BlogKafkaConsumer blogKafkaConsumer;

    @Autowired
    public BlogController(BlogService blogService, BlogKafkaConsumer blogKafkaConsumer) {
        this.blogService = blogService;
        this.blogKafkaConsumer = blogKafkaConsumer;
    }

    @GetMapping
    public List<BlogResponse> getAllBlogs() {
        return blogService.getAllBlogs();
    }

    @Operation(summary = "Lấy chi tiết 1 bài viết (có Redis Cache TTL 60s + tăng lượt xem)")
    @GetMapping("/{id}")
    public ResponseEntity<BlogResponse> getBlogById(@PathVariable Long id) {
        return ResponseEntity.ok(blogService.getBlogById(id));
    }

    @Operation(summary = "Lấy Top bài viết xem nhiều nhất từ Redis ZSet")
    @GetMapping("/top-viewed")
    public ResponseEntity<Map<String, Double>> getTopViewedBlogs(@RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(blogService.getTopViewedBlogs(limit));
    }

    @Operation(summary = "Phân trang & sắp xếp danh sách bài viết")
    @GetMapping("/page")
    public ResponseEntity<Page<BlogResponse>> getBlogsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return ResponseEntity.ok(blogService.getBlogsPaginated(page, size, sortBy, direction));
    }

    @Operation(summary = "Đếm tổng số bài viết (hoặc theo tác giả) bằng SQL COUNT(*)")
    @GetMapping("/count")
    public ResponseEntity<Long> countBlogs(@RequestParam(required = false) String author) {
        return ResponseEntity.ok(blogService.countBlogs(author));
    }

    @GetMapping("/stats")
    public ResponseEntity<List<BlogRepository.AuthorBlogCount>> getBlogStats() {
        return ResponseEntity.ok(blogService.countBlogsByAuthor());
    }

    @GetMapping("/stats/top-authors")
    public ResponseEntity<List<BlogRepository.AuthorBlogCount>> getTopAuthors(
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(blogService.getTopAuthors(limit));
    }

    @GetMapping("/stats/by-date")
    public ResponseEntity<Map<LocalDate, Long>> getBlogStatsByDate() {
        return ResponseEntity.ok(blogService.countBlogsByDate());
    }

    // 1. ArrayList: Tìm kiếm bài viết theo từ khóa
    @GetMapping("/search")
    public ResponseEntity<List<BlogResponse>> searchBlogs(@RequestParam(defaultValue = "") String keyword) {
        return ResponseEntity.ok(blogService.searchBlogs(keyword));
    }

    // 2. LinkedList: Xem chi tiết & trả về 5 bài xem gần nhất (mới nhất lên đầu)
    @GetMapping("/{id}/view")
    public ResponseEntity<List<BlogResponse>> viewBlogAndGetRecent(@PathVariable Long id) {
        return ResponseEntity.ok(blogService.viewBlogAndGetRecent(id));
    }

    // 3. HashSet: Nhận danh sách ID (có thể trùng), lọc trùng rồi mới query DB
    @Operation(summary = "Lấy danh sách bài viết theo danh sách ID (lọc trùng bằng HashSet)")
    @PostMapping("/by-ids")
    public ResponseEntity<List<BlogResponse>> getBlogsByIds(@RequestBody List<Long> ids) {
        return ResponseEntity.ok(blogService.getBlogsByIds(ids));
    }

    // 4. LinkedHashSet: Lấy tác giả không trùng, giữ thứ tự bài mới nhất đứng đầu
    @GetMapping("/authors/recent")
    public ResponseEntity<Set<String>> getRecentAuthors() {
        return ResponseEntity.ok(blogService.getRecentAuthors());
    }

    // 5. TreeSet: Lấy tác giả không trùng, tự động sort A -> Z
    @GetMapping("/authors/sorted")
    public ResponseEntity<Set<String>> getSortedAuthors() {
        return ResponseEntity.ok(blogService.getSortedAuthors());
    }

    @Operation(summary = "Xuất danh sách Blog ra file Excel (.xlsx)")
    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportBlogsExcel() throws IOException {
        byte[] excelBytes = blogService.exportBlogsToExcel();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"blogs.xlsx\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelBytes);
    }

    @GetMapping("/kafka/messages")
    public ResponseEntity<List<String>> getKafkaMessages() {
        return ResponseEntity.ok(blogKafkaConsumer.getReceivedMessages());
    }

    @Operation(summary = "Tạo bài viết mới (tự động bắn event lên Aiven Kafka)")
    @PostMapping
    public ResponseEntity<BlogResponse> createBlog(@RequestBody BlogRequest request) {
        BlogResponse created = blogService.createBlog(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BlogResponse> updateBlog(@PathVariable Long id, @RequestBody BlogRequest request) {
        BlogResponse updated = blogService.updateBlog(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBlog(@PathVariable Long id) {
        blogService.deleteBlog(id);
        return ResponseEntity.noContent().build();
    }

}
