# Hướng Dẫn Toàn Tập: Java, Spring Boot & Xây Dựng RESTful API (Ví Dụ `Blog` & `User`)

Tài liệu này tổng hợp đầy đủ lý thuyết cốt lõi, use case thực tế và code mẫu xuyên suốt cho một **RESTful API chuẩn bằng Java + Spring Boot** — lấy ví dụ thực tế từ hệ thống **`Blog` & `User`** (không dùng `Product`).

---

## Mục Lục
1. [Kiến trúc & Luồng hoạt động RESTful API](#1-kiến-trúc--luồng-hoạt-động-restful-api)
2. [Set up Project & Tạo CRUD `Blog` cơ bản (Bước 1 → Bước 9)](#2-set-up-project--tạo-crud-blog-cơ-bản)
3. [DTO (Request & Response) — Lý thuyết & Tại sao bắt buộc dùng](#3-dto-request--response--lý-thuyết--tại-sao-bắt-buộc-dùng)
4. [Log & Debug trong Java (`println`, `SLF4J`, `toString()`, DevTools)](#4-log--debug-trong-java)
5. [Nối bảng JPA (`User` ↔ `Blog`: `@OneToMany` & `@ManyToOne`)](#5-nối-bảng-jpa-user--blog-onetomany--manytoone)
6. [Phân trang (`Pageable`), Sắp xếp & Tìm kiếm (`Search`)](#6-phân-trang-pageable-sắp-xếp--tìm-kiếm-search)
7. [Java Collections Thực Chiến (`List`, `Set`, `Map`) theo từng API `Blog`](#7-java-collections-thực-chiến-list-set-map-theo-từng-api-blog)
8. [Xử lý lỗi (Exception Handling) & Cách đọc Stack Trace](#8-xử-lý-lỗi-exception-handling--cách-đọc-stack-trace)
9. [Dependency Injection (DI) & IoC trong Java / Spring Boot](#9-dependency-injection-di--ioc-trong-java--spring-boot)
10. [Apache Kafka trong Spring Boot (Lý thuyết + Set up Aiven SSL)](#10-apache-kafka-trong-spring-boot-lý-thuyết--set-up-aiven-ssl)
11. [Redis Cache trong Spring Boot (Lý thuyết + Set up + Code ví dụ `Blog`)](#11-redis-cache-trong-spring-boot-lý-thuyết--set-up--code-ví-dụ-blog)
12. [Syntax SQL Thực Chiến (PostgreSQL trên `blog` & `users`)](#12-syntax-sql-thực-chiến-postgresql-trên-blog--users)
13. [API Gateway & Lộ trình học tiếp lên Junior Java](#13-api-gateway--lộ-trình-học-tiếp-lên-junior-java)

---

## 1. Kiến trúc & Luồng hoạt động RESTful API

Spring Boot thường chia code theo **Layered Architecture (Kiến trúc phân tầng)**:

```text
Client (Postman / Frontend / curl)
   │  HTTP Request (JSON)
   ▼
Controller (@RestController)     ── Nhận URL, @PathVariable, @RequestParam, @RequestBody (Request DTO)
   │                                Trả về HTTP Status Code + Response DTO
   ▼
Service (@Service)               ── Xử lý nghiệp vụ, kiểm tra lỗi, chuyển đổi DTO <-> Entity
   │
   ▼
Repository (JpaRepository)       ── Sinh câu SQL giao tiếp Database
   │
   ▼
Database (PostgreSQL)            ── Lưu bảng dữ liệu (ánh xạ qua @Entity)
```

---

## 2. Set up Project & Tạo CRUD `Blog` cơ bản

### Bước 1: Chuẩn bị môi trường
- **JDK 17 hoặc 21** (bản LTS). Kiểm tra bằng `java -version`.
- **IDE:** IntelliJ IDEA hoặc VS Code (*Extension Pack for Java* + *Spring Boot Extension Pack*).
- **Database:** PostgreSQL + công cụ xem DB (DBeaver / pgAdmin).
- **Test API:** Postman hoặc `curl`.

### Bước 2: Khởi tạo Project trên [start.spring.io](https://start.spring.io)
- **Project:** `Gradle - Groovy` (hoặc `Maven`) | **Language:** `Java` | **Java:** `21`
- **Dependencies cốt lõi:**
  1. `Spring Web` (`spring-boot-starter-webmvc`) — tạo REST API + nhúng sẵn Tomcat.
  2. `Spring Data JPA` (`spring-boot-starter-data-jpa`) — thao tác DB qua Hibernate/JPA.
  3. `PostgreSQL Driver` (`postgresql`) — kết nối PostgreSQL.
  4. `Spring Boot DevTools` (`spring-boot-devtools`) — tự restart app khi file `.class` thay đổi.
  5. *(Khuyên dùng khi làm Production)* `Validation` (`spring-boot-starter-validation`) — dùng `@Valid`, `@NotBlank`.

### Bước 3: Cấu trúc thư mục chuẩn
```text
src/main/java/com/example/demo/
├── DemoApplication.java
├── controller/
│   ├── BlogController.java
│   └── UserController.java
├── dto/
│   ├── BlogRequest.java
│   ├── BlogResponse.java
│   ├── UserRequest.java
│   └── UserResponse.java
├── entity/
│   ├── Blog.java
│   └── User.java
├── repository/
│   ├── BlogRepository.java
│   └── UserRepository.java
└── service/
    ├── BlogService.java
    └── UserService.java
```

### Bước 4: Cấu hình Database (`src/main/resources/application.properties`)
```properties
spring.application.name=demo
server.port=8080

spring.datasource.url=jdbc:postgresql://localhost:5432/demo_db
spring.datasource.username=demo_user
spring.datasource.password=demo_password
spring.datasource.driver-class-name=org.postgresql.Driver

# update: tự tạo/cập nhật bảng theo @Entity (chỉ dùng cho dev; production dùng Flyway/Liquibase)
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

### Bước 5: Tạo Entity `Blog` (`entity/Blog.java`)
```java
package com.example.demo.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "blog")
public class Blog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String content;
    private String author;
    private LocalDateTime createdAt;

    public Blog() {}

    // Getters & Setters...

    // Override toString() để khi println(blog) ra nội dung thay vì Blog@2a3cce68
    @Override
    public String toString() {
        return "Blog{id=" + id + ", title='" + title + "', author='" + author + "', createdAt=" + createdAt + "}";
    }
}
```

### Bước 6: Tạo Repository (`repository/BlogRepository.java`)
Chỉ cần kế thừa `JpaRepository<Blog, Long>` là có sẵn `findAll()`, `findById()`, `save()`, `deleteById()`, `existsById()`, `findAll(Pageable)`...
```java
package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.demo.entity.Blog;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Long> {
}
```

### Bước 7: Tạo `BlogService` (`service/BlogService.java`)
```java
@Service
public class BlogService {

    private final BlogRepository blogRepository;

    // Constructor Injection (khuyên dùng)
    public BlogService(BlogRepository blogRepository) {
        this.blogRepository = blogRepository;
    }

    public List<BlogResponse> getAllBlogs() {
        return blogRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public BlogResponse createBlog(BlogRequest request) {
        Blog blog = new Blog();
        blog.setTitle(request.getTitle());
        blog.setContent(request.getContent());
        blog.setAuthor(request.getAuthor());
        blog.setCreatedAt(LocalDateTime.now()); // Lấy ngày giờ hiện tại của server

        Blog created = blogRepository.save(blog);
        return toResponse(created);
    }

    public BlogResponse updateBlog(Long id, BlogRequest request) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Blog not found with id: " + id));

        blog.setTitle(request.getTitle());
        blog.setContent(request.getContent());
        blog.setAuthor(request.getAuthor());
        // Lưu ý: thực tế khi update nên giữ nguyên createdAt gốc và cập nhật field updatedAt riêng

        return toResponse(blogRepository.save(blog));
    }

    public void deleteBlog(Long id) {
        if (!blogRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Blog not found with id: " + id);
        }
        blogRepository.deleteById(id);
    }

    private BlogResponse toResponse(Blog blog) {
        return new BlogResponse(
                blog.getId(),
                blog.getTitle(),
                blog.getContent(),
                blog.getAuthor(),
                blog.getCreatedAt() != null ? blog.getCreatedAt().toString() : null);
    }
}
```

### Bước 8: Tạo `BlogController` (`controller/BlogController.java`)
| Hành động | HTTP Method | URL | Status Code chuẩn |
| :--- | :--- | :--- | :--- |
| Lấy danh sách | `GET` | `/api/blogs` | `200 OK` |
| Tạo mới | `POST` | `/api/blogs` | `201 Created` |
| Cập nhật | `PUT` | `/api/blogs/{id}` | `200 OK` |
| Xóa | `DELETE` | `/api/blogs/{id}` | `204 No Content` |

```java
@RestController
@RequestMapping("/api/blogs")
public class BlogController {

    private final BlogService blogService;

    public BlogController(BlogService blogService) {
        this.blogService = blogService;
    }

    @GetMapping
    public List<BlogResponse> getAllBlogs() {
        return blogService.getAllBlogs();
    }

    @PostMapping
    public ResponseEntity<BlogResponse> createBlog(@RequestBody BlogRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(blogService.createBlog(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BlogResponse> updateBlog(@PathVariable Long id, @RequestBody BlogRequest request) {
        return ResponseEntity.ok(blogService.updateBlog(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBlog(@PathVariable Long id) {
        blogService.deleteBlog(id);
        return ResponseEntity.noContent().build();
    }
}
```

### Bước 9: Chạy & Test API
- Chạy app: `./gradlew bootRun` (Gradle) hoặc `./mvnw spring-boot:run` (Maven).
- **Lưu ý khi test `POST`/`PUT` bằng Postman:**
  - Nếu dùng `@RequestBody` mà để `Body = none` → Spring chặn ngay từ ngoài với lỗi **`400 Bad Request`** (`Required request body is missing`), code trong Service sẽ không chạy.
  - Phải chọn **Body → `raw` → `JSON`** (nếu quên đổi `Text` sang `JSON` sẽ bị lỗi **`415 Unsupported Media Type`**).
- Test nhanh bằng `curl`:
  ```bash
  curl -X POST http://localhost:8080/api/blogs \
    -H "Content-Type: application/json" \
    -d '{"title": "Học Spring Boot", "content": "Nội dung bài viết", "author": "Phú"}'
  ```

---

## 3. DTO (Request & Response) — Lý thuyết & Tại sao bắt buộc dùng

**DTO (Data Transfer Object)** là các class trung gian chuyên để **nhận đầu vào (`BlogRequest`)** và **trả đầu ra (`BlogResponse`)**, tách biệt khỏi Entity (`Blog`) ánh xạ bảng DB.

### Tại sao không dùng thẳng Entity `Blog` cho gọn?
1. **Kiểm soát đầu vào (Tránh lỗ hổng Mass Assignment):**
   - `BlogRequest` chỉ nên chứa `title`, `content`, `author` (và `userId` nếu gắn tác giả) — **không chứa `id` hay `createdAt`**, tránh việc client cố tình gửi JSON có `"id": 1` để ghi đè dữ liệu hoặc giả mạo thời gian tạo.
2. **Kiểm soát đầu ra & Format dữ liệu:**
   - `BlogResponse` có thể **ẩn** các field nhạy cảm (như `password` của `User`), **thêm** field tính toán hoặc **đổi kiểu dữ liệu** (vd: trong `Blog`, `createdAt` là `LocalDateTime`, còn `BlogResponse` có thể format sang `String`).
3. **Tránh lỗi lặp vô tận khi nối bảng:**
   - Nếu trả thẳng Entity có `@OneToMany` / `@ManyToOne` (`User` ↔ `Blog`), Jackson sẽ serialize `User -> blogs -> user -> blogs -> ...` đến khi nổ `StackOverflowError`. Dùng DTO cắt đứt vòng lặp này.

### Tại sao trong code không thấy `new BlogRequest(...)` mà nó vẫn chạy?
- Khi nhận `@RequestBody BlogRequest request`, thư viện Jackson của Spring sẽ **tự gọi constructor rỗng `BlogRequest()`** rồi gọi các hàm `setTitle()`, `setContent()`... để đổ JSON từ Postman vào object `request`.
- Do đó, constructor rỗng là **bắt buộc**, còn constructor đầy đủ tham số chỉ phục vụ lúc tự tạo object trong code/test.
- **Mẹo Java 17+:** Với `BlogResponse` chỉ để đọc, có thể viết gọn bằng `record`:
  ```java
  public record BlogResponse(Long id, String title, String content, String author, String createdAt) {}
  ```

---

## 4. Log & Debug trong Java

### 1. Tương đương `console.log` của JavaScript
- **Test nhanh tại chỗ:** `System.out.println(blog);` (gõ tắt `sout` trong IDE).
- **Chuẩn đi làm trong Spring Boot (SLF4J Logger):**
  ```java
  import org.slf4j.Logger;
  import org.slf4j.LoggerFactory;

  private static final Logger log = LoggerFactory.getLogger(BlogService.class);

  log.info("Tìm thấy blog id={}, title={}", blog.getId(), blog.getTitle());
  log.warn("Không tìm thấy blog id={}", id);
  ```

### 2. Bẫy: Tại sao in ra `com.example.demo.entity.Blog@2a3cce68`?
- Mặc định mọi class Java kế thừa `Object.toString()`, chỉ in `TênClass@MãHash`.
- **Cách khắc phục:** Override `toString()` trong `Blog.java`, hoặc in trực tiếp từng field (`blog.getTitle()`), hoặc đặt **Breakpoint (Debug)** ở lề trái IDE để soi toàn bộ field của biến.

### 3. Sửa code có cần chạy lại `./gradlew bootRun` không?
- Khác với Node.js (Save là chạy ngay), Java phải **compile file `.java` → `.class`** trước.
- Nếu đã có `spring-boot-devtools`, DevTools sẽ theo dõi thư mục `build/classes/...` và **tự restart app trong ~1–2 giây ngay khi `.class` được build lại**:
  - **VS Code:** Extension Java thường tự build khi Save (`Cmd + S`).
  - **IntelliJ IDEA:** Bấm **`Cmd + F9`** (*Build Project*) sau khi sửa code.
  - **Terminal thuần:** Mở thêm 1 tab terminal chạy `./gradlew classes --continuous` song song với `./gradlew bootRun`.
- **Bắt buộc tắt chạy lại `bootRun`** khi bạn thêm dependency mới vào `build.gradle` hoặc sửa cấu hình sâu.

---

## 5. Nối bảng JPA (`User` ↔ `Blog`: `@OneToMany` & `@ManyToOne`)

### Bản chất dưới Database (Data Schema)
Trong PostgreSQL, quan hệ **1 `User` – nhiều `Blog`** chỉ có **1 cột khóa ngoại `user_id` nằm ở bảng Nhiều (`blog`)**:
- `users`: `(id, name, email)`
- `blog`: `(id, title, content, author, created_at, user_id)` — với `FOREIGN KEY (user_id) REFERENCES users(id)` (PostgreSQL sẽ chặn nếu ghi `user_id` không tồn tại).
*(Lưu ý PostgreSQL: đặt tên bảng là `@Table(name = "users")`, không đặt là `"user"` vì trùng từ khóa hệ thống.)*

```mermaid
erDiagram
    users ||--o{ blog : "1 User viết nhiều Blog"
    users {
        bigint id PK "Khóa chính (IDENTITY)"
        varchar name "Tên người dùng"
        varchar email "Email (UNIQUE)"
    }
    blog {
        bigint id PK "Khóa chính (IDENTITY)"
        varchar title "Tiêu đề bài viết"
        varchar content "Nội dung"
        varchar author "Tên tác giả"
        timestamp created_at "Ngày tạo"
        bigint user_id FK "Khóa ngoại trỏ tới users.id"
    }
```

**Hình dung dữ liệu thực tế trong 2 bảng:**
```text
Bảng users                                  Bảng blog
┌────┬───────────────┬──────────────────┐   ┌─────┬──────────────────────┬─────────┐
│ id │ name          │ email            │   │ id  │ title                │ user_id │
├────┼───────────────┼──────────────────┤   ├─────┼──────────────────────┼─────────┤
│ 1  │ Phú Nguyễn    │ phu@example.com  │◀──┼─203 │ Bài viết gắn User    │    1    │
│    │               │                  │◀──┼─204 │ Spring Data JPA      │    1    │
│ 2  │ Nguyễn Văn An │ an@example.com   │◀──┼─205 │ Học Collections      │    2    │
└────┴───────────────┴──────────────────┘   └─────┴──────────────────────┴─────────┘
  ▲ (1 User - Phía @OneToMany)                ▲ (Nhiều Blog - Phía @ManyToOne giữ FK)
```

### Hai chiều liên kết trong Java
1. **Chiều xuôi bên `Blog.java` (`@ManyToOne` — nơi giữ khóa ngoại):**
   ```java
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "user_id") // Tên cột khóa ngoại trong bảng blog
   private User user;
   ```
   → Giúp từ 1 bài `blog`, gọi **`blog.getUser()`** để lấy tác giả.

2. **Chiều ngược bên `User.java` (`@OneToMany`):**
   ```java
   @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
   private List<Blog> blogs = new ArrayList<>();
   ```
   - **`mappedBy = "user"`:** Nói cho Hibernate biết *"Khóa ngoại đã do biến tên `user` bên class `Blog` quản lý rồi, đừng tạo thêm cột hay bảng trung gian thừa `users_blogs`."*
   - **`fetch = FetchType.LAZY` ("Lười lấy"):** Khi lấy `User`, Hibernate chỉ query bảng `users`; chỉ khi nào code thực sự gọi `user.getBlogs()` thì mới bắn SQL lấy `Blog` (ngược lại với `EAGER` là lúc nào cũng kéo lên hết → rất nặng).

### Use case thực tế của `@OneToMany` vs khi nào dùng `findByUserId`
- **3 use case hay dùng `@OneToMany`:**
  1. **`cascade` / `orphanRemoval`:** Xóa `User` → tự động xóa hết `Blog` con (hoặc lưu `Order` → tự lưu luôn `List<OrderItem>` con).
  2. **Xem chi tiết Cha trả kèm ít Con bên trong:** Vd `Order` kèm 3–5 `OrderItem`.
  3. **JPQL `JOIN`:** Tìm các `User` từng viết bài chứa từ khóa X (`SELECT DISTINCT u FROM User u JOIN u.blogs b WHERE ...`).
- **Khi 1 Cha có rất nhiều Con** (1 User có thể viết hàng nghìn Blog):
  Đi làm thường không gọi `user.getBlogs()` (vì kéo hết 100% về RAM, không phân trang được), mà viết `blogRepository.findByUserId(userId, pageable)` trong `BlogRepository`.

### Cách tránh lỗi N+1 Query khi đọc danh sách `Blog` có `User`
- Nếu có 50 bài Blog và trong vòng lặp đều gọi `blog.getUser().getName()` với `LAZY`, Hibernate sẽ bắn **1 câu lấy 50 Blog + 50 câu lấy User = 51 câu SQL** (lỗi **N+1 Query**).
- **Cách xử lý chuẩn:**
  1. Gắn **`@EntityGraph(attributePaths = "user")`** lên hàm `findAll()` / `findAll(Pageable)` trong `BlogRepository` (hoặc dùng `JOIN FETCH` trong `@Query`) để Hibernate gộp thành 1 câu `LEFT JOIN`.
  2. Hoặc gom toàn bộ `userId` vào `Set<Long>`, query **1 lần** `userRepository.findAllById(userIds)`, rồi đưa vào **`HashMap<Long, User>`** để tra cứu $O(1)$.

### Cách cập nhật khóa ngoại trong Java
Trong JPA, không gán trực tiếp số `Long userId` vào Entity mà phải tìm object `User` rồi gán vào:
```java
User user = userRepository.findById(request.getUserId())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
blog.setUser(user);
blog.setAuthor(user.getName());
blogRepository.save(blog);
```

---

## 6. Phân trang (`Pageable`), Sắp xếp & Tìm kiếm (`Search`)

### A. Phân trang & Sắp xếp (`Pageable` & `Page<T>`)
Không bao giờ dùng `findAll()` cho API danh sách khi dữ liệu lớn. Phải để PostgreSQL tự sắp xếp (`ORDER BY`) và tự cắt trang (`LIMIT / OFFSET`) ngay trong DB — **không** tải hết về Java rồi cắt bằng `LinkedHashMap`.

```java
// Trong BlogService.java
private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "title", "author", "createdAt");

public Page<BlogResponse> getBlogsPaginated(int page, int size, String sortBy, String direction) {
    int safePage = Math.max(0, page);                 // Spring Boot đếm trang từ 0!
    int safeSize = Math.min(Math.max(1, size), 50);   // Chặn size quá lớn làm lag DB
    String safeSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "id";

    Sort sort = "desc".equalsIgnoreCase(direction)
            ? Sort.by(safeSortBy).descending()
            : Sort.by(safeSortBy).ascending();

    Pageable pageable = PageRequest.of(safePage, safeSize, sort);
    return blogRepository.findAll(pageable).map(this::toResponse);
}
```
- **2 câu SQL Hibernate tự chạy bên dưới:**
  1. `SELECT ... FROM blog ORDER BY id DESC LIMIT 10 OFFSET 0`
  2. `SELECT count(*) FROM blog` (để tính `totalElements`, `totalPages`, `first`, `last`).

### B. Tìm kiếm (`Search`) trong Database
Tránh kéo hết bằng `findAll()` rồi dùng vòng `for` lọc trong Java. Có 3 cấp độ chuẩn:

1. **1–2 tiêu chí đơn giản — Spring Data Query Method:**
   ```java
   Page<Blog> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(
           String titleKeyword, String contentKeyword, Pageable pageable);
   ```
2. **2–4 tiêu chí kết hợp (`keyword` + `author` + `Pageable`) — `@Query` JPQL:**
   ```java
   @Query("""
       SELECT b FROM Blog b
       WHERE (:keyword = '' OR LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                            OR LOWER(b.content) LIKE LOWER(CONCAT('%', :keyword, '%')))
         AND (:author = '' OR LOWER(b.author) = LOWER(:author))
       """)
   Page<Blog> searchPaginated(@Param("keyword") String keyword, @Param("author") String author, Pageable pageable);
   ```
3. **5–15 bộ lọc động phức tạp** (khoảng giá, khoảng ngày, nhiều trạng thái...) → dùng **`JpaSpecificationExecutor` (JPA Specification)**.

### C. Phân biệt các kiểu Search (kiến thức phỏng vấn)
| Kiểu Search | Cách hoạt động | Ví dụ với tiêu đề `"Bài viết #200: Tìm hiểu Docker"` |
| :--- | :--- | :--- |
| **Exact Match** (`=`) | Khớp 100% cả chuỗi | Phải gõ đúng nguyên câu mới ra |
| **Substring Match** (`LIKE '%kw%'`) | Tìm **chuỗi con** bên trong | Gõ `"Docker"`, `"docker"`, `"Tìm hiểu"` đều ra; nhưng `"Tim hieu"` (thiếu dấu) hoặc `"Doker"` (sai chính tả) **không ra** |
| **Fuzzy / Full-Text Search** | Chấp nhận không dấu, sai chính tả | Dùng PostgreSQL `unaccent` + `pg_trgm` (GIN Index) hoặc **Elasticsearch** (cần khi lên hàng triệu dòng, vì `%` đứng đầu không dùng được B-Tree Index) |

---

## 7. Java Collections Thực Chiến (`List`, `Set`, `Map`) theo từng API `Blog`

### A. `List` — Giữ thứ tự (có `index 0, 1, 2...`), cho phép trùng lặp
| Loại | Bên trong là gì? | Tốc độ & Đặc điểm | Use case API `Blog` |
| :--- | :--- | :--- | :--- |
| **`ArrayList`** | Mảng động liền kề | `get(i)` **$O(1)$**, thêm/xóa đầu-giữa $O(n)$. Dùng **~95%** trường hợp. | `GET /api/blogs`, `GET /api/blogs/search?keyword=...` (trả danh sách kết quả API). |
| **`LinkedList`** | Danh sách liên kết đôi (`prev <-> node <-> next`) | Thêm/xóa đầu-cuối (`addFirst`, `removeLast`) **$O(1)$**, `get(i)` $O(n)$, tốn RAM hơn. | `GET /api/blogs/{id}/view` — lưu tối đa 5 bài xem gần nhất (mới xem chèn đầu `addFirst`, quá 5 cắt đuôi `removeLast`). |

```java
// 1. ArrayList: Gom danh sách bài blog khớp từ khóa
List<BlogResponse> matched = new ArrayList<>();
for (Blog blog : blogRepository.findAll()) {
    if (blog.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
        matched.add(toResponse(blog));
    }
}

// 2. LinkedList: Lưu tối đa 5 bài vừa xem gần nhất (chèn đầu, cắt đuôi)
LinkedList<BlogResponse> recentViewed = new LinkedList<>();
recentViewed.removeIf(item -> item.getId().equals(id));
recentViewed.addFirst(toResponse(blog));
if (recentViewed.size() > 5) {
    recentViewed.removeLast();
}
```

### B. `Set` — Không có `index`, tự động loại bỏ phần tử trùng lặp
| Loại | Thứ tự | Tốc độ | Use case API `Blog` |
| :--- | :--- | :--- | :--- |
| **`HashSet`** | Ngẫu nhiên | $O(1)$ (nhanh nhất) | `POST /api/blogs/by-ids` — nhận `[1, 1, 2, 2]`, bỏ vào `HashSet<Long>` lọc trùng ID trước khi gọi `findAllById(uniqueIds)` xuống DB; hoặc check từ khóa cấm `.contains(word)`. |
| **`LinkedHashSet`** | Giữ đúng thứ tự lúc `add` | $O(1)$ | `GET /api/blogs/authors/recent` — duyệt các bài `ORDER BY createdAt DESC`, bỏ vào `LinkedHashSet<String>` để lọc trùng tác giả nhưng vẫn giữ tác giả mới đăng bài đứng đầu. |
| **`TreeSet`** | Tự động sort tăng dần (A→Z, nhỏ→lớn) | $O(\log n)$ | `GET /api/blogs/authors/sorted` — trả danh sách tên tác giả không trùng, tự xếp A→Z cho dropdown bộ lọc Frontend. |

```java
// 1. HashSet: Lọc trùng ID [1, 1, 2, 2] -> {1, 2} trước khi query DB
Set<Long> uniqueIds = new HashSet<>(ids);
List<Blog> blogs = blogRepository.findAllById(uniqueIds);

// 2. LinkedHashSet: Lọc trùng tác giả nhưng giữ thứ tự bài mới nhất đứng đầu
Set<String> recentAuthors = new LinkedHashSet<>();
for (Blog b : blogRepository.findAllByOrderByCreatedAtDesc()) {
    recentAuthors.add(b.getAuthor()); // "Phú" đứng đầu nếu bài mới nhất của "Phú"
}

// 3. TreeSet: Lọc trùng tác giả và tự động xếp A -> Z
Set<String> sortedAuthors = new TreeSet<>();
for (Blog b : blogRepository.findAll()) {
    sortedAuthors.add(b.getAuthor()); // Tự ra ["An", "Bình", "Phú"]
}
```

> **⚠️ Bẫy `Set` với Class tự tạo (`Blog`, `User`):** Với `String`/`Long`, `Set` tự biết trùng. Với class tự viết, bắt buộc phải override đủ cặp **`equals()` và `hashCode()`** thì `HashSet` mới nhận ra 2 object giống nhau (ví dụ cùng `id`).

### C. `Map` — Lưu cặp `Key -> Value` (Key không trùng)
*(Lưu ý: API trả danh sách bài viết luôn trả `List<BlogResponse>`, không đổi sang `HashMap`.)*

| Loại | Thứ tự & Thread-safe | Use case thực tế & API `Blog` |
| :--- | :--- | :--- |
| **`HashMap`** | Nhanh nhất ($O(1)$), thứ tự ngẫu nhiên | - `GET /api/blogs/stats`: Đếm số bài viết theo tác giả `Map<String, Long>`.<br>- Biến trung gian tra cứu `userMap.get(userId)` để tránh N+1 Query.<br>- Gom lỗi validation nhiều field (`Map<String, String>`) trả về JSON. |
| **`LinkedHashMap`** | Giữ đúng thứ tự lúc `put` ($O(1)$) | - `GET /api/blogs/stats/top-authors`: Sort theo **Value giảm dần** (tác giả nhiều bài nhất đứng đầu) rồi `put` vào `LinkedHashMap` để giữ thứ tự top 1 → top 2 → top 3.<br>- Xuất Excel/CSV giữ đúng thứ tự cột, hoặc trả JSON có thứ tự dòng cố định. |
| **`TreeMap`** | Tự động sort theo **Key** ($O(\log n)$) | - `GET /api/blogs/stats/by-date`: Thống kê số bài theo `LocalDate` (`Map<LocalDate, Long>`), Key tự xếp thẳng từ ngày cũ → ngày mới để vẽ biểu đồ.<br>- Tích hợp cổng thanh toán (VNPay/MoMo) bắt buộc xếp tham số A→Z theo tên Key trước khi tạo checksum.<br>- Tra cứu theo ngưỡng (`floorEntry` / `ceilingEntry`). |
| **`ConcurrentHashMap`** | An toàn đa luồng (multi-thread) | - Khi biến `Map` là **field dùng chung của `@Service` (Singleton Bean)** — mọi HTTP request chạy song song cùng đọc/ghi: làm in-memory cache, đếm lượt xem bài viết (`viewCountCache.merge(...)`), hoặc rate limiting theo IP. |

#### Ví dụ code chi tiết cho 4 loại `Map` trên `BlogService`

1. **`HashMap` — Đếm bài viết theo tác giả & tra cứu tránh N+1 Query:**
   ```java
   // Case 1: Đếm số bài viết theo tác giả (GET /api/blogs/stats)
   public Map<String, Long> countBlogsByAuthor() {
       Map<String, Long> result = new HashMap<>();
       for (Blog blog : blogRepository.findAll()) {
           String author = (blog.getAuthor() != null && !blog.getAuthor().isBlank())
                   ? blog.getAuthor()
                   : "Ẩn danh";
           result.put(author, result.getOrDefault(author, 0L) + 1);
       }
       return result; // Thứ tự key ngẫu nhiên, tra cứu nhanh O(1)
   }

   // Case 2: Gom User vào HashMap để ghép vào 50 bài Blog chỉ với 2 câu SQL (tránh N+1)
   Set<Long> userIds = blogs.stream().map(Blog::getUserId).collect(Collectors.toSet());
   Map<Long, User> userMap = new HashMap<>();
   for (User user : userRepository.findAllById(userIds)) {
       userMap.put(user.getId(), user);
   }
   // Trong vòng lặp 50 bài Blog: chỉ cần userMap.get(blog.getUserId()) -> O(1)
   ```

2. **`LinkedHashMap` — Giữ nguyên thứ tự sau khi sort theo Value (hoặc thứ tự JSON cố định):**
   ```java
   // Top tác giả viết nhiều bài nhất đứng đầu (GET /api/blogs/stats/top-authors)
   public Map<String, Long> getTopAuthors() {
       Map<String, Long> counts = countBlogsByAuthor();

       // TreeMap không sort theo Value được -> sort Entry rồi put vào LinkedHashMap để giữ thứ tự!
       Map<String, Long> sortedByValueDesc = new LinkedHashMap<>();
       counts.entrySet().stream()
               .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
               .forEach(entry -> sortedByValueDesc.put(entry.getKey(), entry.getValue()));
       return sortedByValueDesc; // JSON giữ đúng thứ tự: {"Phú": 41, "An": 40, ...}
   }
   ```

3. **`TreeMap` — Tự động sắp xếp tăng dần theo Key (`LocalDate`, `String` A→Z, số):**
   ```java
   // Thống kê số bài viết theo từng ngày để vẽ biểu đồ (GET /api/blogs/stats/by-date)
   public Map<LocalDate, Long> countBlogsByDate() {
       Map<LocalDate, Long> statsByDate = new TreeMap<>();
       for (Blog blog : blogRepository.findAll()) {
           if (blog.getCreatedAt() != null) {
               LocalDate date = blog.getCreatedAt().toLocalDate();
               statsByDate.put(date, statsByDate.getOrDefault(date, 0L) + 1);
           }
       }
       return statsByDate; // Tự xếp tăng dần theo ngày: {"2026-12-04": 1, "2026-12-07": 1, ...}
   }
   ```

4. **`ConcurrentHashMap` — Biến dùng chung giữa nhiều HTTP Request chạy song song:**
   ```java
   @Service
   public class BlogService {
       // Khai báo làm field của @Service (Singleton) -> nhiều thread đọc/ghi cùng lúc phải dùng ConcurrentHashMap
       private final Map<Long, Long> viewCountCache = new ConcurrentHashMap<>();

       public long increaseViewCount(Long blogId) {
           // 100 request bấm xem cùng mili-giây vẫn cộng chuẩn, không bị mất số (race condition)
           return viewCountCache.merge(blogId, 1L, Long::sum);
       }
   }
   ```

---

## 8. Xử lý lỗi (Exception Handling) & Cách đọc Stack Trace

### A. Lý thuyết Java Exception
- **`Checked Exception`** *(kế thừa trực tiếp `Exception`)*: Trình biên dịch **ép buộc** xử lý (`try-catch` hoặc `throws`), không xử lý sẽ không compile được (vd: `IOException`, `SQLException`).
- **`Unchecked Exception`** *(kế thừa `RuntimeException`)*: Không ép `try-catch`, nổ ra lúc chạy (vd: `NullPointerException`, `IndexOutOfBoundsException`, `ResponseStatusException`).
- **Phân biệt `throw` vs `throws`:**
  - `throw`: Dùng **bên trong hàm** để ném ra 1 object lỗi ngay tại chỗ (`throw new ResponseStatusException(...)`).
  - `throws`: Đặt ở **khai báo tên hàm** để cảnh báo nơi gọi hàm phải xử lý lỗi đó (`void readFile() throws IOException`).

### B. Cách đọc Stack Trace trong 5 giây
Stack Trace là bản ghi dấu vết từ nơi nổ lỗi ngược về hàm gọi nó:
```text
java.lang.RuntimeException: Blog not found with id: 999            <-- (1) Tên lỗi & message
    at com.example.demo.service.BlogService.findBlogOrThrow(BlogService.java:201) <-- (2) Dòng code của BẠN bị nổ
    at com.example.demo.service.BlogService.viewBlogAndGetRecent(BlogService.java:130)
    at com.example.demo.controller.BlogController.viewBlogAndGetRecent(BlogController.java:64)
    at org.springframework.web.servlet.DispatcherServlet...         <-- (3) Code nội bộ Spring/Tomcat (bỏ qua)
```
1. Đọc dòng đầu biết loại lỗi & thông báo.
2. Quét từ trên xuống tìm dòng **đầu tiên** mang package của mình (`com.example.demo...`) để tới thẳng file & số dòng bị lỗi.
3. Nếu có chữ **`Caused by: ...`** ở dưới, kéo xuống đọc `Caused by:` cuối cùng để thấy nguyên nhân gốc.

### C. Hai cách xử lý lỗi trong Spring Boot API
Tránh để `.orElse(null)` rồi gọi `blog.setTitle(...)` gây `NullPointerException` → `500 Internal Server Error`.

1. **Cách đơn giản (phù hợp lúc mới học, không cần tạo thêm file):**
   Dùng `ResponseStatusException` có sẵn của Spring:
   ```java
   Blog blog = blogRepository.findById(id)
           .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Blog not found with id: " + id));
   ```
   → Tự động trả HTTP **`404 Not Found`** thay vì `500`.

2. **Cách chuẩn Production (khi làm dự án thật):**
   - Tạo Custom Exception riêng (vd: `ResourceNotFoundException extends RuntimeException`, `BadRequestException`).
   - Tạo 1 class **`@RestControllerAdvice`** (`GlobalExceptionHandler`) để bắt tập trung:
     - `ResourceNotFoundException` → `404`
     - `MethodArgumentNotValidException` (lỗi `@Valid`) → `400` kèm danh sách lỗi từng field
     - `Exception` chung → `500` và **ẩn stack trace** khỏi JSON trả về (chỉ log stack trace ở server để tránh lộ cấu trúc code).

---

## 9. Dependency Injection (DI) & IoC trong Java / Spring Boot

### A. Bản chất: 3 khái niệm **Bean – IoC – DI** & Tại sao cần chúng?

Hãy tưởng tượng Spring có một cái **"kho chứa chung" (`IoC Container`)**:
- **Bean:** Là từng **object** nằm trong kho đó (được tạo ra nhờ gắn `@Service`, `@Repository`, `@RestController`, `@Component`, hoặc `@Bean`).
  - *Ví dụ trong project:* `BlogRepository`, `BlogService`, `BlogController`, `StringRedisTemplate` đều là **Bean**.
  - *Cái nào KHÔNG phải Bean?* DTO (`BlogRequest`, `BlogResponse`) và Entity (`Blog`, `User`) vì chúng là dữ liệu thay đổi theo từng request / từng dòng DB, không phải công cụ dùng chung toàn app.
- **IoC (Inversion of Control — Đảo ngược quyền điều khiển):** Là việc **nhường quyền `new` và quản lý kho Bean cho Spring** (`SpringApplication.run(...)`), thay vì bạn phải tự tay `new BlogService(new BlogRepository(), ...)` khắp nơi.
- **DI (Dependency Injection — Tiêm phụ thuộc):** Là hành động **lấy Bean từ kho bỏ vào Constructor (hoặc Setter/Field) để xài** — ví dụ Spring tự lấy Bean `blogService` từ kho đưa vào Constructor của `BlogController`.

**So sánh trực tiếp trên ví dụ `BlogService` gửi thông báo khi đăng bài mới:**

1. **❌ Không dùng DI (Tự `new` bên trong — Tight Coupling):**
   ```java
   public class BlogService {
       // Tự new cứng EmailSender bên trong -> gắn chặt với Email!
       private final EmailSender sender = new EmailSender();

       public void createBlog(BlogRequest request) {
           // ... lưu DB ...
           sender.send("Có bài viết mới: " + request.getTitle());
       }
   }
   ```
   - **Vấn đề:** Muốn đổi sang gửi qua **Telegram** hay **Zalo** là phải mở ruột `BlogService` ra sửa code. Muốn viết Unit Test mà **không gửi email thật** cũng chịu chết vì `new EmailSender()` bị đóng cứng bên trong!

2. **✅ Có dùng DI (Phụ thuộc vào `Interface`, nhận từ ngoài vào — Loose Coupling):**
   ```java
   @Service
   public class BlogService {
       private final BlogRepository blogRepository;
       private final NotificationSender notificationSender; // Chỉ biết Interface, không cần biết gửi bằng gì

       // Spring tự tìm Bean phù hợp "tiêm" vào đây lúc khởi động app
       public BlogService(BlogRepository blogRepository, NotificationSender notificationSender) {
           this.blogRepository = blogRepository;
           this.notificationSender = notificationSender;
       }
   }
   ```

```mermaid
flowchart LR
    C["Spring IoC Container (Kho Bean)"] -->|"1. Tạo & quản lý"| R["BlogRepository Bean"]
    C -->|"1. Tạo & quản lý"| N["EmailNotificationSender Bean"]
    R -->|"2. Tiêm vào Constructor"| S["BlogService Bean"]
    N -->|"2. Tiêm vào Constructor"| S
    S -->|"3. Tiêm vào Constructor"| CT["BlogController Bean"]
```

---

### B. 3 cách tiêm Dependency trong Spring (Chọn cách nào?)

1. **Constructor Injection — ✅ KHUYÊN DÙNG 100%**
   ```java
   @Service
   public class BlogService {
       private final BlogRepository blogRepository;
       private final UserService userService;

       // Từ Spring 4.3+, nếu class chỉ có 1 constructor thì KHÔNG cần viết @Autowired
       public BlogService(BlogRepository blogRepository, UserService userService) {
           this.blogRepository = blogRepository;
           this.userService = userService;
       }
   }
   ```
   - **Ưu điểm:** Khai báo được `final` (bắt buộc không bị `null`, bất biến), phát hiện ngay lỗi thiếu Bean hoặc phụ thuộc vòng tròn lúc khởi động, và viết Unit Test cực dễ (`new BlogService(mockRepo, mockUserService)` không cần bật Spring).

2. **Field Injection (`@Autowired` trực tiếp lên biến) — ❌ TRÁNH DÙNG**
   ```java
   @Service
   public class BlogService {
       @Autowired
       private BlogRepository blogRepository; // Không đặt được final, khó viết Unit Test
   }
   ```
   - **Nhược điểm:** Không tạo được object sạch bằng `new BlogService(...)` trong Unit Test, dễ che giấu việc 1 class ôm quá nhiều dependency.

3. **Setter Injection — Chỉ dùng khi dependency là tùy chọn (Optional)**
   ```java
   private NotificationSender sender;

   @Autowired(required = false)
   public void setNotificationSender(NotificationSender sender) {
       this.sender = sender;
   }
   ```

---

### C. Ví dụ thực chiến đầy đủ: Interface + Nhiều Bean (`@Primary`, `@Qualifier`, `List<T>`)

Giả sử khi tạo bài `Blog` mới (`createBlog`), hệ thống cần gửi thông báo qua **Email** hoặc **Telegram**.

**Bước 1: Tạo `interface` hợp đồng chung**
```java
public interface NotificationSender {
    void send(String message);
}
```

**Bước 2: Tạo 2 class cài đặt (`@Component` để Spring nhận làm Bean)**
```java
@Component
public class EmailNotificationSender implements NotificationSender {
    @Override
    public void send(String message) {
        System.out.println("[EMAIL] " + message);
    }
}

@Component
public class TelegramNotificationSender implements NotificationSender {
    @Override
    public void send(String message) {
        System.out.println("[TELEGRAM] " + message);
    }
}
```

**Bước 3: Giải quyết khi có 2 Bean cùng `implements NotificationSender`**
Nếu để nguyên như trên rồi tiêm `NotificationSender` vào `BlogService`, Spring sẽ báo lỗi **`NoUniqueBeanDefinitionException`** vì không biết chọn Email hay Telegram! Có **3 cách xử lý**:

1. **`@Primary` (Chọn 1 Bean làm mặc định):**
   ```java
   @Component
   @Primary // Cứ tiêm NotificationSender là ưu tiên chọn Email
   public class EmailNotificationSender implements NotificationSender { ... }
   ```
2. **`@Qualifier` (Chỉ đích danh Bean muốn lấy ở từng chỗ):**
   ```java
   public BlogService(
           BlogRepository blogRepository,
           @Qualifier("telegramNotificationSender") NotificationSender sender) {
       this.blogRepository = blogRepository;
       this.notificationSender = sender;
   }
   ```
   *(Tên mặc định của Bean là tên class viết thường chữ cái đầu.)*
3. **Tiêm `List<NotificationSender>` (Chạy TẤT CẢ các kênh cùng lúc — Plugin Architecture):**
   ```java
   @Service
   public class BlogService {
       private final List<NotificationSender> senders;

       // Spring tự gom TẤT CẢ Bean implement NotificationSender (cả Email & Telegram) vào List!
       public BlogService(List<NotificationSender> senders) {
           this.senders = senders;
       }

       public void notifyAllChannels(String msg) {
           for (NotificationSender sender : senders) {
               sender.send(msg); // Chạy cả Email lẫn Telegram, mai mốt thêm Zalo không cần sửa BlogService!
           }
       }
   }
   ```

---

### D. Phân biệt các Annotation tạo Bean & `@Configuration` + `@Bean`

| Annotation | Gắn vào đâu? | Mục đích |
| :--- | :--- | :--- |
| `@RestController` | Tầng API (`BlogController`) | Đánh dấu Bean tiếp nhận HTTP request & trả JSON |
| `@Service` | Tầng nghiệp vụ (`BlogService`) | Đánh dấu Bean chứa business logic |
| `@Repository` | Tầng DB (`BlogRepository`) | Đánh dấu Bean thao tác DB & tự dịch lỗi SQL |
| `@Component` | Class tiện ích tự viết | Bean tổng quát (vd: `EmailNotificationSender`, Filter JWT) |
| `@Configuration` + `@Bean` | Class thư viện bên ngoài | Đưa object của **thư viện ngoài** (không sửa code gốc được) vào kho Spring |

**Ví dụ `@Configuration` + `@Bean`:**
```java
@Configuration
public class AppConfig {

    @Bean // Đăng ký BCryptPasswordEncoder (class của thư viện Spring Security) làm Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```
Sau đó ở `UserService`, bạn chỉ cần tiêm `private final PasswordEncoder passwordEncoder;` qua Constructor là dùng được ngay!

---

### E. Bean Scope & 3 lỗi DI kinh điển khi đi làm

1. **Bean Scope (Vòng đời Bean):**
   - **`singleton` (Mặc định):** Cả ứng dụng chỉ tạo **1 object duy nhất** dùng chung cho mọi request. Vì vậy **không được lưu dữ liệu riêng của từng user** vào field thường của `@Service` (nếu cần lưu cache/bộ đếm dùng chung phải dùng `ConcurrentHashMap`).
   - **`prototype`:** Mỗi lần được inject/gọi sẽ tạo **1 object mới tinh**.
   - **`request` / `session`:** Tồn tại theo từng HTTP request hoặc phiên đăng nhập.

2. **3 lỗi hay gặp nhất với DI:**
   - **`NoSuchBeanDefinitionException`:** Quên gắn `@Service` / `@Component` / `@Repository` lên class cần tiêm.
   - **`NoUniqueBeanDefinitionException`:** Có từ 2 class trở lên cùng `implements` 1 `interface` mà quên `@Primary` hoặc `@Qualifier`.
   - **`BeanCurrentlyInCreationException` (Circular Dependency):** `BlogService` tiêm `UserService`, và `UserService` lại tiêm ngược lại `BlogService` → tạo vòng lặp vô tận lúc khởi động. **Cách sửa:** Tách phần dùng chung ra class thứ 3, hoặc để `UserController` gọi cả `UserService` và `BlogService` thay vì 2 Service gọi chéo nhau (giống cách `UserController` trong project này đang làm).

---

### F. So sánh DI trong Java (Spring Boot) vs Angular (TypeScript)

Nếu bạn đã quen Angular, tư duy DI của **Angular và Spring Boot giống nhau tới ~80%** (đều mặc định Singleton và tiêm qua Constructor). Chỉ cần nhớ **5 điểm khác biệt cốt lõi** sau:

| Tiêu chí | Angular DI (TypeScript / Frontend) | Spring DI (Java / Backend) |
| :--- | :--- | :--- |
| **1. Đăng ký Service / Bean** | `@Injectable({ providedIn: 'root' })` | `@Service`, `@Repository`, `@Component`, `@RestController` (hoặc `@Bean`) |
| **2. Inject `Interface`** *(Khác lớn nhất)* | TypeScript **xóa sạch `interface` khi build ra JS** → không inject trực tiếp theo `interface` được, phải dùng class hoặc tạo `InjectionToken`. | Java **giữ nguyên `interface` lúc chạy** → inject thẳng `interface` cực mượt (`private final NotificationSender sender;`) hoặc inject cả `List<Interface>`. |
| **3. Nhiều class cùng 1 kiểu** | Cấu hình `providers: [{ provide: ..., useClass: ... }]` hoặc `multi: true`. | Gắn `@Primary` (mặc định), `@Qualifier("tenBean")`, hoặc nhận vào `List<Interface>`. |
| **4. Phạm vi (Scope) & Kho chứa** | **Phân cấp theo cây (Hierarchical):** `root` → Module/Route → Component `providers: [...]` (component con có thể tạo bản riêng đè cha). | **1 kho phẳng (`ApplicationContext`):** Mặc định cả app dùng chung 1 `singleton`; muốn đổi thì gắn `@Scope("prototype")` hoặc `@Scope("request")`. |
| **5. Thời điểm khởi tạo** | **Lazy:** Thường chỉ `new` Service khi có Component/Service đầu tiên gọi tới. | **Eager:** `new` **toàn bộ** Singleton Bean **ngay lúc khởi động app** (thiếu Bean hoặc vòng lặp `A <-> B` báo lỗi ngay lúc start server). |

**Quy đổi nhanh từ Angular sang Spring:**
- `@Injectable({ providedIn: 'root' })` ↔ **`@Service` / `@Component`**
- `constructor(private blogService: BlogService) {}` / `inject(BlogService)` ↔ **Constructor Injection** trong `BlogController`
- `{ provide: TOKEN, useFactory: ... }` ↔ **`@Configuration` + `@Bean`** (như `AppConfig`)

---

## 10. Apache Kafka trong Spring Boot (Lý thuyết + Set up Aiven SSL)

### A. Lý thuyết cốt lõi về Apache Kafka

#### 1. Kafka là gì & Tại sao phải dùng?
**Apache Kafka** là một **Distributed Event Streaming Platform / Message Broker** dùng để các service giao tiếp **bất đồng bộ (asynchronous)** thông qua các sự kiện (event/message).

**Use case thực tế với `Blog`:**
- Giả sử khi user tạo bài viết mới (`POST /api/blogs`), hệ thống cần làm thêm các việc tốn thời gian: gửi email cho người theo dõi, đẩy thông báo, cập nhật bộ máy tìm kiếm...
- **Nếu chạy đồng bộ (không có Kafka):** User phải chờ 3–5 giây mới nhận được phản hồi API, và nếu dịch vụ Email bị sập thì API tạo Blog cũng lỗi theo.
- **Nếu dùng Kafka:** `BlogService` chỉ lưu bài vào PostgreSQL → bắn 1 message `BLOG_CREATED` vào Kafka → trả **`201 Created`** cho user ngay lập tức (< 50ms). Các Consumer phía sau tự lấy message từ Kafka ra xử lý từ từ; lỡ Consumer tắt, message vẫn nằm an toàn trên Kafka chờ tới lúc Consumer bật lại.

```mermaid
flowchart LR
    API["POST /api/blogs (BlogService)"] -->|"1. Lưu DB + Gửi event"| P["BlogKafkaProducer (KafkaTemplate)"]
    P -->|"2. Push message (SSL)"| K["Aiven Kafka Broker - Topic: blog-events (Partition 0, Offset 0,1,2...)"]
    K -->|"3. Pull message (Group: demo-blog-group)"| C["BlogKafkaConsumer (@KafkaListener)"]
```

#### 2. 5 khái niệm bắt buộc nhớ (dễ bị hỏi phỏng vấn)
1. **Producer:** Bên gửi message lên Kafka (trong Spring dùng `KafkaTemplate`).
2. **Broker:** Server Kafka nhận, lưu trữ message trên đĩa cứng (ở project này là Aiven Kafka Cloud).
3. **Topic & Partition:**
   - **Topic** giống như "kênh" phân loại message (vd: `blog-events`, `user-events`).
   - Một Topic được chia thành nhiều **Partition** (phân vùng) để nhiều Consumer đọc song song, tăng tốc độ xử lý.
4. **Consumer & Consumer Group (`group-id`):**
   - **Consumer** là bên đọc và xử lý message (dùng `@KafkaListener`).
   - Các Consumer có **cùng `group-id`** sẽ tự chia nhau đọc các partition (mỗi message chỉ do 1 Consumer trong nhóm xử lý → không bị xử lý trùng).
   - Các Consumer **khác `group-id`** (vd `email-group` và `analytics-group`) thì **mỗi nhóm đều nhận đủ toàn bộ message** của Topic đó.
5. **Offset & `auto-offset-reset=earliest`:**
   - Mỗi message trong 1 Partition có số thứ tự tăng dần gọi là **Offset** (`0, 1, 2, ...`).
   - Sau khi Consumer xử lý xong, Kafka lưu lại vị trí đã đọc (**commit offset**). Nếu server restart, Consumer sẽ **không đọc lại** các message cũ đã commit mà chỉ đọc tiếp từ offset mới trở đi.
   - `auto-offset-reset=earliest`: Khi 1 `group-id` hoàn toàn mới lần đầu kết nối và chưa có offset nào được lưu, nó sẽ đọc từ message đầu tiên (`offset = 0`) thay vì bỏ qua message cũ (`latest`).

#### 3. 6 Use case thực tế nên dùng Kafka (và 3 lúc KHÔNG nên dùng)
**6 Use case nên dùng Kafka:**
1. **Đẩy việc nặng/chậm ra chạy ngầm (Async):** User đăng ký (`POST /api/users`) hay tạo Blog (`POST /api/blogs`) nhận phản hồi ngay (< 50ms); việc gửi email OTP, nén ảnh, AI kiểm duyệt nội dung do Consumer chạy ngầm sau.
2. **1 sự kiện kích hoạt nhiều bên (Pub/Sub – Fan-out):** Producer bắn 1 lần vào topic `blog-events`; cùng lúc 3 Consumer Group khác nhau (`Notification`, `Search`, `Analytics`) tự đọc song song mà không làm phình to `BlogService`.
3. **Vùng đệm chống sập DB khi traffic tăng vọt (Buffering):** Khi 20.000 người bấm cùng lúc, đẩy hết vào Kafka chịu tải rồi Consumer rút dần mỗi giây 500 cái ghi xuống PostgreSQL.
4. **Đồng bộ dữ liệu sang hệ thống khác (Data Sync):** Lưu gốc ở PostgreSQL rồi bắn event qua Kafka để đồng bộ sang Elasticsearch (search thông minh) hoặc Data Warehouse (báo cáo).
5. **Thu thập lượt xem, hành vi user & Audit Log khối lượng lớn:** Gom hàng nghìn sự kiện xem bài (`GET /api/blogs/{id}/view`) qua Kafka rồi cập nhật DB theo lô (batch) thay vì mỗi cú click lại khóa bảng DB.
6. **Giao tiếp tin cậy giữa các Microservices:** Khi Service B đang restart vài giây, message vẫn nằm trên Broker, lúc sống lại sẽ đọc bù không bị mất đơn/dữ liệu.

**⚠️ 3 trường hợp KHÔNG nên dùng Kafka:**
1. **Cần kết quả trả về ngay lập tức:** Như kiểm tra mật khẩu lúc Login hoặc `GET /api/blogs/{id}` → gọi trực tiếp REST/DB.
2. **Hệ thống nhỏ / ít traffic:** Chỉ gửi vài email đơn lẻ trong 1 app Monolith → dùng `@Async` của Spring là đủ, dựng Kafka sẽ thừa tài nguyên.
3. **Truyền file nặng (ảnh/video nhiều MB):** Kafka tối ưu cho message nhỏ (JSON vài KB); file nặng nên upload lên S3/Cloud rồi chỉ gửi URL qua Kafka.

---

### B. Cách Set up & Kết nối Aiven Apache Kafka bằng SSL (mTLS)

#### Bước 1: Thêm thư viện Kafka vào `build.gradle`
```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-kafka'
}
```
> **Lưu ý:** Sau khi thêm dependency mới vào `build.gradle`, bắt buộc **tắt/chạy lại `./gradlew bootRun`** (DevTools không tự nạp thư viện `.jar` mới), và nếu IDE hiện gạch đỏ giả ở `import org.springframework.kafka...` thì bấm **Reload Gradle Projects** (`Cmd + Shift + P` → `Java: Reload Projects` trong VS Code).

#### Bước 2: Chuẩn bị chứng chỉ SSL từ Aiven (`src/main/resources/certs/`)
Trên Aiven Console (**Overview → Connection information**), tải 3 file: `ca.pem`, `service.cert`, `service.key`, rồi tạo 2 file Java KeyStore trong `src/main/resources/certs/`:
```bash
# 1. Tạo client.truststore.jks từ ca.pem (đặt mật khẩu ví dụ: your_password)
keytool -import -file ca.pem -alias CA -keystore client.truststore.jks -storepass your_password -noprompt

# 2. Tạo client.keystore.p12 từ service.cert và service.key
openssl pkcs12 -export -inkey service.key -in service.cert -out client.keystore.p12 -name service_key -passout pass:your_password
```
> **⚠️ Bảo mật:** File `.p12` chứa Private Key — nhớ thêm `src/main/resources/certs/` vào `.gitignore`, tuyệt đối không đẩy cert và mật khẩu thật lên GitHub công khai.

#### Bước 3: Cấu hình `application.properties` (dùng Spring SSL Bundle)
Vì Kafka client thuần không hiểu tiền tố `classpath:` ở thuộc tính cũ (`spring.kafka.properties.ssl.keystore.location`), dùng **Spring Boot SSL Bundle** (`spring.ssl.bundle.jks.*`) để đọc thẳng `classpath:certs/...`:

```properties
# --- Aiven Apache Kafka ---
spring.kafka.bootstrap-servers=YOUR_AIVEN_SERVICE_URI:PORT
spring.kafka.security.protocol=SSL
spring.kafka.ssl.bundle=aiven-kafka

spring.ssl.bundle.jks.aiven-kafka.keystore.location=classpath:certs/client.keystore.p12
spring.ssl.bundle.jks.aiven-kafka.keystore.password=YOUR_KEYSTORE_PASSWORD
spring.ssl.bundle.jks.aiven-kafka.keystore.type=PKCS12

spring.ssl.bundle.jks.aiven-kafka.truststore.location=classpath:certs/client.truststore.jks
spring.ssl.bundle.jks.aiven-kafka.truststore.password=YOUR_TRUSTSTORE_PASSWORD
spring.ssl.bundle.jks.aiven-kafka.truststore.type=JKS

# Serializer / Deserializer cho Producer & Consumer
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer

spring.kafka.consumer.group-id=demo-blog-group
spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.apache.kafka.common.serialization.StringDeserializer
```

#### Bước 4: Code Producer & Consumer cho `Blog`
- **Producer (`kafka/BlogKafkaProducer.java`):**
  ```java
  @Service
  public class BlogKafkaProducer {

      public static final String TOPIC = "blog-events";
      private static final Logger log = LoggerFactory.getLogger(BlogKafkaProducer.class);
      private final KafkaTemplate<String, String> kafkaTemplate;

      public BlogKafkaProducer(KafkaTemplate<String, String> kafkaTemplate) {
          this.kafkaTemplate = kafkaTemplate;
      }

      public void sendBlogCreated(BlogResponse blog) {
          String key = String.valueOf(blog.getId());
          String message = String.format("BLOG_CREATED | id=%d | title=%s | author=%s",
                  blog.getId(), blog.getTitle(), blog.getAuthor());

          kafkaTemplate.send(TOPIC, key, message).whenComplete((result, ex) -> {
              if (ex != null) {
                  log.error(">>> [Kafka Producer] Gửi thất bại: {}", ex.getMessage(), ex);
                  return;
              }
              var meta = result.getRecordMetadata();
              log.info(">>> [Kafka Producer] Đã gửi topic={}, partition={}, offset={}",
                      meta.topic(), meta.partition(), meta.offset());
          });
      }
  }
  ```
- **Consumer (`kafka/BlogKafkaConsumer.java`):**
  ```java
  @Service
  public class BlogKafkaConsumer {

      private static final Logger log = LoggerFactory.getLogger(BlogKafkaConsumer.class);
      private final List<String> receivedMessages = new CopyOnWriteArrayList<>();

      @KafkaListener(topics = BlogKafkaProducer.TOPIC, groupId = "${spring.kafka.consumer.group-id}")
      public void handleBlogEvent(String message) {
          log.info("<<< [Kafka Consumer] Nhận được message: {}", message);
          receivedMessages.add(message);
      }

      public List<String> getReceivedMessages() {
          return List.copyOf(receivedMessages);
      }
  }
  ```
- **Gọi Producer trong `BlogService.createBlog(...)`:**
  ```java
  Blog created = blogRepository.save(blog);
  BlogResponse response = toResponse(created);
  blogKafkaProducer.sendBlogCreated(response);
  return response;
  ```

#### Bước 5: Test luồng Producer → Aiven Kafka → Consumer
1. Chạy `./gradlew bootRun` và đợi ~5–8 giây cho Consumer join group `demo-blog-group`.
2. Gọi `POST /api/blogs` để tạo bài mới (Producer tự bắn event lên topic `blog-events`):
   ```bash
   curl -X POST http://localhost:8080/api/blogs \
     -H "Content-Type: application/json" \
     -d '{"title": "Test Kafka mới", "content": "Bắn message qua Aiven", "userId": 1}'
   ```
3. Kiểm tra Consumer đã nhận message qua endpoint `GET /api/blogs/kafka/messages` (hoặc nhìn log `<<< [Kafka Consumer]` trong terminal & tab **Topics → `blog-events` → Messages** trên Aiven Console):
   ```bash
   curl http://localhost:8080/api/blogs/kafka/messages
   ```

---

## 11. Redis Cache trong Spring Boot (Lý thuyết + Set up + Code ví dụ `Blog`)

### A. Lý thuyết cốt lõi về Redis

#### 1. Redis là gì? Tại sao nhanh gấp hàng chục lần PostgreSQL?
- **PostgreSQL** lưu dữ liệu trên **ổ cứng (Disk)** → bền vững, query phức tạp (`JOIN`, `GROUP BY`), nhưng đọc/ghi chậm hơn khi tải cực cao.
- **Redis** là hệ thống lưu trữ `Key -> Value` hoạt động trực tiếp **trên RAM (In-Memory)** → tốc độ đọc/ghi dưới **1 mili-giây**.
- **Khác biệt giữa `HashMap` trong Java vs Redis:**
  - `HashMap` / `ConcurrentHashMap` nằm trong **RAM của app Spring Boot** → restart `bootRun` là mất sạch, 2 server không dùng chung được.
  - **Redis là 1 server riêng** → restart app Java dữ liệu vẫn còn, nhiều server backend cùng đọc chung 1 Redis, và có sẵn **TTL tự hết hạn**. *(Redis cũng có RDB/AOF lưu bản sao xuống đĩa ngầm, nhưng vẫn coi dữ liệu gốc là ở PostgreSQL.)*

#### 2. 3 khái niệm bắt buộc nhớ khi dùng Redis làm Cache
1. **Cache-Aside Pattern (Luồng đọc chuẩn):**
   - Client gọi `GET /api/blogs/1` → **Hỏi Redis trước**.
   - **Cache Hit:** Redis có sẵn → trả về ngay (< 1ms), **0 câu SQL** xuống PostgreSQL.
   - **Cache Miss:** Redis chưa có (hoặc hết TTL) → query PostgreSQL → lưu JSON vào Redis kèm TTL → trả Client.
2. **TTL (Time To Live):** Thời gian sống của key (vd 60 giây). Luôn đặt TTL cho cache để tránh tràn RAM Redis (OOM) và tránh dữ liệu cũ vĩnh viễn.
3. **Cache Invalidation (Xóa cache khi dữ liệu đổi):** Khi `PUT` hoặc `DELETE` bài viết trong PostgreSQL, bắt buộc gọi `redisTemplate.delete("blog:detail:" + id)` để lần đọc sau lấy đúng dữ liệu mới.

#### 3. Khi nào NÊN và KHÔNG NÊN cache?
- **KHÔNG nên cache `getAll()` nguyên cả bảng lớn:** Nhét hàng vạn bài vào 1 key gây lỗi **Big Key** (tốn RAM, nghẽn mạng), mà hễ 1 bài đổi là cả cục `getAll` bị cũ hết.
- **NÊN cache:**
  1. **Chi tiết 1 item** (`GET /api/blogs/{id}` → key `blog:detail:1`).
  2. **Danh sách nhỏ, ít thay đổi** (`GET /api/blogs/authors/sorted`, danh mục).
  3. **Trang 1 của Phân trang hoặc Top N** (`page=0&size=10`, Top 5 bài hot) với TTL ngắn (30–60s).
  4. **Dữ liệu cần TTL tự hủy / tăng giảm cực nhanh:** OTP (hết hạn 2 phút), Rate Limit chống spam, Like, Đếm view, Top Ranking, Blacklist JWT Token.

#### 4. Vai trò Redis & Kafka trong hệ thống lớn (System Design)
```text
- Tải ĐỌC lớn (10M lượt xem):  Client -> Load Balancer -> API Server -> Redis (99% dừng ở đây) -> PostgreSQL
- Tải GHI lớn (Flash Sale):    Client -> Load Balancer -> API Server -> Redis (trừ kho/chống spam) -> Kafka -> Consumer -> PostgreSQL
```
*(Cửa vào luôn bắt đầu từ **API Server**, không đi ngược từ Redis/Kafka xuống API.)*

#### 5. 5 kiểu dữ liệu Redis & Syntax (`redis-cli` ↔ Java `StringRedisTemplate`)

| Kiểu Redis | Lệnh `redis-cli` | Java `StringRedisTemplate` | Use case thực tế (`Blog` / `User`) |
| :--- | :--- | :--- | :--- |
| **`String`** | `SET k v EX 60`, `GET k`, `INCR k`, `DEL k`, `TTL k` | `opsForValue()` | Cache JSON bài blog (TTL 60s), đếm view `INCR`, OTP, Rate Limit |
| **`List`** | `LPUSH k v`, `LTRIM k 0 4`, `LRANGE k 0 -1` | `opsForList()` | Lưu 5 bài Blog xem gần nhất (`blog:recent:user:1`) |
| **`Set`** | `SADD k v`, `SISMEMBER k v`, `SCARD k`, `SREM k v` | `opsForSet()` | Nút Like bài viết (không trùng), User online, JWT Blacklist |
| **`Hash`** | `HSET k f v`, `HGET k f`, `HGETALL k` | `opsForHash()` | Giỏ hàng tạm (`cart:user:1`), Session user nhiều field |
| **`Sorted Set` (`ZSet`)** | `ZINCRBY k 1 m`, `ZREVRANGE k 0 4 WITHSCORES` | `opsForZSet()` | Bảng xếp hạng Top 5 bài Blog nhiều view nhất |

---

### B. Cách Set up Redis (Docker Local & Cloud Free)

#### Bước 1: Chạy Redis Server
- **Cách 1 — Docker Local (Khuyên dùng khi học, không giới hạn, không cần SSL):**
  ```bash
  docker run -d --name my-redis -p 6379:6379 redis:7-alpine
  # Kiểm tra Redis đã sống chưa (trả về PONG là OK):
  docker exec my-redis redis-cli ping
  ```
  *(Nếu cổng `6379` báo `port is already allocated` tức là máy đã có container `redis` chạy sẵn; dùng `docker ps` kiểm tra và kết nối thẳng vào đó.)*
- **Cách 2 — Cloud Redis Free (không cần thẻ tín dụng):**
  - **Upstash (`upstash.com`)**: Free 250 MB / 500k lệnh/tháng (khuyên dùng).
  - **Aiven for Valkey (`console.aiven.io`)**: Free 1 GB RAM (dùng chung tài khoản Aiven với Kafka).
  - **Redis Cloud (`redis.io/cloud`)**: Free 30 MB.

#### Bước 2: Thêm dependency vào `build.gradle`
```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-data-redis'
}
```
*(Nhớ tắt và chạy lại `./gradlew bootRun` sau khi thêm thư viện mới.)*

#### Bước 3: Cấu hình `application.properties`
- **Nếu dùng Docker Local:**
  ```properties
  spring.data.redis.host=localhost
  spring.data.redis.port=6379
  ```
- **Nếu dùng Cloud (Upstash / Aiven — chú ý `rediss://` có 2 chữ `s` là bật TLS):**
  ```properties
  spring.data.redis.url=rediss://default:MAT_KHAU@HOST:PORT
  ```

---

### C. Code ví dụ hoàn chỉnh trên `BlogService` (Cache-Aside + Evict + Top View `ZSet`)

> **Lưu ý Spring Boot 4 (`4.x`):** `ObjectMapper` đổi package sang **`tools.jackson.databind.ObjectMapper`** (Jackson 3), không phải `com.fasterxml.jackson.databind.ObjectMapper`.

```java
@Service
public class BlogService {

    private static final String BLOG_CACHE_PREFIX = "blog:detail:";
    private static final String BLOG_VIEW_PREFIX = "blog:view:";
    private static final String BLOG_RANKING_KEY = "blog:ranking";
    private static final Duration BLOG_CACHE_TTL = Duration.ofSeconds(60);

    private final BlogRepository blogRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public BlogService(BlogRepository blogRepository,
                       StringRedisTemplate redisTemplate,
                       ObjectMapper objectMapper) {
        this.blogRepository = blogRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    // 1. Đọc chi tiết Blog theo mô hình Cache-Aside (TTL 60s) + đếm view
    public BlogResponse getBlogById(Long id) {
        String cacheKey = BLOG_CACHE_PREFIX + id;
        BlogResponse response = readFromCache(cacheKey); // Hỏi Redis trước

        if (response == null) {
            // Cache MISS -> Query PostgreSQL rồi lưu JSON vào Redis 60 giây
            response = toResponse(findBlogOrThrow(id));
            writeToCache(cacheKey, response);
        }

        // Cộng +1 lượt xem (INCR) và +1 điểm xếp hạng (ZINCRBY) trên Redis
        redisTemplate.opsForValue().increment(BLOG_VIEW_PREFIX + id);
        redisTemplate.opsForZSet().incrementScore(BLOG_RANKING_KEY, "blog:" + id, 1);
        return response;
    }

    // 2. Lấy Top N bài xem nhiều nhất từ Redis ZSet
    public Map<String, Double> getTopViewedBlogs(int limit) {
        int safeLimit = Math.min(Math.max(1, limit), 20);
        Set<ZSetOperations.TypedTuple<String>> topEntries =
                redisTemplate.opsForZSet().reverseRangeWithScores(BLOG_RANKING_KEY, 0, safeLimit - 1L);

        Map<String, Double> ranking = new LinkedHashMap<>();
        if (topEntries != null) {
            for (var entry : topEntries) {
                if (entry.getValue() != null && entry.getScore() != null) {
                    ranking.put(entry.getValue(), entry.getScore());
                }
            }
        }
        return ranking;
    }

    // 3. Xóa cache khi sửa/xóa bài trong PostgreSQL (Cache Invalidation)
    public BlogResponse updateBlog(Long id, BlogRequest request) {
        Blog blog = findBlogOrThrow(id);
        // ... cập nhật field và save xuống DB ...
        Blog updated = blogRepository.save(blog);
        redisTemplate.delete(BLOG_CACHE_PREFIX + id); // Xóa cache cũ!
        return toResponse(updated);
    }

    private BlogResponse readFromCache(String cacheKey) {
        try {
            String json = redisTemplate.opsForValue().get(cacheKey); // GET cacheKey
            return json != null ? objectMapper.readValue(json, BlogResponse.class) : null;
        } catch (Exception ex) {
            return null; // Redis lỗi vẫn fallback xuống DB bình thường
        }
    }

    private void writeToCache(String cacheKey, BlogResponse response) {
        try {
            String json = objectMapper.writeValueAsString(response);
            redisTemplate.opsForValue().set(cacheKey, json, BLOG_CACHE_TTL); // SET cacheKey json EX 60
        } catch (Exception ignored) {}
    }
}
```

#### Cách kiểm tra kết quả & Lưu ý khi Update
1. Gọi `GET http://localhost:8085/api/blogs/1` **2 lần liên tiếp**:
   - Lần 1: log in `[Redis MISS]` + thấy câu SQL `Hibernate: select ...`.
   - Lần 2: log in `[Redis HIT]` + **0 câu SQL**.
2. Kiểm tra trực tiếp trong Redis:
   ```bash
   docker exec -it redis redis-cli
   # KEYS blog:*   |   TTL blog:detail:1   |   ZREVRANGE blog:ranking 0 -1 WITHSCORES
   ```
3. **Tại sao khi `updateBlog` lại chọn Xóa cache (`DEL`) thay vì Ghi đè (`SET`)?**
   - Xóa cache (`evictBlogCache`) an toàn hơn khi có 2 người sửa cùng lúc (tránh race condition ghi nhầm dữ liệu cũ đè lên bản mới).
   - Lưu ý: nếu sửa thẳng trong DBeaver bằng SQL (không qua API `PUT`) hoặc sửa tên ở bảng liên kết `users`, cache của `blog` sẽ tạm giữ giá trị cũ tối đa bằng thời gian **TTL (60s)**.

---

### D. Tài liệu tham khảo chính thống & Công cụ xem Redis
- **Spring Data Redis Reference Docs (Chính chủ Spring):** https://docs.spring.io/spring-data/redis/reference/
- **Hướng dẫn `RedisTemplate` & `StringRedisTemplate`:** https://docs.spring.io/spring-data/redis/reference/redis/template.html
- **Bảng lệnh Redis gốc (`SET`, `GET`, `INCR`, `ZINCRBY`, `LPUSH`...):** https://redis.io/docs/latest/commands/
- **Tài liệu Java Client Lettuce (chạy dưới `spring-boot-starter-data-redis`):** https://redis.io/docs/latest/develop/clients/lettuce/
- **Tra nhanh trong IDE & GUI:** Giữ `Cmd + Click` vào `opsForValue()` / `opsForZSet()` trong code Java để xem toàn bộ method của Spring Data Redis; có thể tải **Redis Insight** (miễn phí) để xem Key/JSON/TTL bằng giao diện giống DBeaver.

---

## 12. Syntax SQL Thực Chiến (PostgreSQL trên `blog` & `users`)

> Bạn có thể mở **DBeaver** → kết nối `demo_db` → **New SQL Script** để chạy thử trực tiếp mọi câu SQL dưới đây trên 2 bảng `users` và `blog`.

### A. CRUD cơ bản (`INSERT`, `SELECT`, `WHERE`, `ORDER BY`, `LIMIT`, `UPDATE`, `DELETE`)

```sql
-- 1. INSERT: Thêm dữ liệu mới
INSERT INTO users (name, email)
VALUES ('Trần Minh Tâm', 'tam.tran@example.com');

INSERT INTO blog (title, content, author, created_at, user_id)
VALUES ('Học SQL PostgreSQL', 'Nội dung chi tiết...', 'Trần Minh Tâm', NOW(), 1);

-- 2. SELECT & DISTINCT: Đọc dữ liệu & lọc trùng
SELECT id, title, author FROM blog;
SELECT DISTINCT author FROM blog; -- Lấy danh sách tác giả không trùng

-- 3. WHERE: Lọc điều kiện (PostgreSQL có ILIKE tìm không phân biệt hoa/thường)
SELECT * FROM blog WHERE id = 1;
SELECT * FROM blog WHERE title ILIKE '%docker%';        -- Chứa "docker" (ko phân biệt hoa/thường)
SELECT * FROM blog WHERE id IN (1, 2, 203);             -- Nằm trong danh sách ID
SELECT * FROM blog WHERE user_id IS NULL;               -- Kiểm tra NULL (phải dùng IS NULL, ko dùng = NULL)
SELECT * FROM blog WHERE created_at BETWEEN '2026-12-01' AND '2026-12-31';

-- 4. ORDER BY + LIMIT + OFFSET: Sắp xếp & Phân trang (tương đương Pageable của Spring)
SELECT id, title, author, created_at
FROM blog
ORDER BY id DESC
LIMIT 10 OFFSET 0; -- Trang 0 lấy 10 bài mới nhất (Trang 1 thì OFFSET 10)

-- 5. UPDATE: Cập nhật dữ liệu (⚠️ LUÔN PHẢI CÓ WHERE!)
UPDATE blog
SET title = 'Tiêu đề mới', user_id = 1
WHERE id = 1;

-- Đồng bộ user_id hàng loạt cho các bài cũ
UPDATE blog SET user_id = 2 WHERE author = 'An' AND user_id IS NULL;

-- 6. DELETE: Xóa dữ liệu (⚠️ LUÔN PHẢI CÓ WHERE!)
DELETE FROM blog WHERE id = 204;
```

---

### B. Nối bảng (`INNER JOIN` vs `LEFT JOIN`) — `users` ↔ `blog`

```sql
-- 1. INNER JOIN: Chỉ lấy các bài Blog ĐÃ có user_id khớp bên bảng users (bỏ qua bài user_id = NULL)
SELECT b.id AS blog_id, b.title, u.name AS user_name, u.email
FROM blog b
INNER JOIN users u ON b.user_id = u.id
ORDER BY b.id DESC;

-- 2. LEFT JOIN: Lấy TẤT CẢ bài Blog bên trái (kể cả 202 bài cũ có user_id = NULL -> user_name sẽ là NULL)
SELECT b.id AS blog_id, b.title, u.name AS user_name
FROM blog b
LEFT JOIN users u ON b.user_id = u.id;

-- 3. LEFT JOIN từ phía users: Xem mỗi User đã viết bao nhiêu bài (kể cả User chưa viết bài nào = 0)
SELECT u.id, u.name, COUNT(b.id) AS total_blogs
FROM users u
LEFT JOIN blog b ON u.id = b.user_id
GROUP BY u.id, u.name
ORDER BY total_blogs DESC;
```

---

### C. Thống kê (`GROUP BY` + `HAVING` + Hàm tổng hợp)

Thứ tự chạy chuẩn của 1 câu `SELECT` (hay hỏi phỏng vấn SQL):
`FROM / JOIN` → `WHERE` (lọc dòng trước khi gom) → `GROUP BY` (gom nhóm) → `HAVING` (lọc **sau khi** đã gom nhóm) → `SELECT` → `ORDER BY` → `LIMIT`.

```sql
-- Đếm số bài viết theo từng tác giả (bản SQL của GET /api/blogs/stats)
SELECT author, COUNT(*) AS total_posts
FROM blog
WHERE author IS NOT NULL
GROUP BY author
HAVING COUNT(*) >= 10           -- Chỉ lấy tác giả có từ 10 bài trở lên (dùng HAVING vì lọc theo COUNT)
ORDER BY total_posts DESC;

-- Đếm số bài viết theo từng ngày (bản SQL của GET /api/blogs/stats/by-date)
SELECT DATE(created_at) AS post_date, COUNT(*) AS total_posts
FROM blog
GROUP BY DATE(created_at)
ORDER BY post_date ASC;
```

---

### D. DDL & Index (`CREATE TABLE`, `FOREIGN KEY`, `CREATE INDEX`)

```sql
-- Tạo bảng và khóa ngoại (nếu tự tạo bằng tay thay vì để Hibernate ddl-auto=update)
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE
);

ALTER TABLE blog
ADD CONSTRAINT fk_blog_user FOREIGN KEY (user_id) REFERENCES users(id);

-- Tạo Index để tìm kiếm / JOIN theo user_id và created_at nhanh hơn khi bảng có hàng triệu dòng
CREATE INDEX idx_blog_user_id ON blog(user_id);
CREATE INDEX idx_blog_created_at ON blog(created_at DESC);
```

---

### E. Viết SQL trong Spring Data JPA (`@Query` JPQL vs Native Query)

1. **JPQL** (mặc định — viết theo **tên Class Entity và tên biến Java**, Hibernate tự dịch sang SQL tương ứng từng loại DB):
   ```java
   @Query("SELECT b FROM Blog b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :kw, '%'))")
   List<Blog> searchByTitle(@Param("kw") String keyword);
   ```
2. **Native SQL** (`nativeQuery = true` — viết đúng **tên bảng và tên cột trong PostgreSQL**, dùng khi cần cú pháp đặc thù như `ILIKE`, `DATE()`, `LIMIT`...):
   ```java
   @Query(value = "SELECT * FROM blog WHERE title ILIKE CONCAT('%', :kw, '%')", nativeQuery = true)
   List<Blog> searchNative(@Param("kw") String keyword);
   ```
3. **Update / Delete bằng `@Query`:** Bắt buộc gắn thêm `@Modifying` ở Repository và `@Transactional` ở Service:
   ```java
   @Modifying
   @Query("UPDATE Blog b SET b.user = :user WHERE b.author = :authorName")
   int linkOldBlogsToUser(@Param("authorName") String authorName, @Param("user") User user);
   ```

---

## 13. API Gateway & Lộ trình học tiếp lên Junior Java

### A. API Gateway (Spring Cloud Gateway) là gì & Khi nào dùng?
- Là **cổng điều phối duy nhất** đứng trước nhiều Microservices: Frontend chỉ gọi cổng `8080`, Gateway tự định tuyến `/api/blogs/**` → Blog Service (`8082`), `/api/users/**` → User Service (`8081`), đồng thời kiểm tra JWT, Rate Limit, CORS.
- **Lưu ý thực tế:** Khi project chỉ có **1 app Monolith**, chưa cần lắp API Gateway. Nếu muốn thử tách riêng 1 project Gateway, chọn **Spring Cloud Reactive Gateway** (chạy WebFlux/Netty — **không** chọn chung `Spring Web` MVC).

### B. Checklist 6 bước khi thêm 1 Resource mới (vd `Comment`, `Tag`)
1. Tạo **Entity** (`@Entity`, `@Table`, `@Id`, `@ManyToOne` nếu nối bảng).
2. Tạo **Repository** (`extends JpaRepository<Entity, Long>`).
3. Tạo **Request DTO** & **Response DTO**.
4. Tạo **Service** (CRUD, phân trang `Pageable`, xử lý not found).
5. Tạo **Controller** (`@RestController`, `@RequestMapping("/api/...")`).
6. Test đủ case thành công (`200`/`201`/`204`) và case lỗi (`400`/`404`).

### C. Bước tiếp theo để hoàn thiện trình độ Junior Java
1. **Validation (`@Valid`) & `GlobalExceptionHandler`** (nâng cấp từ `ResponseStatusException`).
2. **Spring Security + JWT** (Register mã hóa password bằng `BCrypt`, Login trả JWT Token, chỉ tác giả hoặc Admin mới sửa/xóa được bài Blog của mình).
3. **Unit Test & Integration Test** (`JUnit 5` + `Mockito` + `MockMvc`) cho `BlogService` và `BlogController`.
4. **Database Migration (Flyway)** & **Docker Compose** (đóng gói Spring Boot + PostgreSQL chạy bằng 1 lệnh).
