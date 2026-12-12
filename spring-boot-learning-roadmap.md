# 🗺️ Lộ Trình Học Java Spring Boot Theo Thứ Tự (Từ Số 0 Đến Đi Làm)

Bám sát đúng bản đồ **roadmap.sh** bạn vừa gửi, nhưng sắp xếp lại theo **thứ tự học thực tế** (từ dễ đến khó, học cái gì dùng được ngay cái đó, tránh bị ngợp).

```mermaid
flowchart TD
    G1["1. Java Core & Java 8+ (Nền móng)"] --> G2["2. Spring Core (IoC, DI, Bean, Scope, AOP)"]
    G2 --> G3["3. Spring Boot Essentials (Starters, AutoConfig, Server, Profiles)"]
    G3 --> G4["4. Spring MVC & REST API (Controller, DTO, Validation, Exception)"]
    G4 --> G5["5. Spring Data JPA & Hibernate (Entity, Relation, Transaction)"]
    G5 --> G6["6. Spring Security & JWT (Login, Phân quyền)"]
    G6 --> G7["7. Testing (JUnit 5, Mockito, MockMvc)"]
    G7 --> G8["8. Production & Microservices (Actuator, Docker, Redis, Spring Cloud)"]
```

---

## GIAI ĐOẠN 1: Java Core & Java 8+ (Bắt buộc vững trước khi vào Spring)
> Mục tiêu: Đọc hiểu được code Spring Boot mà không bị "lú" cú pháp.

### 1.1. OOP & Interface
* **Giải thích:** Spring xoay quanh việc tách phần "khai báo làm gì" (`interface`) và "làm như thế nào" (`class implements`). Nếu không hiểu `interface`, bạn sẽ không hiểu `ProductService` và `ProductServiceImpl`.
* **Ví dụ:** Hợp đồng (`interface`) quy định "phải biết thanh toán", còn MoMo hay VNPay (`class`) tự viết cách thanh toán riêng.
* **Code mẫu:**
```java
public interface Payment {
    void pay(double amount);
}

public class MomoPayment implements Payment {
    @Override
    public void pay(double amount) {
        System.out.println("Thanh toán qua MoMo: " + amount);
    }
}
```

### 1.2. Collections (`List`, `Set`, `Map`)
* **Giải thích:** API lúc nào cũng trả về danh sách sản phẩm (`List`) hoặc cặp key-value (`Map`).
* **Code mẫu:**
```java
List<String> names = new ArrayList<>();
names.add("iPhone");

Map<String, Double> prices = new LinkedHashMap<>();
prices.put("iPhone", 999.0);
```

### 1.3. Java 8+: Lambda, Stream API & `Optional`
* **Giải thích:** Spring Data JPA trả về `Optional<Product>` để tránh lỗi `NullPointerException`, còn Service hay dùng `.stream()` để biến đổi `Entity` sang `DTO`.
* **Code mẫu:**
```java
// Stream API: Lọc sản phẩm giá > 500 rồi lấy tên
List<String> expensiveNames = products.stream()
        .filter(p -> p.getPrice() > 500)
        .map(Product::getName)
        .toList();

// Optional: Tìm theo id, không có thì báo lỗi
Product product = productRepository.findById(1L)
        .orElseThrow(() -> new RuntimeException("Không tìm thấy!"));
```

### 1.4. Annotation (`@`)
* **Giải thích:** Là "nhãn dán" gắn lên class/hàm/biến để báo cho Java hoặc Spring biết phải làm gì với nó (giống tem dán lên thùng hàng).

---

## GIAI ĐOẠN 2: Spring Core (Trái tim của Spring)
> Tương ứng nhánh **Introduction** bên phải trong ảnh roadmap của bạn.

### 2.1. Tại sao dùng Spring? & Spring IoC Container
* **Giải thích:** Bình thường muốn dùng class khác bạn phải tự `new Object()`. Khi dự án có 500 class, việc tự `new` và truyền qua lại sẽ rối tung. **IoC (Inversion of Control)** nghĩa là bạn giao quyền tạo và quản lý object đó cho Spring ("kho chứa" `ApplicationContext`).
* **Bean là gì?** Là object nằm trong kho của Spring, do Spring tự tạo và quản lý vòng đời.

### 2.2. Dependency Injection (DI)
* **Giải thích:** Thay vì `Service` tự tạo `Repository` bên trong nó, Spring sẽ "tiêm" (inject) `Repository` từ bên ngoài vào qua Constructor.
* **Code mẫu:**
```java
// ❌ Cách cũ (gắn chặt, khó sửa, khó test)
public class ProductService {
    private ProductRepository repo = new ProductRepository();
}

// ✅ Cách Spring (Constructor Injection)
@Service
public class ProductService {
    private final ProductRepository repo;

    // Spring tự tìm Bean ProductRepository đưa vào đây
    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }
}
```

### 2.3. Annotations tạo Bean & Configuration
* `@Component`: Gắn lên class tiện ích do bạn tự viết.
* `@Service`: Gắn lên lớp xử lý nghiệp vụ.
* `@Repository`: Gắn lên lớp làm việc với Database.
* `@Controller` / `@RestController`: Gắn lên lớp tiếp nhận request web/API.
* `@Configuration` + `@Bean`: Dùng khi bạn muốn đưa một class của **thư viện ngoài** (bạn không sửa code gốc của họ được) vào kho Bean của Spring.
* **Code mẫu:**
```java
@Configuration
public class AppConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Class của thư viện ngoài
    }
}
```

### 2.4. Spring Bean Scope
* **Giải thích:** Quy định "một Bean được tạo mấy lần?".
  * `singleton` (mặc định): Tạo **1 bản duy nhất** dùng chung cho cả app.
  * `prototype`: Mỗi lần ai xin là tạo **1 bản mới**.
  * `request` / `session`: Tồn tại theo mỗi HTTP request hoặc phiên đăng nhập.
* **Code mẫu:**
```java
@Component
@Scope("prototype")
public class CartSession { ... }
```

### 2.5. Spring AOP (Aspect-Oriented Programming)
* **Giải thích:** Những việc lặp lại ở mọi nơi như **ghi log, đo thời gian chạy, kiểm tra quyền, transaction** không nên copy-paste vào từng hàm. AOP giúp bạn viết 1 chỗ rồi tự động "bọc" quanh các hàm khác.
* **Code mẫu:**
```java
@Aspect
@Component
public class LoggingAspect {
    // Tự động chạy trước mọi hàm trong package service
    @Before("execution(* com.example.demo.service.*.*(..))")
    public void logBefore(JoinPoint joinPoint) {
        System.out.println("Đang gọi hàm: " + joinPoint.getSignature().getName());
    }
}
```

---

## GIAI ĐOẠN 3: Spring Boot Essentials
> Tương ứng cột **Spring Boot** ở giữa ảnh roadmap.

### 3.1. Spring Boot Starters
* **Giải thích:** Ngày xưa dùng Spring thuần phải tự kiếm 20 thư viện ghép vào, rất dễ lệch phiên bản. **Starter** là "combo đóng gói sẵn". Cần làm web thì thêm `spring-boot-starter-web`, cần làm DB thì thêm `spring-boot-starter-data-jpa`.
* **Code (`build.gradle`):**
```groovy
implementation 'org.springframework.boot:spring-boot-starter-webmvc'
implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
```

### 3.2. Auto-Configuration
* **Giải thích:** Spring Boot nhìn vào các thư viện bạn đã cài và file `application.properties` để **tự cấu hình sẵn** cho bạn. Ví dụ: thấy có PostgreSQL driver + URL DB -> tự tạo `DataSource` và `HikariCP` connection pool mà không cần bạn viết 1 dòng XML nào.
* Điểm bắt đầu luôn là `@SpringBootApplication` (gồm `@SpringBootConfiguration` + `@EnableAutoConfiguration` + `@ComponentScan`).

### 3.3. Embedded Server (Tomcat nhúng sẵn)
* **Giải thích:** Ngày xưa phải cài riêng Tomcat server rồi build file `.war` ném vào. Nay Tomcat đã nhúng sẵn bên trong ứng dụng Spring Boot -> chạy hàm `main()` là web chạy luôn trên port `8080`.

### 3.4. Profiles & Configuration (`application.properties` / `.yml`)
* **Giải thích:** Máy cá nhân dùng DB local, lên server thật dùng DB production. Profiles giúp tách cấu hình theo môi trường: `application-dev.properties`, `application-prod.properties`.
* **Code (`application.properties`):**
```properties
spring.profiles.active=dev
server.port=8080
```

### 3.5. Spring Boot Actuator
* **Giải thích:** "Bảng đồng hồ sức khỏe" của server. Chỉ cần thêm `spring-boot-starter-actuator`, bạn có ngay endpoint `/actuator/health` để biết app sống hay chết, RAM đang tốn bao nhiêu.

---

## GIAI ĐOẠN 4: Spring MVC & RESTful API
> Tương ứng nhánh **Spring MVC** phía dưới ảnh roadmap.

### 4.1. Luồng chạy của Spring MVC (`DispatcherServlet`)
* **Giải thích:** Mọi request từ trình duyệt/app đều đi qua một "cổng chính" duy nhất là `DispatcherServlet`. Nó giống lễ tân: xem URL là gì rồi chuyển đúng tới `@RestController` xử lý.

### 4.2. Controller, Mapping & DTO
* `@RestController` = `@Controller` + `@ResponseBody` (trả thẳng JSON thay vì HTML).
* `@RequestBody`: Đọc JSON từ client gửi lên chuyển thành Java Object.
* `@PathVariable`: Lấy biến trên đường dẫn (`/api/products/5` -> `id = 5`).
* `@RequestParam`: Lấy tham số sau dấu `?` (`/api/products?keyword=iphone`).
* **DTO (Data Transfer Object):** Tách `ProductRequest` (dữ liệu nhận vào) và `ProductResponse` (dữ liệu trả ra) để **không lộ cấu trúc bảng Entity** ra ngoài.

### 4.3. Validation (`@Valid`) — Kiểm tra dữ liệu đầu vào
* **Giải thích:** Không cho phép client gửi tên rỗng hoặc giá âm vào DB.
* **Code mẫu:**
```java
// Trong ProductRequest.java
public class ProductRequest {
    @NotBlank(message = "Tên sản phẩm không được để trống")
    private String name;

    @Positive(message = "Giá phải lớn hơn 0")
    private Double price;
}

// Trong ProductController.java
@PostMapping
public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(request));
}
```

### 4.4. Global Exception Handling (`@RestControllerAdvice`)
* **Giải thích:** Khi không tìm thấy sản phẩm (`RuntimeException`), thay vì trả về lỗi 500 xấu xí, ta gom xử lý lỗi về một nơi để trả JSON `404 Not Found` gọn gàng.
* **Code mẫu:**
```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }
}
```

---

## GIAI ĐOẠN 5: Spring Data JPA & Hibernate
> Tương ứng nhánh **Spring Data** và **Hibernate** bên trái ảnh roadmap.

### 5.1. JDBC vs Hibernate vs Spring Data JPA
* **JDBC:** Phải tự viết SQL thuần, tự mở kết nối, tự map từng cột `rs.getString("name")` -> cực dài.
* **Hibernate (ORM):** Biến Class Java (`@Entity`) thành Bảng DB (`@Table`) và ngược lại.
* **Spring Data JPA:** Lớp bọc bên trên Hibernate. Bạn chỉ cần viết `interface` kế thừa `JpaRepository`, nó **tự sinh luôn code SQL** cho `save()`, `findById()`, `findAll()`, `deleteById()`.

### 5.2. Entity Lifecycle (4 trạng thái của Entity)
1. **Transient:** Mới `new Product(...)`, DB chưa biết gì về nó.
2. **Managed (Persistent):** Đã lưu hoặc mới lấy từ DB lên trong một Transaction -> mọi thay đổi bằng `setPrice(...)` Hibernate sẽ tự theo dõi (**Dirty Checking**) và tự chạy `UPDATE`.
3. **Detached:** Hết Transaction/Session, Hibernate ngừng theo dõi.
4. **Removed:** Đã gọi `delete()`, chờ xóa khỏi DB.

### 5.3. Relationships (Quan hệ giữa các bảng)
* **Ví dụ thực tế:** 1 Danh mục (`Category`) có nhiều Sản phẩm (`Product`) -> `@OneToMany` & `@ManyToOne`.
* **Code mẫu:**
```java
@Entity
public class Category {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<Product> products;
}

@Entity
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id") // Tạo cột khóa ngoại category_id trong bảng products
    private Category category;
}
```
> [!TIP]
> Luôn ưu tiên `FetchType.LAZY` (chỉ lấy bảng liên kết khi cần) để tránh chậm hệ thống và tránh lỗi **N+1 Query**.

### 5.4. Transactions (`@Transactional`)
* **Giải thích:** Đảm bảo nguyên tắc **"được ăn cả, ngã về không"** (All or Nothing).
* **Ví dụ:** Chuyển tiền: trừ tiền tài khoản A -> cộng tiền tài khoản B. Nếu bước cộng tiền B bị lỗi sập mạng, `@Transactional` sẽ tự **Rollback** trả lại tiền cho A.
* **Code mẫu:**
```java
@Service
public class OrderService {
    @Transactional // Nếu có RuntimeException xảy ra bên trong, mọi câu SQL sẽ bị hủy bỏ
    public void placeOrder(OrderRequest req) {
        productRepo.decreaseStock(req.getProductId(), req.getQty());
        orderRepo.save(new Order(req));
    }
}
```

### 5.5. Phân trang & Query tùy chỉnh
```java
public interface ProductRepository extends JpaRepository<Product, Long> {
    // Derived Query: Spring tự dịch tên hàm thành WHERE name LIKE %...%
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
```

---

## GIAI ĐOẠN 6: Spring Security & JWT
> Tương ứng nhánh **Spring Security** phía trên bên trái ảnh roadmap.

### 6.1. Authentication vs Authorization
* **Authentication (Xác thực):** *Bạn là ai?* (Đăng nhập username/password, Google OAuth2).
* **Authorization (Phân quyền):** *Bạn được làm gì?* (Role `USER` chỉ được xem sản phẩm; Role `ADMIN` mới được xóa sản phẩm).

### 6.2. Cơ chế Security Filter Chain & JWT
* **Giải thích:** Mọi request trước khi chạm tới Controller đều phải đi qua hàng rào các bộ lọc (**Filter Chain**).
* **Luồng JWT (Stateless - phổ biến nhất cho REST API):**
  1. User gửi `username/password` tới `/api/auth/login`.
  2. Server kiểm tra đúng -> Ký và trả về chuỗi **JWT Token**.
  3. Các request sau, User kẹp token vào Header: `Authorization: Bearer <token>`.
  4. `JwtAuthenticationFilter` kiểm tra chữ ký token -> Hợp lệ thì cho đi tiếp vào Controller.
* **Code mẫu cấu hình cơ bản:**
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable()) // Tắt CSRF khi làm REST API dùng JWT
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()         // Ai cũng vào được
                        .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN") // Chỉ ADMIN
                        .anyRequest().authenticated()                        // Còn lại phải đăng nhập
                )
                .build();
    }
}
```

---

## GIAI ĐOẠN 7: Testing
> Tương ứng phần **Testing** ở đáy ảnh roadmap (`MockMvc`, `@SpringBootTest`, `JPA Test`).

* **Unit Test (JUnit 5 + Mockito):** Test riêng 1 hàm trong `ProductService` mà **không cần bật DB** (giả lập Repository trả về dữ liệu giả).
* **Controller Test (`@WebMvcTest` + `MockMvc`):** Giả lập gọi HTTP GET/POST xem API có trả về đúng status 200/404 và JSON không.
* **Integration Test (`@SpringBootTest`):** Bật toàn bộ app lên để test luồng chạy thật từ đầu đến cuối.
* **Code mẫu Unit Test với Mockito:**
```java
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    private ProductRepository productRepository; // Giả lập Repo

    @InjectMocks
    private ProductServiceImpl productService; // Inject Repo giả vào Service

    @Test
    void getProductById_ShouldReturnProduct() {
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(new Product("iPhone", 999.0)));

        ProductResponse res = productService.getProductById(1L);
        assertEquals("iPhone", res.getName());
    }
}
```

---

## GIAI ĐOẠN 8: Nâng cao, Performance & Microservices
> Chỉ học khi đã làm thành thạo 1-2 project Monolith hoàn chỉnh ở Giai đoạn 1 → 7!

1. **Redis Caching (`@Cacheable`):** Lưu dữ liệu hay đọc vào RAM Redis để giảm tải cho PostgreSQL.
2. **Docker:** Đóng gói app Spring Boot + PostgreSQL thành container để chạy giống hệt nhau trên mọi máy (`Dockerfile`, `docker-compose.yml`).
3. **Database Migration (Flyway):** Quản lý thay đổi bảng DB bằng file SQL có đánh số phiên bản (`V1__init.sql`, `V2__add_category.sql`) thay vì `ddl-auto=update`.
4. **Microservices & Spring Cloud:** Tách 1 app lớn thành nhiều service nhỏ (`UserService`, `ProductService`, `OrderService`) giao tiếp qua:
   * **API Gateway:** Cổng vào duy nhất định tuyến request.
   * **Eureka:** Danh bạ giúp các service tìm thấy địa chỉ IP của nhau.
   * **OpenFeign:** Gọi HTTP giữa các service gọn như gọi interface Java.
   * **Circuit Breaker (Resilience4j):** Tự ngắt khi 1 service bị chết để không làm sập dây chuyền cả hệ thống.

---

## 🎯 Lời khuyên thực hành ngay trên project `demo` hiện tại của bạn
Đừng học lý thuyết suông! Bạn hãy nâng cấp chính project `demo` đang mở theo đúng 5 bài tập nhỏ này:
1. **Bài 1 (Giai đoạn 4):** Thêm `@Valid` cho `ProductRequest` + tạo `GlobalExceptionHandler` (`@RestControllerAdvice`) để khi tìm `id = 999` không bị lỗi 500.
2. **Bài 2 (Giai đoạn 5):** Tạo thêm bảng `Category` (`@Entity`), nối quan hệ `@OneToMany` / `@ManyToOne` với `Product`.
3. **Bài 3 (Giai đoạn 5):** Làm API tìm kiếm & phân trang sản phẩm (`Pageable`).
4. **Bài 4 (Giai đoạn 6):** Thêm Spring Security + JWT: Ai cũng xem được sản phẩm (`GET`), nhưng muốn thêm/xóa (`POST/DELETE`) phải đăng nhập.
5. **Bài 5 (Giai đoạn 7):** Viết 3 Unit Test cho `ProductServiceImpl` bằng JUnit 5 + Mockito.
