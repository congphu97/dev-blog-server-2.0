# Bộ 100 Câu Hỏi Ôn Tập & Phỏng Vấn Java Spring Boot (Kèm Gợi Ý Trả Lời)

---

## 📌 PHẦN 1: JAVA CORE & TÍNH NĂNG HIỆN ĐẠI (Câu 1 - 25)

### I. OOP & Cơ Bản
1. **4 tính chất cơ bản của OOP là gì? Cho ví dụ thực tế.**
   * *Gợi ý:* Đóng gói (Encapsulation), Kế thừa (Inheritance), Đa hình (Polymorphism), Trừu tượng (Abstraction).
2. **Sự khác nhau giữa `Abstract Class` và `Interface` trong Java?**
   * *Gợi ý:* Abstract class dùng cho quan hệ "is-a", có thể chứa state (instance variables) và constructor. Interface dùng cho "can-do", từ Java 8 hỗ trợ `default` và `static` method.
3. **Phân biệt `==` và method `.equals()` trong Java?**
   * *Gợi ý:* `==` so sánh tham chiếu vùng nhớ (memory address) hoặc giá trị nguyên thủy. `.equals()` so sánh nội dung logic của đối tượng (cần override cùng `hashCode()`).
4. **Tại sao khi override `equals()` thì bắt buộc phải override `hashCode()`?**
   * *Gợi ý:* Khế ước (Contract): nếu 2 object bằng nhau theo `equals()`, chúng bắt buộc phải trả về cùng mã `hashCode()`, nếu không các collection như `HashMap`, `HashSet` sẽ hoạt động sai.
5. **Tính bất biến (Immutability) của `String` là gì? Tại sao String lại immutable?**
   * *Gợi ý:* Khi tạo ra thì không sửa được giá trị trong String Pool. Giúp an toàn đa luồng (Thread-safe), tối ưu bộ nhớ qua String Constant Pool, và bảo mật (dùng làm key cache, URL, DB connection).
6. **Phân biệt `String`, `StringBuilder` và `StringBuffer`?**
   * *Gợi ý:* `String` immutable (chậm khi nối chuỗi nhiều). `StringBuilder` mutable, hiệu năng cao, non-thread-safe. `StringBuffer` mutable, thread-safe (có `synchronized`).
7. **`final`, `finally`, và `finalize` khác nhau như thế nào?**
   * *Gợi ý:* `final` (từ khóa: biến hằng số, method không cho override, class không cho kế thừa). `finally` (block luôn chạy trong try-catch). `finalize` (method của Object dọn dẹp trước khi GC, đã bị deprecated).

### II. Collections & Exception
8. **Phân biệt `ArrayList` và `LinkedList`? Khi nào nên dùng loại nào?**
   * *Gợi ý:* `ArrayList` dựa trên mảng động, truy xuất ngẫu nhiên $O(1)$, chèn/xóa ở giữa $O(n)$. `LinkedList` danh sách liên kết đôi, chèn/xóa $O(1)$ nếu đã ở đúng node, truy xuất $O(n)$.
9. **Cơ chế hoạt động bên trong của `HashMap` trong Java là gì?**
   * *Gợi ý:* Dùng mảng các Node (Buckets). Tính `hash(key) -> index`. Khi va chạm (collision) dùng LinkedList; từ Java 8 nếu số phần tử trong 1 bucket > 8 thì chuyển thành Red-Black Tree ($O(\log n)$).
10. **Sự khác biệt giữa `HashMap` và `ConcurrentHashMap`?**
    * *Gợi ý:* `HashMap` không an toàn đa luồng. `ConcurrentHashMap` an toàn đa luồng, dùng kỹ thuật khóa theo phân đoạn (bucket-level locking / CAS) thay vì khóa toàn bộ bảng như `Hashtable`.
11. **Phân biệt `Comparable` và `Comparator`?**
    * *Gợi ý:* `Comparable` (interface nội tại class, override `compareTo()`, sắp xếp tự nhiên). `Comparator` (tách riêng bên ngoài, override `compare()`, linh hoạt tạo nhiều tiêu chí sắp xếp).
12. **Phân biệt `Checked Exception` và `Unchecked Exception`?**
    * *Gợi ý:* Checked (kế thừa `Exception`, bắt buộc try-catch hoặc throws ở compile-time, ví dụ `IOException`, `SQLException`). Unchecked (kế thừa `RuntimeException`, phát sinh lúc runtime, ví dụ `NullPointerException`, `IndexOutOfBoundsException`).

### III. Java 8+ Features & Memory
13. **Lambda Expression và Functional Interface là gì?**
    * *Gợi ý:* Functional Interface chỉ có duy nhất 1 abstract method (`@FunctionalInterface`). Lambda là cú pháp ngắn gọn biểu diễn instance của Functional Interface.
14. **`Stream API` trong Java là gì? Phân biệt Intermediate Operation và Terminal Operation?**
    * *Gợi ý:* Stream là luồng dữ liệu tính toán theo phong cách hàm. Intermediate (`map`, `filter`, `sorted`) có tính chất lazy, trả về Stream mới. Terminal (`collect`, `forEach`, `count`, `reduce`) kích hoạt tính toán và trả về kết quả cuối.
15. **Method Reference `::` là gì? Cho ví dụ.**
    * *Gợi ý:* Cú pháp viết tắt của Lambda khi chỉ gọi lại method có sẵn, ví dụ: `String::toUpperCase` thay vì `s -> s.toUpperCase()`.
16. **Class `Optional` dùng để làm gì? Nêu best practice khi dùng.**
    * *Gợi ý:* Dùng làm kiểu trả về của method để báo hiệu giá trị có thể vắng mặt, tránh lỗi `NullPointerException`. Tránh dùng `Optional` làm thuộc tính class hoặc tham số đầu vào method.
17. **Java Memory Model: Phân biệt `Stack Memory` và `Heap Memory`?**
    * *Gợi ý:* Stack lưu lời gọi hàm, biến nguyên thủy và con trỏ tham chiếu cục bộ (giải phóng khi hết scope hàm). Heap lưu trữ toàn bộ các object được tạo bằng từ khóa `new` (được Garbage Collector quản lý).
18. **Garbage Collector (GC) trong Java hoạt động như thế nào?**
    * *Gợi ý:* Thu hồi bộ nhớ Heap của các object không còn tham chiếu (unreachable). Cơ chế phân vùng Generational Heap (Young Generation: Eden, Survivor S0/S1; Old Generation; Metaspace).
19. **`record` trong Java (từ Java 14/16+) là gì?**
    * *Gợi ý:* Loại class đặc biệt dùng làm dữ liệu bất biến (DTO), tự động sinh constructor, getter, `equals()`, `hashCode()`, và `toString()`.

---

## 📌 PHẦN 2: SPRING FRAMEWORK & CORE CONCEPTS (Câu 20 - 40)

20. **Spring Framework là gì? Tại sao lại dùng Spring?**
    * *Gợi ý:* Framework toàn diện cho enterprise Java, cung cấp IoC Container, quản lý lifecycle của Bean, giảm ghép nối (loose coupling), tích hợp dễ dàng với DB, security, messaging.
21. **Inversion of Control (IoC) và Dependency Injection (DI) là gì?**
    * *Gợi ý:* IoC: Đảo ngược quyền điều khiển - framework quản lý luồng khởi tạo object thay vì lập trình viên `new`. DI: Cách thức cụ thể để đưa phụ thuộc vào bean (thông qua constructor, setter, hoặc field).
22. **Có bao nhiêu cách inject dependency trong Spring? Cách nào được khuyên dùng nhất?**
    * *Gợi ý:* 3 cách: Field Injection (`@Autowired`), Setter Injection, Constructor Injection. **Constructor Injection** được khuyên dùng vì giúp bean immutable, dễ viết unit test, và phát hiện lỗi phụ thuộc vòng tròn sớm.
23. **Spring Bean là gì?**
    * *Gợi ý:* Đối tượng được khởi tạo, lắp ráp và quản lý vòng đời bởi Spring IoC Container.
24. **Vòng đời (Lifecycle) của một Spring Bean diễn ra như thế nào?**
    * *Gợi ý:* Instantiate -> Populate Properties -> BeanNameAware / BeanFactoryAware -> BeanPostProcessor (Before) -> `@PostConstruct` / InitializingBean -> BeanPostProcessor (After) -> Bean sẵn sàng -> `@PreDestroy` / DisposableBean -> Destroy.
25. **Nêu các `Bean Scope` trong Spring? Mặc định là gì?**
    * *Gợi ý:* Mặc định là `singleton` (1 instance cho toàn container). Các scope khác: `prototype` (mỗi lần gọi tạo 1 instance mới), `request`, `session`, `application`, `websocket`.
26. **Phân biệt `@Component`, `@Service`, `@Repository`, `@Controller`?**
    * *Gợi ý:* Tất cả đều là Spring stereotype annotations. `@Component` dùng chung. `@Service` đánh dấu tầng nghiệp vụ. `@Repository` đánh dấu tầng truy cập dữ liệu (tự dịch exception SQL sang Spring DataAccessException). `@Controller` phục vụ tầng web.
27. **Phân biệt `@Configuration` và `@Component`?**
    * *Gợi ý:* `@Configuration` đánh dấu class cấu hình chứa các `@Bean` method. Khi gọi giữa các method `@Bean`, Spring dùng CGLIB proxy để đảm bảo singleton scope.
28. **Vấn đề Circular Dependency (phụ thuộc vòng tròn) là gì và cách xử lý?**
    * *Gợi ý:* Khi Bean A cần Bean B và Bean B lại cần Bean A. Xử lý: Tái cấu trúc code (tách logic sang Bean C), dùng `@Lazy`, hoặc chuyển sang Setter injection.
29. **Aspect-Oriented Programming (AOP) là gì? Các khái niệm JoinPoint, Pointcut, Advice?**
    * *Gợi ý:* Lập trình hướng khía cạnh, tách biệt các chức năng dùng chung (Cross-cutting concerns: logging, security, transaction). Pointcut định nghĩa vị trí áp dụng; Advice định nghĩa hành động thực hiện (Before, After, Around).

---

## 📌 PHẦN 3: SPRING BOOT ESSENTIALS (Câu 30 - 45)

30. **Sự khác nhau giữa Spring và Spring Boot?**
    * *Gợi ý:* Spring cần nhiều file XML hoặc class config phức tạp. Spring Boot bổ sung tính năng Auto-Configuration, Starters, máy chủ nhúng (Embedded Server) giúp "chạy ngay lập tức" (convention over configuration).
31. **Annotation `@SpringBootApplication` là tổ hợp của những annotation nào?**
    * *Gợi ý:* `@SpringBootConfiguration`, `@EnableAutoConfiguration`, `@ComponentScan`.
32. **Cơ chế Auto-Configuration hoạt động như thế nào?**
    * *Gợi ý:* Quét các điều kiện trên classpath dựa vào các file `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` và các điều kiện `@ConditionalOnClass`, `@ConditionalOnMissingBean`.
33. **Spring Boot Starter là gì?**
    * *Gợi ý:* Bộ gom các dependency và thư viện liên quan để người dùng chỉ cần import 1 starter duy nhất (ví dụ: `spring-boot-starter-web` tự kéo Jackson, Tomcat, Spring MVC,...).
34. **Spring Boot Actuator dùng để làm gì?**
    * *Gợi ý:* Cung cấp các endpoint theo dõi hệ thống (monitoring, metrics, health check: `/actuator/health`, `/actuator/metrics`, `/actuator/env`).
35. **Spring Profile là gì? Cách kích hoạt một profile?**
    * *Gợi ý:* Phân tách môi trường cấu hình (dev, staging, prod). Kích hoạt bằng `spring.profiles.active=prod` trong file properties, qua biến môi trường hoặc tham số JVM `-Dspring.profiles.active=prod`.
36. **Thứ tự ưu tiên nạp cấu hình trong Spring Boot (Config Precedence)?**
    * *Gợi ý:* Command line args > JVM System properties > OS Environment variables > `application-{profile}.properties` > `application.properties`.
37. **Làm sao để thay đổi port mặc định 8080 trong Spring Boot?**
    * *Gợi ý:* Khai báo `server.port=9090` trong `application.properties` hoặc biến môi trường `SERVER_PORT=9090`.

---

## 📌 PHẦN 4: RESTful API & SPRING MVC (Câu 46 - 65)

38. **RESTful API là gì? Nêu các ràng buộc cơ bản của REST.**
    * *Gợi ý:* Kiến trúc truyền tải trạng thái đại diện: Client-Server độc lập, Stateless (phi trạng thái), Cacheable, Uniform Interface, Layered System.
39. **Phân biệt `@Controller` và `@RestController`?**
    * *Gợi ý:* `@RestController` = `@Controller` + `@ResponseBody`. `@Controller` trả về View (HTML), `@RestController` tuần tự hóa trực tiếp dữ liệu trả về thành JSON/XML.
40. **Phân biệt `@RequestParam`, `@PathVariable`, và `@RequestBody`?**
    * *Gợi ý:* `@PathVariable` lấy tham số từ URL path (`/users/{id}`). `@RequestParam` lấy từ query params (`/users?page=1`). `@RequestBody` đọc body payload (JSON) ép kiểu vào Java Object.
41. **Các HTTP Method phổ biến và ý nghĩa? Phân biệt Idempotent và Non-idempotent?**
    * *Gợi ý:* `GET` (đọc), `POST` (tạo mới, non-idempotent), `PUT` (thay thế toàn bộ, idempotent), `PATCH` (sửa một phần), `DELETE` (xóa, idempotent). Idempotent nghĩa là gửi request 1 lần hay n lần kết quả trạng thái trên server vẫn như nhau.
42. **Ý nghĩa các HTTP Status Code phổ biến (200, 201, 204, 400, 401, 403, 404, 500)?**
    * *Gợi ý:* 200 OK, 201 Created, 204 No Content; 400 Bad Request, 401 Unauthorized (chưa xác thực), 403 Forbidden (không có quyền), 404 Not Found; 500 Internal Server Error.
43. **Cách xử lý lỗi tập trung trong Spring Boot với `@ControllerAdvice` / `@RestControllerAdvice`?**
    * *Gợi ý:* Dùng `@RestControllerAdvice` kết hợp với `@ExceptionHandler(ExceptionName.class)` để bắt lỗi toàn hệ thống và format về định dạng JSON chung (ErrorResponse).
44. **Cách validate dữ liệu đầu vào trong Spring Boot (`spring-boot-starter-validation`)?**
    * *Gợi ý:* Đặt annotation `@NotBlank`, `@NotNull`, `@Size`, `@Min`, `@Email` trên field của DTO và thêm `@Valid` ở tham số `@RequestBody` trong Controller.
45. **CORS (Cross-Origin Resource Sharing) là gì? Cách cấu hình trong Spring Boot?**
    * *Gợi ý:* Cơ chế bảo mật trình duyệt chặn request từ domain khác. Cấu hình bằng annotation `@CrossOrigin` trên Controller hoặc cài đặt `WebMvcConfigurer` thêm `addCorsMappings`.
46. **DispatcherServlet trong Spring MVC đóng vai trò gì?**
    * *Gợi ý:* Là Front Controller nhận toàn bộ request gửi đến, tìm HandlerMapping để tìm controller phù hợp, gọi Controller qua HandlerAdapter, và trả response về client.

---

## 📌 PHẦN 5: SPRING DATA JPA & DATABASE (Câu 66 - 85)

47. **Phân biệt JPA, Hibernate và Spring Data JPA?**
    * *Gợi ý:* JPA là đặc tả kỹ thuật/tiêu chuẩn (Specification). Hibernate là bản cài đặt cụ thể của JPA. Spring Data JPA là framework tầng trên giúp giảm thiểu boilerplate code bằng Repository interface.
48. **Entity Lifecycle trong JPA gồm những trạng thái nào?**
    * *Gợi ý:* **New/Transient** (vừa tạo bằng new, chưa gắn với session/DB), **Managed/Persistent** (nằm trong persistence context, được theo dõi thay đổi), **Detached** (tách khỏi session), **Removed** (đã đánh dấu xóa).
49. **Sự khác nhau giữa `FetchType.LAZY` và `FetchType.EAGER`?**
    * *Gợi ý:* `EAGER` load dữ liệu bảng liên kết ngay lập tức (JOIN). `LAZY` chỉ load dữ liệu khi thực sự được gọi đến method getter.
50. **Vấn đề N+1 Query trong JPA là gì và cách khắc phục?**
    * *Gợi ý:* Khi query 1 danh sách N phần tử, hệ thống phát sinh thêm N query phụ để lấy dữ liệu quan hệ. Khắc phục: `JOIN FETCH`, `@EntityGraph`, hoặc BatchSize.
51. **Phân biệt `@OneToOne`, `@OneToMany`, `@ManyToOne`, `@ManyToMany`?**
    * *Gợi ý:* Các quan hệ bảng trong CSDL: 1-1, 1-N, N-1, N-N (ManyToMany tạo bảng trung gian join table).
52. **Annotation `@Transactional` hoạt động như thế nào?**
    * *Gợi ý:* Dùng Spring AOP bao bọc method bằng transaction, commit khi thành công, tự động rollback khi gặp RuntimeException / Error.
53. **Các thuộc tính quan trọng của `@Transactional` (propagation, isolation)?**
    * *Gợi ý:* `propagation` (REQUIRED, REQUIRES_NEW, SUPPORTS,...); `isolation` (READ_UNCOMMITTED, READ_COMMITTED, REPEATABLE_READ, SERIALIZABLE); `rollbackFor`.
54. **Tác dụng của `Dirty Checking` trong Hibernate là gì?**
    * *Gợi ý:* Hibernate tự động so sánh trạng thái object khi kết thúc transaction và tự sinh câu lệnh `UPDATE` mà không cần gọi `repository.save()`.
55. **Phân biệt `save()` và `saveAndFlush()` trong Spring Data JPA?**
    * *Gợi ý:* `save()` lưu vào persistence context (chờ flush cuối transaction). `saveAndFlush()` đồng bộ ngay lập tức các thay đổi xuống database.
56. **Paging and Sorting: Cách phân trang trong Spring Data JPA?**
    * *Gợi ý:* Truyền tham số `Pageable pageable = PageRequest.of(page, size, Sort.by("name"))` vào method Repository, kết quả trả về đối tượng `Page<T>`.
57. **HikariCP là gì? Tại sao Spring Boot chọn làm Connection Pool mặc định?**
    * *Gợi ý:* Thư viện quản lý kết nối CSDL cực nhanh, gọn nhẹ, tối ưu bytecode và hiệu năng cao nhất hiện nay.
58. **Database Migration: Flyway và Liquibase dùng để làm gì?**
    * *Gợi ý:* Quản lý lịch sử và phiên bản schema của CSDL theo mã nguồn, đảm bảo schema đồng nhất giữa các môi trường dev, test, production.

---

## 📌 PHẦN 6: SPRING SECURITY, PERFORMANCE & MICROSERVICES (Câu 86 - 100)

59. **Spring Security hoạt động dựa trên cơ chế nào?**
    * *Gợi ý:* Chuỗi các bộ lọc Servlet: **Security Filter Chain**.
60. **Phân biệt Authentication và Authorization?**
    * *Gợi ý:* Authentication (Xác thực: Bạn là ai? - Username/Password/OTP). Authorization (Phân quyền: Bạn được phép làm gì? - Role/Permission).
61. **Cơ chế xác thực qua JWT (JSON Web Token) trong Spring Boot hoạt động như thế nào?**
    * *Gợi ý:* Client login -> Server sinh token (Header.Payload.Signature) -> Client lưu token và gửi kèm trong header `Authorization: Bearer <token>` ở các request sau -> Filter phía server giải mã token để xác thực không cần lưu session (Stateless).
62. **CSRF (Cross-Site Request Forgery) là gì? Khi nào nên disable CSRF trong Spring Boot?**
    * *Gợi ý:* Tấn công mạo danh người dùng gửi request từ trang khác. Nên disable khi xây dựng REST API thuần sử dụng JWT/Stateless vì không dùng cookie-based session.
63. **Caching trong Spring Boot: `@EnableCaching`, `@Cacheable`, `@CacheEvict`?**
    * *Gợi ý:* Lưu dữ liệu vào RAM/Redis. `@Cacheable` lưu cache nếu chưa có, `@CacheEvict` xóa dữ liệu khỏi cache khi data bị sửa/xóa.
64. **Unit Test trong Spring Boot: Phân biệt `@SpringBootTest` và `@WebMvcTest`?**
    * *Gợi ý:* `@SpringBootTest` khởi động toàn bộ ApplicationContext (Integration Test). `@WebMvcTest` chỉ nạp tầng Controller (nhanh, nhẹ, dùng `@MockBean` cho tầng Service).
65. **Thư viện Mockito dùng để làm gì trong Unit Testing?**
    * *Gợi ý:* Giả lập (Mock) hành vi của các class phụ thuộc (`when(...).thenReturn(...)`, `verify(...)`) để cô lập class đang cần test.
66. **Microservices Architecture: Spring Cloud cung cấp những thành phần chính nào?**
    * *Gợi ý:* Eureka/Consul (Service Discovery), Spring Cloud Gateway (API Gateway), OpenFeign (Giao tiếp HTTP giữa các service), Config Server (Quản lý config tập trung), Resilience4j (Circuit Breaker).
67. **Circuit Breaker pattern là gì?**
    * *Gợi ý:* Ngắt kết nối khi một microservice đích bị sập liên tục để tránh lỗi dây chuyền làm sập toàn bộ hệ thống (Fall-back mechanism).
68. **Dockerize ứng dụng Spring Boot: Viết Dockerfile cơ bản như thế nào?**
    * *Gợi ý:* Multi-stage build: Stage 1 dùng OpenJDK/Gradle build ra file JAR; Stage 2 dùng JRE base image copy file JAR và chạy lệnh `ENTRYPOINT ["java", "-jar", "app.jar"]`.

---

## 💡 Mẹo Trả Lời Khi Phỏng Vấn
* Tránh học vẹt định nghĩa: Hãy liên hệ với **dự án thực tế bạn đã làm** (ví dụ: đã dùng JPA thế nào, đã gặp lỗi N+1 ra sao và sửa thế nào).
* Nắm vững các từ khóa cốt lõi: **IoC/DI**, **Bean Lifecycle**, **HTTP Methods & Status**, **Index & JPA Performance**, **JWT Flow**.
