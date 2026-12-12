# 🗺️ Lộ Trình Học Java Spring Boot Chi Tiết (Từ Số 0 Đến Đi Làm)

Tài liệu tổng hợp **khái niệm cốt lõi**, **lý do tồn tại**, **ví dụ thực tế** và **code minh họa** cho từng phần theo đúng thứ tự học chuẩn của bản đồ **Spring Boot Roadmap** (`roadmap.sh`).

---

## 📑 Mục lục
- [Giai đoạn 1: Java Core & Java 8+ (Nền móng)](#-giai-đoạn-1-java-core--java-8-nền-móng)
- [Giai đoạn 2: Spring Core (IoC, DI, Bean, Scope, AOP)](#-giai-đoạn-2-spring-core-trái-tim-của-spring)
- [Giai đoạn 3: Spring Boot Essentials](#-giai-đoạn-3-spring-boot-essentials)
- [Giai đoạn 4: Spring MVC & RESTful API](#-giai-đoạn-4-spring-mvc--restful-api)
- [Giai đoạn 5: Spring Data, Hibernate & Database](#-giai-đoạn-5-spring-data-hibernate--database)
- [Giai đoạn 6: Spring Security, JWT & OAuth2](#-giai-đoạn-6-spring-security-jwt--oauth2)
- [Giai đoạn 7: Testing](#-giai-đoạn-7-testing)
- [Giai đoạn 8: Microservices, Spring Cloud & Hạ tầng](#-giai-đoạn-8-microservices-spring-cloud--hạ-tầng)
- [Cấu trúc thư mục & Tác dụng từng file trong Project](#-cấu-trúc-thư-mục--tác-dụng-từng-file-trong-project)
- [Code mẫu thực tế: Xây dựng API List Product từ A → Z](#-code-mẫu-thực-tế-xây-dựng-api-list-product-từ-a--z)
- [PostgreSQL: Cách kết nối, Ưu điểm & Các câu Query SQL thực chiến](#-postgresql-cách-kết-nối-ưu-điểm--các-câu-query-sql-thực-chiến)
- [Câu hỏi kỹ thuật nâng cao & Cách tối ưu hiệu năng](#-câu-hỏi-kỹ-thuật-nâng-cao--cách-tối-ưu-hiệu-năng)

---

## 📌 GIAI ĐOẠN 1: Java Core & Java 8+ (Nền móng)
> **Mục tiêu:** Hiểu ngôn ngữ Java để đọc và viết được code Spring Boot mà không bị vướng cú pháp.

### 1.1. OOP (Lập trình hướng đối tượng) & Interface
* **Khái niệm:**
  * **Class & Object:** Class là *bản thiết kế* (ví dụ: bản vẽ chiếc xe), Object là *vật thể thật* tạo từ bản thiết kế đó (`new Car()`).
  * **4 tính chất OOP:**
    1. **Đóng gói (Encapsulation):** Giấu dữ liệu bên trong (`private`), chỉ cho đọc/sửa qua hàm kiểm soát (`getter`/`setter`).
    2. **Kế thừa (Inheritance):** Class con thừa hưởng thuộc tính/hàm từ class cha (`extends`).
    3. **Đa hình (Polymorphism):** Cùng một hành động nhưng mỗi đối tượng làm theo cách khác nhau (`implements` / `@Override`).
    4. **Trừu tượng (Abstraction):** Chỉ định nghĩa "làm cái gì" mà chưa viết chi tiết "làm như thế nào" (`interface` / `abstract class`).
* **Tại sao quan trọng trong Spring?** Spring Boot dựa 100% vào `interface` và đa hình để tách biệt phần khai báo (`ProductService`) và phần xử lý (`ProductServiceImpl`).
* **Code mẫu:**
```java
// Interface: Bản hợp đồng chỉ quy định "phải có hàm pay()"
public interface Payment {
    void pay(double amount);
}

// Triển khai cụ thể bằng MoMo
public class MomoPayment implements Payment {
    @Override
    public void pay(double amount) {
        System.out.println("Thanh toán MoMo: " + amount);
    }
}
```

### 1.2. Collections (`List`, `Set`, `Map` — và chi tiết `LinkedHashMap`)
* **Khái niệm:** Các cấu trúc dữ liệu có sẵn trong `java.util` để chứa nhiều phần tử thay cho mảng cố định.
  * **`List` (`ArrayList`, `LinkedList`):** Danh sách có thứ tự theo vị trí index (`0, 1, 2...`), **cho phép trùng lặp**.
    * `ArrayList`: Truy xuất theo index nhanh $O(1)$ (dùng mặc định 90% trường hợp).
    * `LinkedList`: Danh sách liên kết đôi, thêm/xóa đầu cuối nhanh $O(1)$, truy xuất theo index chậm $O(n)$.
  * **`Set` (`HashSet`, `LinkedHashSet`, `TreeSet`):** Tập hợp **không cho phép phần tử trùng lặp**.
  * **`Map` (`HashMap`, `LinkedHashMap`, `TreeMap`, `ConcurrentHashMap`):** Lưu dữ liệu dạng cặp **Key → Value** (Key không được trùng).

#### 🔹 `LinkedHashMap` là gì & Các dạng `Map` trong Java
* **`LinkedHashMap` = `HashMap` + Danh sách liên kết đôi:** Vừa tra cứu theo Key siêu nhanh $O(1)$, vừa **giữ nguyên 100% thứ tự bạn `put()` vào** (rất hữu ích khi trả JSON muốn giữ đúng thứ tự dòng).

| Loại `Map` | Thứ tự phần tử | An toàn đa luồng? | Khi nào nên dùng? |
|---|---|---|---|
| **`HashMap`** | Lộn xộn (không đảm bảo thứ tự) | ❌ Không | Tra cứu nhanh theo Key, không quan tâm thứ tự |
| **`LinkedHashMap`** | **Giữ đúng thứ tự `put()`** | ❌ Không | Trả JSON cần đúng thứ tự hiển thị, hoặc làm LRU Cache |
| **`TreeMap`** | **Tự sắp xếp theo Key** (A→Z, 1→10) | ❌ Không | Cần dữ liệu tự động sắp xếp tăng dần theo Key |
| **`ConcurrentHashMap`** | Lộn xộn | ✅ **Có (Thread-Safe)** | Nhiều HTTP request cùng lúc vừa đọc vừa ghi vào chung 1 Map |

* **Code mẫu:**
```java
List<String> names = new ArrayList<>();
names.add("iPhone 16");

// LinkedHashMap giữ đúng thứ tự thêm vào: "C" -> "A" -> "B"
Map<String, Double> linkedMap = new LinkedHashMap<>();
linkedMap.put("C", 300.0);
linkedMap.put("A", 100.0);
linkedMap.put("B", 200.0);

// TreeMap tự động sắp xếp theo Key: "A" -> "B" -> "C"
Map<String, Double> treeMap = new TreeMap<>(linkedMap);
```

### 1.3. Exception Handling (Xử lý ngoại lệ)
* **Khái niệm:** Cơ chế xử lý khi chương trình gặp sự cố (chia cho 0, mất kết nối DB, không tìm thấy ID) để app không bị sập đột ngột.
  * **Checked Exception:** Lỗi bắt buộc phải `try-catch` hoặc `throws` lúc biên dịch (ví dụ: `IOException`).
  * **Unchecked Exception (RuntimeException):** Lỗi xảy ra khi đang chạy (ví dụ: `NullPointerException`, `IllegalArgumentException`). Spring `@Transactional` mặc định chỉ rollback khi gặp `RuntimeException`.

### 1.4. Java 8+: Lambda Syntax, Functional Interface, Stream API & `Optional`

#### 🔹 Lambda học từ đâu? Thuộc công nghệ nào?
* **Nguồn gốc:** Lambda **không phải** cú pháp của Spring Boot, mà là tính năng cốt lõi của **ngôn ngữ Java thuần (Java Core từ phiên bản Java 8 trở lên)**.
* **Tài liệu chính thức để học:**
  * [Oracle Java Tutorials — Lambda Expressions](https://docs.oracle.com/javase/tutorial/java/javaOO/lambdaexpressions.html)
  * [Oracle Java 21 Docs — Package `java.util.function`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/function/package-summary.html)
  * [Baeldung — Lambda Expressions and Functional Interfaces](https://www.baeldung.com/java-8-lambda-expressions-tips)

#### 🔹 Bản chất Lambda là gì?
* Trước Java 8, muốn truyền 1 đoạn hành vi (hàm) vào một hàm khác, bạn phải tạo cả 1 Anonymous Class cồng kềnh. **Lambda Expression (`->`)** là cách viết rút gọn chỉ giữ lại `(tham số) -> { thân hàm }`.
* **Điều kiện dùng Lambda:** Chỉ dùng được cho **Functional Interface** — tức là `interface` chỉ có **DUY NHẤT 1 hàm trừu tượng** (thường đánh dấu `@FunctionalInterface`).

#### 🔹 Có bao nhiêu dạng cú pháp Lambda?
Có **4 dạng cú pháp viết `->`** (tùy vào số lượng tham số và số dòng code):

| Dạng | Cú pháp | Ví dụ thực tế |
|---|---|---|
| **1. Không có tham số** | `() -> biểu_thức` | `() -> new RuntimeException("Not found")` (trong `.orElseThrow()`) |
| **2. Có 1 tham số** | `x -> biểu_thức` *(bỏ được ngoặc `()`)* | `p -> p.getPrice() > 500` (trong `.filter()`) |
| **3. Có nhiều tham số** | `(a, b) -> biểu_thức` *(bắt buộc có `()`)* | `(p1, p2) -> p1.getPrice().compareTo(p2.getPrice())` |
| **4. Thân hàm có nhiều dòng** | `(tham_số) -> { nhiều lệnh; return kq; }` | `p -> { double vat = p.getPrice() * 0.1; return p.getPrice() + vat; }` |

#### 🔹 4 dạng rút gọn hơn nữa: Method Reference (`::`)
Khi thân hàm Lambda chỉ làm đúng 1 việc là gọi lại 1 hàm có sẵn, bạn có thể thay `->` bằng dấu `::`:

| Dạng | Cú pháp `::` | Tương đương Lambda |
|---|---|---|
| **1. Gọi hàm `static`** | `Integer::parseInt` | `s -> Integer.parseInt(s)` |
| **2. Gọi hàm của object cụ thể** | `this::toResponse` | `product -> this.toResponse(product)` |
| **3. Gọi hàm của class bất kỳ** | `Product::getName` | `product -> product.getName()` |
| **4. Gọi Constructor (`new`)** | `ProductResponse::new` | `() -> new ProductResponse()` |

#### 🔹 4 nhóm Functional Interface dựng sẵn hay gặp nhất (trong `java.util.function`)
Đây là lý do bạn thấy `Stream API` và `Optional` nhận được Lambda:

| Interface | Input → Output | Hàm bên trong | Dùng ở đâu trong Spring / Java? |
|---|---|---|---|
| **`Predicate<T>`** | `T` → `boolean` (Đúng/Sai) | `test(T t)` | `.filter(p -> p.getPrice() > 500)` |
| **`Function<T, R>`** | `T` → `R` (Biến đổi kiểu) | `apply(T t)` | `.map(this::toResponse)` |
| **`Consumer<T>`** | `T` → `void` (Không trả về) | `accept(T t)` | `.forEach(p -> System.out.println(p))` |
| **`Supplier<T>`** | `()` → `T` (Tự sinh giá trị) | `get()` | `.orElseThrow(() -> new RuntimeException("Lỗi"))` |

#### 🔹 Stream API & `Optional` kết hợp cùng Lambda:
* **Stream API (`.stream()`, `.filter()`, `.map()`, `.toList()`):** Biến danh sách thành "dòng chảy dữ liệu" để lọc, biến đổi mà không cần viết vòng lặp `for`.
* **`Optional<T>`:** "Chiếc hộp" có thể chứa giá trị hoặc rỗng, ép lập trình viên xử lý trường hợp không có dữ liệu để tránh `NullPointerException`.

```java
// Stream API + Lambda + Method Reference
List<String> expensiveNames = products.stream()
        .filter(p -> p.getPrice() > 500)   // Predicate<Product>
        .map(Product::getName)             // Function<Product, String> (Method Reference)
        .toList();

// Optional + Supplier Lambda
Product product = productRepository.findById(1L)
        .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm!"));
```

> **Khi nào dùng `stream()` vs `for` truyền thống?**
> * Dùng **`stream()`** khi muốn lọc (`.filter`), sắp xếp (`.sorted`), biến đổi từ List này → List mới (`.map(...).toList()`).
> * Dùng **`for`** khi cần dùng chỉ số `index`, cần `break`/`return` sớm, có `try-catch` Checked Exception bên trong, hoặc đang thao tác cộng dồn/ghi vào biến ngoài (như `result.put(...)` vào một `Map`).

### 1.5. Annotation (`@`)
* **Khái niệm:** Là "nhãn dán" (metadata) gắn lên class, method hoặc biến (bắt đầu bằng dấu `@`). Bản thân annotation không tự chạy code, mà đóng vai trò **đánh dấu** để Spring đọc được và tự thực hiện phép thuật đằng sau (như `@Service`, `@Entity`, `@RestController`).

---

## 📌 GIAI ĐOẠN 2: Spring Core (Trái tim của Spring)
> Tương ứng nhánh **Introduction** trong roadmap. Đây là phần quan trọng nhất để hiểu bản chất Spring.

### 2.1. Tại sao dùng Spring? & Kiến trúc phân tầng (Layered Architecture)
* **Khái niệm:** Trước đây viết Java Web thuần, lập trình viên phải tự quản lý kết nối DB, tự `new` hàng trăm object, tự xử lý HTTP rất thủ công và code dính chặt vào nhau (**Tight Coupling**).
* **Spring Framework** sinh ra để giải quyết vấn đề đó: quản lý vòng đời object hộ bạn, tách code thành các tầng rõ ràng (**Loose Coupling**) và tích hợp sẵn mọi công cụ (Web, DB, Security).
* **Kiến trúc chuẩn trong dự án thực tế:**
  ```text
  Client (Browser/App)
     ↓ HTTP Request (JSON)
  Controller (@RestController)  ← Tiếp nhận request, kiểm tra dữ liệu đầu vào (DTO)
     ↓
  Service (@Service)            ← Xử lý logic nghiệp vụ (tính giá, kiểm tra tồn kho...)
     ↓
  Repository (@Repository)      ← Giao tiếp với Database (SQL/JPA)
     ↓
  Entity (@Entity) ↔ Database   ← Ánh xạ bảng dữ liệu trong PostgreSQL/MySQL
  ```

### 2.2. Spring IoC (Inversion of Control) & Spring Bean
* **Khái niệm Spring Bean:** Là một **Object Java bình thường**, nhưng thay vì bạn tự gõ `new ProductService()`, đối tượng đó được **Spring tự khởi tạo, lưu trữ và quản lý** trong bộ nhớ.
* **Khái niệm IoC (Đảo ngược quyền điều khiển):**
  * **Bình thường (Không IoC):** Code của bạn nắm quyền chủ động -> tự `new` các class phụ thuộc.
  * **Có IoC:** Bạn nhường quyền tạo và quản lý object cho một "kho chứa" của Spring gọi là **IoC Container** (`ApplicationContext`). Khi app khởi động, Spring quét toàn bộ dự án, tạo sẵn các Bean bỏ vào kho; khi nào bạn cần, Spring tự đưa cho bạn dùng.

### 2.3. Dependency Injection (DI — Tiêm phụ thuộc)
* **Khái niệm:** Là cách thức cụ thể để Spring **đưa một Bean này vào bên trong một Bean khác** mà không cần từ khóa `new`.
* **3 cách DI trong Spring:**
  1. **Constructor Injection (Khuyên dùng 100%):** Truyền qua hàm khởi tạo. Giúp biến có thể đặt `final` (bất biến), bắt buộc phải có đủ phụ thuộc khi tạo object và cực kỳ dễ viết Unit Test.
  2. **Setter Injection:** Gắn `@Autowired` trên hàm `set...()`.
  3. **Field Injection:** Gắn `@Autowired` trực tiếp lên biến `private`. Dễ gây lỗi khi test và che giấu phụ thuộc (không khuyến khích).
* **Code mẫu:**
```java
@Service
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;

    // Constructor Injection: Spring tự tìm Bean ProductRepository trong kho và truyền vào đây
    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
}
```

### 2.4. Annotations tạo Bean & Configuration (`@Component`, `@Service`, `@Repository`, `@Configuration`, `@Bean`)
* **Nhóm Stereotype Annotations** (đặt lên class **do bạn tự viết** để Spring tự quét thành Bean):
  * `@Component`: Nhãn chung cho các class tiện ích bất kỳ (ví dụ: `EmailHelper`).
  * `@Service`: Đánh dấu tầng xử lý logic nghiệp vụ.
  * `@Repository`: Đánh dấu tầng truy xuất DB (có thêm tính năng tự dịch lỗi SQL khó hiểu thành `DataAccessException` của Spring).
  * `@Controller` / `@RestController`: Đánh dấu tầng nhận HTTP request.
* **`@Configuration` + `@Bean`** (dùng cho class từ **thư viện bên ngoài** hoặc cần khởi tạo phức tạp):
  * Bạn không thể mở file `.jar` của thư viện ngoài để gắn chữ `@Component` lên class của họ. Lúc đó bạn tạo 1 class cấu hình gắn `@Configuration`, bên trong viết hàm trả về object đó và gắn `@Bean`.
* **Code mẫu:**
```java
@Configuration
public class AppConfig {
    @Bean // Đưa RestTemplate (class có sẵn của Spring) vào IoC Container
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
```

### 2.5. Spring Bean Scope (Phạm vi tồn tại của Bean)
* **Khái niệm:** Quy định IoC Container sẽ tạo **bao nhiêu instance** cho một Bean và nó sống trong bao lâu:
  * **`singleton` (Mặc định):** Toàn bộ ứng dụng chỉ có **1 instance duy nhất** (tiết kiệm RAM; lưu ý không được lưu dữ liệu riêng của từng user vào biến toàn cục của Bean singleton).
  * **`prototype`:** Mỗi lần gọi/inject sẽ tạo ra **1 instance hoàn toàn mới**.
  * **`request`:** Tạo mới cho mỗi HTTP request, hết request thì hủy.
  * **`session`:** Tồn tại xuyên suốt phiên làm việc (HTTP Session) của một user.
* **Code mẫu:**
```java
@Component
@Scope("prototype")
public class ReportGenerator { ... }
```

### 2.6. Spring AOP (Aspect-Oriented Programming — Lập trình hướng khía cạnh)
* **Khái niệm:** Trong ứng dụng có những việc xuất hiện lặp đi lặp lại ở hàng chục class như: **ghi log, kiểm tra bảo mật, đo thời gian chạy hàm, quản lý transaction**. Những việc đó gọi là *Cross-cutting concerns* (mối quan tâm cắt ngang).
* **Tại sao cần AOP?** Thay vì chép code ghi log vào 100 hàm Service, AOP cho phép bạn viết code ghi log ở **1 nơi duy nhất (Aspect)**, rồi cấu hình để Spring tự động "bọc" vào trước/sau các hàm mục tiêu lúc chạy.
* **Thuật ngữ:**
  * **Aspect:** Class chứa logic dùng chung (`@Aspect`).
  * **Pointcut:** Biểu thức chỉ định *nơi nào* sẽ bị áp dụng (ví dụ: tất cả hàm trong package `service`).
  * **Advice:** Hành động chạy khi nào (`@Before`, `@After`, `@Around`).
* **Code mẫu:**
```java
@Aspect
@Component
public class ExecutionTimeAspect {
    @Around("execution(* com.example.demo.service.*.*(..))")
    public Object measureTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed(); // Cho phép hàm gốc chạy
        System.out.println(joinPoint.getSignature().getName() + " chạy mất: " + (System.currentTimeMillis() - start) + "ms");
        return result;
    }
}
```

---

## 📌 GIAI ĐOẠN 3: Spring Boot Essentials
> Tương ứng cột **Spring Boot** trong roadmap.

### 3.1. Spring Framework vs Spring Boot
* **Khái niệm:** Spring Framework rất mạnh nhưng cấu hình cực kỳ phức tạp (file XML dài hàng trăm dòng, tự tìm thư viện ghép sao cho không xung đột phiên bản, tự cài server Tomcat bên ngoài).
* **Spring Boot** = Spring Framework + **Cấu hình tự động** + **Server nhúng sẵn**, giúp bạn tạo dự án và chạy được ngay trong vài giây (*Convention over Configuration*).

### 3.2. Spring Boot Starters
* **Khái niệm:** Là các "gói combo thư viện" đã được Spring kiểm thử sẵn để các phiên bản khớp với nhau 100%.
* **Ví dụ:** Thay vì tự tìm và khai báo lẻ tẻ `spring-webmvc`, `jackson-databind`, `tomcat-embed-core`, `validation`, bạn chỉ cần khai báo đúng 1 dòng starter:
```groovy
implementation 'org.springframework.boot:spring-boot-starter-webmvc'
implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
```

### 3.3. Auto-Configuration (Tự động cấu hình)
* **Khái niệm:** Khi app khởi động từ `@SpringBootApplication`, Spring Boot sẽ nhìn vào **danh sách thư viện bạn đã cài** và file `application.properties` để tự đoán và tạo sẵn các Bean hạ tầng cho bạn.
* **Ví dụ:** Thấy có `postgresql` driver + `spring.datasource.url` → Spring Boot tự tạo `DataSource` + `HikariCP` connection pool + `EntityManagerFactory` mà bạn không cần viết dòng config DB nào.
* **`@SpringBootApplication`** thực chất là gộp của 3 annotation:
  1. `@SpringBootConfiguration`: Đánh dấu là class cấu hình gốc.
  2. `@EnableAutoConfiguration`: Bật cơ chế tự động cấu hình.
  3. `@ComponentScan`: Tự động quét tìm `@Component`, `@Service`, `@Repository`, `@RestController` trong package hiện tại và các package con.

### 3.4. Embedded Server (Máy chủ nhúng sẵn)
* **Khái niệm:** Bình thường làm web Java phải đóng gói thành file `.war` rồi cài riêng phần mềm Apache Tomcat lên máy mới chạy được. Spring Boot nhúng sẵn **Tomcat** (hoặc Jetty/Undertow) vào thẳng bên trong ứng dụng, nên chỉ cần đóng gói thành file `.jar` và chạy `java -jar app.jar` là server tự bật.

### 3.5. Profiles & Configuration (`application.properties` / `.yml`)
* **Khái niệm:** Một app chạy ở máy cá nhân (`dev`) dùng DB local, chạy ở server kiểm thử (`staging`) dùng DB test, chạy thật (`prod`) dùng DB thật. **Spring Profile** giúp tách các file cấu hình riêng cho từng môi trường: `application-dev.properties`, `application-prod.properties`.
* **Code mẫu:**
```properties
# application.properties
spring.profiles.active=dev
server.port=8080
```

### 3.6. Spring Boot Actuators
* **Khái niệm:** Bộ công cụ tích hợp sẵn các API giúp giám sát "sức khỏe" ứng dụng khi chạy thực tế (app đang sống hay chết, tốn bao nhiêu RAM, kết nối DB ổn không, có những Bean nào đang chạy).
* **Cách dùng:** Thêm `spring-boot-starter-actuator`, sau đó gọi `GET http://localhost:8080/actuator/health` → trả về `{"status": "UP"}`.

---

## 📌 GIAI ĐOẠN 4: Spring MVC & RESTful API
> Tương ứng nhánh **Spring MVC** trong roadmap.

### 4.1. Servlet & JSP (Nền tảng lịch sử)
* **Servlet là gì?** Là thành phần cốt lõi cấp thấp của Java Web dùng để nhận HTTP Request thô và ghi HTTP Response trả về. Mọi framework web Java (kể cả Spring MVC) bên dưới đều chạy trên Servlet API.
* **JSP (JavaServer Pages) là gì?** Công nghệ cũ cho phép viết code Java lồng thẳng vào thẻ HTML để render giao diện ở phía server. Ngày nay khi tách Backend/Frontend (React, Vue, Mobile App), người ta không dùng JSP nữa mà dùng **REST API trả về JSON**.

### 4.2. Spring MVC & `DispatcherServlet`
* **Khái niệm:** **MVC (Model - View - Controller)** là mô hình tách biệt Dữ liệu (Model), Giao diện/JSON (View) và Điều hướng (Controller).
* **`DispatcherServlet` (Front Controller):** Là "cổng tiếp tân duy nhất" nhận **tất cả** request đi vào ứng dụng Spring, sau đó tra xem URL đó thuộc về `@RestController` nào rồi điều phối đến đúng hàm xử lý.

### 4.3. RESTful API & HTTP
* **Khái niệm REST:** Quy ước thiết kế API chuẩn dựa trên HTTP:
  * **Stateless (Phi trạng thái):** Server không nhớ trạng thái các request trước của client; mỗi request phải mang đủ thông tin (ví dụ Token) để server tự xử lý.
  * **HTTP Methods:** `GET` (Đọc), `POST` (Tạo mới), `PUT` (Cập nhật toàn bộ), `PATCH` (Cập nhật 1 phần), `DELETE` (Xóa).
  * **HTTP Status Codes:** `200 OK`, `201 Created`, `204 No Content`, `400 Bad Request` (dữ liệu sai), `401 Unauthorized` (chưa đăng nhập), `403 Forbidden` (không đủ quyền), `404 Not Found`, `500 Internal Server Error`.

### 4.4. Annotations Web & DTO (Data Transfer Object)
* **Các annotation hay dùng:**
  * `@RestController` = `@Controller` + `@ResponseBody` (tự động chuyển Object Java trả về thành **JSON**).
  * `@RequestMapping("/api/products")`: Gắn tiền tố URL chung cho cả class.
  * `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`: Gắn từng HTTP method vào hàm.
  * `@PathVariable`: Lấy giá trị ngay trên đường dẫn (`/api/products/5` → `id = 5`).
  * `@RequestParam`: Lấy giá trị sau dấu `?` (`/api/products?name=iphone` → `name = "iphone"`).
  * `@RequestBody`: Đọc chuỗi JSON từ body request chuyển thành Java Object.
* **Khái niệm DTO:** Class đại diện cho dữ liệu đi vào (`ProductRequest`) và đi ra (`ProductResponse`). **Tuyệt đối không dùng thẳng `@Entity` làm đầu vào/ra API** vì dễ làm lộ dữ liệu nhạy cảm (như password) hoặc cho phép client tự chèn trường `id`, `role`.

### 4.5. Validation (`@Valid`) & Global Exception Handling (`@RestControllerAdvice`)
* **Khái niệm Validation:** Tự động kiểm tra tính hợp lệ của dữ liệu client gửi lên trước khi vào tới Service (tên không rỗng, giá > 0).
* **Khái niệm `@RestControllerAdvice`:** Bộ hứng lỗi toàn cục. Thay vì viết `try-catch` ở mọi Controller, bạn tập trung xử lý lỗi ở 1 class duy nhất để trả về JSON lỗi thống nhất.
* **Code mẫu:**
```java
// 1. DTO có luật kiểm tra
public class ProductRequest {
    @NotBlank(message = "Tên sản phẩm không được để trống")
    private String name;

    @Positive(message = "Giá phải lớn hơn 0")
    private Double price;
}

// 2. Controller bật @Valid
@PostMapping
public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(request));
}

// 3. Bắt lỗi tập trung
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }
}
```

---

## 📌 GIAI ĐOẠN 5: Spring Data, Hibernate & Database
> Tương ứng nhánh **Spring Data** và **Hibernate** trong roadmap.

### 5.1. Phân biệt: JDBC vs ORM/Hibernate vs JPA vs Spring Data JPA
Đây là 4 khái niệm người mới hay nhầm lẫn nhất:
1. **JDBC:** API gốc của Java để nối DB. Phải tự viết chuỗi SQL, tự mở/đóng `Connection`, tự lấy từng cột `rs.getString("name")` → rất dài và dễ lỗi.
2. **JPA (Jakarta Persistence):** Là một **bộ quy chuẩn/đặc tả** (chỉ là tập hợp các interface và annotation như `@Entity`, `@Table`, chưa có code thực thi).
3. **Hibernate (ORM — Object-Relational Mapping):** Là **thư viện thực thi cụ thể** cho chuẩn JPA. Nó tự động biến Object Java thành dòng dữ liệu trong bảng SQL và ngược lại.
4. **Spring Data JPA:** Là tầng bọc bên trên Hibernate do Spring làm ra. Bạn chỉ cần viết `interface ProductRepository extends JpaRepository<Product, Long>`, Spring tự sinh sẵn hết code `save()`, `findAll()`, `findById()`, `deleteById()`.

*Mở rộng trong hệ sinh thái Spring Data:*
* **Spring Data JDBC:** Nhẹ hơn JPA, không có cache phức tạp hay lazy loading, ánh xạ đơn giản trực tiếp sang SQL.
* **Spring Data MongoDB:** Dùng tương tự `JpaRepository` (`MongoRepository`), nhưng kết nối tới cơ sở dữ liệu NoSQL (MongoDB lưu dạng Document JSON).

### 5.2. Entity Lifecycle (Vòng đời của Entity trong Hibernate)
Một đối tượng `@Entity` luôn nằm ở 1 trong 4 trạng thái:
1. **Transient (Mới tạo):** Vừa tạo bằng `new Product(...)`. Hibernate và DB chưa biết sự tồn tại của nó.
2. **Managed / Persistent (Đang quản lý):** Đã gọi `save()` hoặc mới lấy lên từ `findById()` bên trong một `@Transactional`. Lúc này Hibernate theo dõi mọi thay đổi của object (**Dirty Checking**): nếu bạn gọi `product.setPrice(500.0)`, cuối transaction Hibernate tự sinh câu `UPDATE` mà không cần gọi lại `save()`.
3. **Detached (Tách rời):** Khi transaction/session kết thúc, object vẫn còn trong RAM Java nhưng Hibernate ngừng theo dõi thay đổi của nó.
4. **Removed (Đã xóa):** Đã gọi `delete()`, chuẩn bị xóa khỏi DB khi commit.

### 5.3. Relationships (Quan hệ giữa các bảng)
* **Khái niệm:** Cách nối các bảng trong cơ sở dữ liệu quan hệ thông qua khóa ngoại (Foreign Key):
  * `@OneToOne`: 1 User ↔ 1 Profile.
  * `@OneToMany` / `@ManyToOne`: 1 Category (Danh mục) ↔ Nhiều Product (Sản phẩm).
  * `@ManyToMany`: Nhiều Student ↔ Nhiều Course (sinh ra bảng trung gian).
* **FetchType (`LAZY` vs `EAGER`):**
  * `EAGER`: Lấy Product là tự động kéo luôn Category lên (dễ gây chậm nếu lồng nhiều bảng).
  * `LAZY` (Khuyên dùng): Chỉ lấy Category khi code thực sự gọi `product.getCategory()`.
* **Lỗi N+1 Query:** Nếu lấy 100 Product (`1` câu query) rồi lặp qua từng cái gọi `.getCategory()`, Hibernate sẽ bắn thêm `100` câu query nữa (`1 + 100 = 101` câu!). Khắc phục bằng `JOIN FETCH` trong câu JPQL hoặc `@EntityGraph`.
* **Code mẫu:**
```java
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

### 5.4. Transactions (`@Transactional`)
* **Khái niệm:** Cơ chế gộp nhiều thao tác DB thành một khối thống nhất theo nguyên tắc **"Hoặc thành công tất cả, hoặc hủy bỏ tất cả" (All or Nothing / ACID)**.
* **Ví dụ:** Đặt hàng gồm 2 bước: (1) Trừ số lượng tồn kho, (2) Lưu đơn hàng. Nếu bước (2) bị lỗi, `@Transactional` tự động **Rollback** khôi phục lại số lượng tồn kho ở bước (1).
* **Code mẫu:**
```java
@Service
public class OrderService {
    @Transactional // Mặc định rollback khi gặp RuntimeException
    public void placeOrder(Long productId, int qty) {
        productRepo.decreaseStock(productId, qty);
        orderRepo.save(new Order(productId, qty));
    }
}
```

---

## 📌 GIAI ĐOẠN 6: Spring Security, JWT & OAuth2
> Tương ứng nhánh **Spring Security** trong roadmap.

### 6.1. Authentication vs Authorization
* **Authentication (Xác thực — "Bạn là ai?"):** Kiểm tra danh tính qua username/password, OTP hoặc Google login. Sai → trả `401 Unauthorized`.
* **Authorization (Phân quyền — "Bạn được làm gì?"):** Kiểm tra vai trò (Role/Permission). Ví dụ user thường gọi API xóa sản phẩm của Admin → trả `403 Forbidden`.

### 6.2. Security Filter Chain
* **Khái niệm:** Trước khi request vào được `DispatcherServlet` và Controller, Spring Security dựng lên một "hàng rào" gồm nhiều bộ lọc nối tiếp nhau (**Filter Chain**). Request phải vượt qua lần lượt các chốt kiểm tra (kiểm tra CORS → kiểm tra Token → kiểm tra quyền) mới được đi tiếp.

### 6.3. JWT Authentication (JSON Web Token)
* **Khái niệm:** Cách xác thực **Stateless** (server không cần lưu session trong RAM) phổ biến nhất cho REST API.
* **Cấu trúc JWT:** Gồm 3 phần cách nhau bởi dấu chấm: `Header.Payload.Signature`.
  * *Payload* chứa thông tin user (`username`, `role`, `thời gian hết hạn`).
  * *Signature* là chữ ký bí mật của server để đảm bảo client không tự sửa được nội dung Payload.
* **Luồng hoạt động:**
  1. Client đăng nhập (`/api/auth/login`) → Server kiểm tra đúng mật khẩu → Ký và trả về chuỗi JWT.
  2. Client lưu JWT, các request sau đính kèm vào Header: `Authorization: Bearer <token>`.
  3. Filter trên server kiểm tra chữ ký JWT hợp lệ → Cho phép đi tiếp vào Controller.
* **Code mẫu cấu hình (`SecurityFilterChain`):**
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable()) // Tắt CSRF khi dùng REST API Stateless + JWT
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()              // Mở công khai cho đăng nhập/đăng ký
                        .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN") // Chỉ ADMIN
                        .anyRequest().authenticated()                             // Còn lại phải đăng nhập
                )
                .build();
    }
}
```

### 6.4. OAuth2
* **Khái niệm:** Giao thức ủy quyền chuẩn cho phép người dùng đăng nhập vào ứng dụng của bạn bằng tài khoản bên thứ 3 (như *"Đăng nhập bằng Google / GitHub / Facebook"*) mà không cần giao mật khẩu Google cho bạn.

---

## 📌 GIAI ĐOẠN 7: Testing
> Tương ứng nhánh **Testing** trong roadmap.

### 7.1. Unit Test vs Integration Test
* **Unit Test:** Kiểm tra **1 hàm/1 class độc lập** (cô lập bằng cách giả lập các dependency xung quanh). Chạy siêu nhanh (vài mili-giây).
* **Integration Test:** Bật toàn bộ hoặc một phần hệ thống lên để kiểm tra xem Controller + Service + Database có phối hợp với nhau đúng không.

### 7.2. JUnit 5 & Mockito (Unit Test cho Service)
* **JUnit 5:** Framework chạy test chuẩn của Java (`@Test`, `assertEquals`).
* **Mockito (`@Mock`, `@InjectMocks`):** Tạo ra "diễn viên đóng thế" giả lập `ProductRepository` để test `ProductService` mà **không cần bật PostgreSQL**.
* **Code mẫu:**
```java
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    private ProductRepository productRepository; // Giả lập Repository

    @InjectMocks
    private ProductServiceImpl productService;   // Tiêm bản giả vào Service thật

    @Test
    void getProductById_ShouldReturnProduct() {
        // Giả định khi gọi findById(1L) thì trả về iPhone
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(new Product("iPhone", 999.0)));

        ProductResponse response = productService.getProductById(1L);
        assertEquals("iPhone", response.getName());
    }
}
```

### 7.3. `@WebMvcTest` (`MockMvc`), `@DataJpaTest` & `@SpringBootTest`
* **`@WebMvcTest` + `MockMvc`:** Chỉ khởi động tầng Web/Controller, giả lập gửi HTTP `GET/POST` để kiểm tra URL, status code `200/400/404` và JSON trả về.
* **`@DataJpaTest` (JPA Test):** Chỉ khởi động tầng JPA/Repository để test các câu truy vấn DB (thường dùng DB nhẹ chạy trên RAM như H2 hoặc Testcontainers).
* **`@SpringBootTest`:** Khởi động **toàn bộ** `ApplicationContext` như chạy app thật để thực hiện Integration Test từ đầu tới cuối.

---

## 📌 GIAI ĐOẠN 8: Microservices, Spring Cloud & Hạ tầng
> Tương ứng nhánh **Microservices / Spring Cloud** và phần hạ tầng (Docker, Kubernetes, Redis). **Chỉ nên học khi đã làm vững Giai đoạn 1 → 7.**

### 8.1. Monolith vs Microservices
* **Monolith (Nguyên khối):** Toàn bộ tính năng (User, Product, Order, Payment) nằm chung trong 1 dự án Spring Boot và 1 database. Dễ làm, dễ debug, phù hợp 80% dự án vừa và nhỏ.
* **Microservices:** Tách hệ thống lớn thành nhiều ứng dụng Spring Boot độc lập (`User-Service`, `Product-Service`, `Order-Service`), mỗi service có database riêng. Giúp scale độc lập và chịu lỗi tốt, nhưng vận hành phức tạp hơn nhiều.

### 8.2. Hệ sinh thái Spring Cloud
Khi tách thành nhiều service nhỏ, **Spring Cloud** giải quyết các bài toán kết nối giữa chúng:
* **Spring Cloud Gateway (API Gateway):** Cổng vào duy nhất cho mọi request từ Frontend, chịu trách nhiệm điều hướng (`/api/products/**` → đưa tới `Product-Service`), kiểm tra xác thực và giới hạn lượt gọi (Rate Limiting).
* **Eureka (Service Discovery):** Đóng vai trò như "danh bạ điện thoại". Các service khi bật lên sẽ tự đăng ký địa chỉ IP/Port vào Eureka để các service khác tìm thấy nhau mà không cần hard-code IP.
* **Spring Cloud OpenFeign:** Giúp một service gọi HTTP API sang service khác dễ như gọi một `interface` Java bình thường (thay cho viết `RestTemplate` dài dòng).
* **Cloud Config:** Gom toàn bộ file cấu hình (`application.properties`) của hàng chục service về một nơi tập trung (ví dụ một Git repo riêng) để dễ quản lý.
* **Circuit Breaker (Resilience4j):** Cơ chế "cầu dao tự ngắt". Nếu `Payment-Service` bị treo, cầu dao tự ngắt và trả về kết quả dự phòng (Fallback) ngay lập tức thay vì bắt người dùng chờ đợi dẫn tới sập dây chuyền toàn hệ thống.
* **Micrometer:** Công cụ thu thập chỉ số (metrics, tracing) chuẩn hóa của Spring để đẩy dữ liệu sang hệ thống theo dõi như Prometheus / Grafana.

### 8.3. Redis, Docker & Kubernetes (Công cụ đi kèm)
* **Redis (Caching):** Lưu tạm dữ liệu hay được truy vấn (ví dụ danh sách sản phẩm hot) trên **RAM** bằng `@Cacheable`, giúp phản hồi nhanh gấp nhiều lần và giảm tải cho PostgreSQL.
* **Docker:** Đóng gói ứng dụng Spring Boot + Java Runtime + PostgreSQL thành các **Container** độc lập, đảm bảo câu nói *"chạy được trên máy tôi thì lên server cũng chạy y hệt"*.
* **Kubernetes (K8s):** Công cụ điều phối hàng chục/hàng trăm Docker container tự động (tự khởi động lại khi container chết, tự nhân bản thêm server khi lượng truy cập tăng đột biến).

---

## 🎯 Lộ trình thực hành gợi ý ngay trên project `demo` hiện tại
1. **Bước 1:** Thêm `@Valid` vào `ProductRequest` và tạo `GlobalExceptionHandler` (`@RestControllerAdvice`) để trả lỗi `400/404` chuẩn JSON.
2. **Bước 2:** Tạo thêm `@Entity Category`, thiết lập quan hệ `@OneToMany` / `@ManyToOne` với `Product`.
3. **Bước 3:** Viết API tìm kiếm & phân trang sản phẩm dùng `Pageable`.
4. **Bước 4:** Tích hợp **Spring Security + JWT**: ai cũng xem được sản phẩm (`GET`), nhưng muốn thêm/sửa/xóa (`POST/PUT/DELETE`) phải đăng nhập bằng token.
5. **Bước 5:** Viết Unit Test cho `ProductServiceImpl` bằng **JUnit 5 + Mockito**.

---

## 📁 Cấu trúc thư mục & Tác dụng từng file trong Project

Một dự án Spring Boot chuẩn (như thư mục `demo` hiện tại của bạn) được tổ chức theo cấu trúc cây dưới đây. Hiểu rõ vị trí từng thư mục sẽ giúp bạn biết **nên viết code mới vào đâu**:

```text
demo/
├── src/
│   ├── main/
│   │   ├── java/com/example/demo/
│   │   │   ├── DemoApplication.java           ← 🚀 Điểm khởi chạy ứng dụng (chứa hàm main)
│   │   │   ├── config/                        ← ⚙️ Cấu hình hệ thống & tự tạo @Bean
│   │   │   │   └── AppConfig.java
│   │   │   ├── controller/                    ← 📡 Tầng API: nhận HTTP Request, trả JSON
│   │   │   │   └── ProductController.java
│   │   │   ├── dto/                           ← 📨 Data Transfer Object: khuôn dữ liệu vào/ra API
│   │   │   │   ├── ProductRequest.java        (Dữ liệu client gửi lên khi tạo/sửa)
│   │   │   │   └── ProductResponse.java       (Dữ liệu server trả về cho client)
│   │   │   ├── entity/                        ← 📋 Thực thể ánh xạ với các bảng trong Database
│   │   │   │   └── Product.java
│   │   │   ├── repository/                    ← 💾 Tầng giao tiếp Database (SQL / JPA)
│   │   │   │   └── ProductRepository.java
│   │   │   ├── service/                       ← 🧠 Tầng xử lý logic nghiệp vụ
│   │   │   │   ├── ProductService.java        (Interface: khai báo có những chức năng gì)
│   │   │   │   └── ProductServiceImpl.java    (Implementation: viết code chi tiết)
│   │   │   └── strategy/                      ← 🧩 Chứa các chiến lược / plugin mở rộng
│   │   │       ├── ProductDiscountStrategy.java
│   │   │       ├── VipDiscountStrategy.java
│   │   │       └── HolidayDiscountStrategy.java
│   │   └── resources/                         ← 🗂️ Tài nguyên & file cấu hình (không phải code Java)
│   │       ├── application.properties         (Cấu hình DB PostgreSQL, port, JPA...)
│   │       ├── static/                        (Chứa file tĩnh: CSS, JS, ảnh nếu làm web)
│   │       └── templates/                     (Chứa giao diện HTML Thymeleaf nếu render server)
│   └── test/
│       └── java/com/example/demo/             ← 🧪 Chứa code Unit Test & Integration Test
│           └── DemoApplicationTests.java
├── gradle/                                    ← 📦 File hệ thống của Gradle Wrapper
├── build.gradle                               ← 📋 File quan trọng nhất: khai báo thư viện & phiên bản Java/Spring
├── settings.gradle                            ← 🏷️ Khai báo tên project (`rootProject.name = 'demo'`)
├── gradlew / gradlew.bat                      ← ▶️ Lệnh chạy Gradle trên Mac/Linux (`./gradlew`) và Windows
└── README.md                                  ← 📖 Tài liệu hướng dẫn của dự án
```

### Bảng tóm tắt quy tắc đặt file khi làm tính năng mới
Ví dụ sau này bạn muốn thêm tính năng **Quản lý Đơn hàng (`Order`)**, bạn chỉ cần tạo file theo đúng quy tắc:

| Thư mục (`package`) | File tạo mới | Vai trò |
|---|---|---|
| `entity/` | `Order.java` | Định nghĩa bảng `orders` trong PostgreSQL |
| `dto/` | `OrderRequest.java`, `OrderResponse.java` | Định nghĩa dữ liệu JSON nhận vào và trả ra cho Client |
| `repository/` | `OrderRepository.java` | Kế thừa `JpaRepository<Order, Long>` để đọc/ghi bảng `orders` |
| `service/` | `OrderService.java`, `OrderServiceImpl.java` | Kiểm tra tồn kho, tính tổng tiền, áp mã giảm giá |
| `controller/` | `OrderController.java` | Mở API `/api/orders` (`GET`, `POST`, `PUT`, `DELETE`) |
| `config/` | `SecurityConfig.java`, `AppConfig.java` | Cấu hình thư viện ngoài, bảo mật, CORS... |
| `exception/` *(tạo thêm khi cần)* | `GlobalExceptionHandler.java` | Gom xử lý lỗi `400`, `404` về một nơi duy nhất |

---

## 💻 Code mẫu thực tế: Xây dựng API List Product từ A → Z

Phần này hướng dẫn đầy đủ từng bước tạo API **`GET /api/products`** để lấy danh sách sản phẩm từ PostgreSQL và trả về JSON cho Client (khớp 100% với cấu trúc project `demo` của bạn).

### Sơ đồ luồng chạy (Request Flow)
```text
1. Client gọi: GET http://localhost:8080/api/products
       │
       ▼
2. ProductController.getAllProducts()          ← Nhận HTTP GET request
       │ gọi
       ▼
3. ProductServiceImpl.getAllProducts()         ← Xử lý logic & đổi Entity → DTO
       │ gọi
       ▼
4. ProductRepository.findAll()                 ← Tự sinh SQL: SELECT * FROM products
       │ truy vấn
       ▼
5. PostgreSQL (bảng products)                  ← Trả về các dòng dữ liệu
       │
       ▼
6. Trả về Client dạng JSON Array: [ {...}, {...} ]
```

---

### Bước 1: Cấu hình kết nối Database (`src/main/resources/application.properties`)
```properties
spring.application.name=demo

# Thông tin kết nối PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/demo_db
spring.datasource.username=demo_user
spring.datasource.password=demo_password

# Hibernate tự động cập nhật bảng từ @Entity và in câu SQL ra console để dễ học
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

---

### Bước 2: Tạo Entity ánh xạ bảng (`entity/Product.java`)
> Class này định nghĩa cấu trúc của bảng `products` trong PostgreSQL.

```java
package com.example.demo.entity;

import jakarta.persistence.*;

@Entity                         // Báo cho JPA/Hibernate biết đây là 1 thực thể DB
@Table(name = "products")       // Ánh xạ với bảng tên "products"
public class Product {

    @Id                                                     // Khóa chính (Primary Key)
    @GeneratedValue(strategy = GenerationType.IDENTITY)     // Tự động tăng id: 1, 2, 3...
    private Long id;

    private String name;
    private Double price;

    public Product() {} // Bắt buộc phải có constructor rỗng cho JPA

    public Product(String name, Double price) {
        this.name = name;
        this.price = price;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Double getPrice() { return price; }
}
```

---

### Bước 3: Tạo DTO trả dữ liệu về Client (`dto/ProductResponse.java`)
> Không trả trực tiếp `Entity` ra API mà bọc qua `DTO` để kiểm soát chính xác những trường nào được phép hiển thị cho Client.

```java
package com.example.demo.dto;

public class ProductResponse {

    private Long id;
    private String name;
    private Double price;

    public ProductResponse(Long id, String name, Double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    // Các hàm getter bắt buộc phải có để Jackson chuyển Object -> JSON
    public Long getId() { return id; }
    public String getName() { return name; }
    public Double getPrice() { return price; }
}
```

---

### Bước 4: Tạo Repository (`repository/ProductRepository.java`)
> Kế thừa `JpaRepository<Product, Long>` để có sẵn hàm `findAll()` lấy toàn bộ danh sách mà không cần tự viết SQL.

```java
package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.demo.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    // Đã có sẵn các hàm: findAll(), findById(), save(), deleteById()...
}
```

---

### Bước 5: Tạo Service (`service/ProductService.java` & `ProductServiceImpl.java`)
> Gọi Repository để lấy `List<Product>`, sau đó chuyển từng `Product` (Entity) sang `ProductResponse` (DTO).

```java
// 1. Interface: khai báo nghiệp vụ
package com.example.demo.service;

import java.util.List;
import com.example.demo.dto.ProductResponse;

public interface ProductService {
    List<ProductResponse> getAllProducts();
}
```

```java
// 2. Implementation: viết code xử lý thực tế
package com.example.demo.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.example.demo.dto.ProductResponse;
import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    // Constructor Injection: Spring tự đưa ProductRepository vào đây
    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll() // Lấy List<Product> từ DB
                .stream()                  // Duyệt qua từng phần tử
                .map(this::toResponse)     // Chuyển Product -> ProductResponse
                .toList();                 // Gom lại thành List<ProductResponse>
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice()
        );
    }
}
```

> **Mẹo hiểu nhanh Stream API:** Đoạn `.stream().map(this::toResponse).toList()` cho kết quả **y hệt** vòng lặp `for` truyền thống bên dưới:
> ```java
> List<Product> products = productRepository.findAll();
> List<ProductResponse> result = new ArrayList<>();
> for (Product p : products) {
>     result.add(toResponse(p));
> }
> return result;
> ```

---

### Bước 6: Tạo Controller (`controller/ProductController.java`)
> Mở cổng API `GET /api/products` để Client gọi vào.

```java
package com.example.demo.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.demo.dto.ProductResponse;
import com.example.demo.service.ProductService;

@RestController                   // Tự động convert List<ProductResponse> sang JSON
@RequestMapping("/api/products")  // Đường dẫn gốc
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // GET http://localhost:8080/api/products
    @GetMapping
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts();
    }
}
```

---

### Bước 7: Chạy và kiểm tra kết quả
1. Chạy ứng dụng:
   ```bash
   ./gradlew bootRun
   ```
2. Gọi API bằng `curl` hoặc mở trình duyệt vào `http://localhost:8080/api/products`:
   ```bash
   curl http://localhost:8080/api/products
   ```
3. Kết quả JSON nhận được:
   ```json
   [
     { "id": 1, "name": "iPhone 16", "price": 999.99 },
     { "id": 2, "name": "MacBook Pro", "price": 2499.99 }
   ]
   ```

---

### ⭐ Mở rộng thực tế: List Product có Phân trang & Sắp xếp (`Pageable`)
Khi bảng `products` có hàng chục nghìn dòng, dự án thật **không bao giờ dùng `findAll()`** lấy hết một lúc vì sẽ làm treo RAM. Thay vào đó, người ta dùng **Pagination (Phân trang)**:

```java
// 1. Trong ProductRepository.java: kế thừa sẵn từ JpaRepository, không cần viết thêm gì!
// Hoặc nếu muốn kết hợp tìm kiếm theo tên:
Page<Product> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

// 2. Trong ProductServiceImpl.java:
public Page<ProductResponse> getProductsPaged(int page, int size) {
    // Lấy trang số `page` (bắt đầu từ 0), mỗi trang `size` sản phẩm, sắp xếp giá tăng dần
    Pageable pageable = PageRequest.of(page, size, Sort.by("price").ascending());
    return productRepository.findAll(pageable).map(this::toResponse);
}

// 3. Trong ProductController.java:
// Gọi: GET /api/products/paged?page=0&size=5
@GetMapping("/paged")
public Page<ProductResponse> getProductsPaged(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "5") int size) {
    return productService.getProductsPaged(page, size);
}
```

---

## 🐘 PostgreSQL: Cách kết nối, Ưu điểm & Các câu Query SQL thực chiến

### 1. PostgreSQL là gì & Ưu điểm nổi bật
**PostgreSQL** là một hệ quản trị cơ sở dữ liệu quan hệ (RDBMS) mã nguồn mở hàng đầu thế giới, lưu dữ liệu dưới dạng bảng (hàng & cột) và truy vấn bằng ngôn ngữ SQL.

**Tại sao các dự án Spring Boot thực tế rất chuộng PostgreSQL?**
* **Miễn phí & Mã nguồn mở:** Không tốn chi phí bản quyền đắt đỏ (như Oracle hay SQL Server) ngay cả khi chạy thương mại quy mô lớn.
* **An toàn dữ liệu tuyệt đối (ACID & MVCC):** Cơ chế *MVCC (Multi-Version Concurrency Control)* giúp người đọc và người ghi không chặn nhau; dữ liệu đơn hàng/thanh toán không bị sai lệch khi có hàng nghìn người truy cập cùng lúc.
* **Hỗ trợ kiểu dữ liệu cực mạnh:** Ngoài số, chuỗi, ngày tháng, PostgreSQL hỗ trợ cả **JSON / JSONB** (lưu cấu trúc linh hoạt như MongoDB nhưng vẫn đánh index tìm cực nhanh), `UUID`, `Array`, dữ liệu bản đồ (`PostGIS`).
* **Xử lý câu query phức tạp & tối ưu tốt:** Hỗ trợ nhiều loại Index (`B-Tree`, `GIN`, `Hash`), CTE (`WITH`), Window Functions và Full-Text Search tích hợp sẵn.
* **Tương thích hoàn hảo với Spring Boot & Cloud:** Có sẵn driver chính thức, kết hợp mượt với Hibernate/JPA, Docker, AWS RDS, Supabase, Neon...

---

### 2. Cách kết nối PostgreSQL với Spring Boot

#### Bước 1: Khai báo thư viện trong `build.gradle`
Cần 2 dependency: **Spring Data JPA** (để làm việc với Entity/Repository) và **PostgreSQL Driver** (cầu nối để Java nói chuyện được với PostgreSQL).
```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    runtimeOnly 'org.postgresql:postgresql'
}
```

#### Bước 2: Cấu hình kết nối trong `src/main/resources/application.properties`
```properties
# Chuỗi JDBC URL: jdbc:postgresql://<HOST>:<PORT>/<TÊN_DATABASE>
spring.datasource.url=jdbc:postgresql://localhost:5432/demo_db
spring.datasource.username=demo_user
spring.datasource.password=demo_password
spring.datasource.driver-class-name=org.postgresql.Driver

# Hibernate tự đối chiếu @Entity để tạo/cập nhật bảng (dùng khi học/dev; lên production dùng Flyway/Liquibase)
spring.jpa.hibernate.ddl-auto=update
# In các câu SQL mà Hibernate tự sinh ra màn hình console để dễ học & debug
spring.jpa.show-sql=true
```

> **Cơ chế bên dưới (HikariCP Connection Pool):**
> Việc mở mới một kết nối tới DB rất tốn thời gian. Khi Spring Boot khởi động, nó tự tạo sẵn một "hồ kết nối" (**HikariCP**, mặc định giữ sẵn khoảng 10 kết nối mở tới PostgreSQL). Khi có API cần query, nó mượn 1 kết nối có sẵn dùng xong rồi trả lại hồ → giúp API phản hồi cực nhanh.

#### Bước 3: Kết nối bằng công cụ quản lý để tự chạy SQL
* **Dùng Terminal (`psql`):**
  ```bash
  psql -U demo_user -d demo_db
  # Lệnh hay dùng bên trong psql:
  # \dt           -> Liệt kê tất cả các bảng
  # \d products   -> Xem cấu trúc cột của bảng products
  # \q            -> Thoát
  ```
* **Dùng GUI (DBeaver):** Tạo connection chọn **PostgreSQL** → nhập Host `localhost`, Port `5432`, Database `demo_db`, Username `demo_user`, Password `demo_password` → mở **SQL Editor** để gõ và chạy query.

---

### 3. Các câu Query SQL thường dùng trong PostgreSQL

*(Áp dụng trực tiếp trên bảng `products` và `orders` trong database `demo_db` của bạn)*

#### 3.1. `INSERT` — Thêm dữ liệu
```sql
-- Thêm 1 sản phẩm
INSERT INTO products (name, price)
VALUES ('iPhone 16', 999.99);

-- Thêm nhiều sản phẩm cùng lúc (và dùng RETURNING để trả về id vừa tạo - rất hay dùng trong PostgreSQL)
INSERT INTO products (name, price)
VALUES
    ('MacBook Pro', 2499.99),
    ('AirPods Pro', 249.99),
    ('iPad Air', 599.99)
RETURNING id, name, price;
```

#### 3.2. `SELECT` & `WHERE` — Đọc và lọc dữ liệu
```sql
-- Lấy tất cả cột và dòng
SELECT * FROM products;

-- Chỉ lấy các cột cần thiết (tốt cho hiệu năng hơn SELECT *)
SELECT id, name, price FROM products;

-- Lọc theo điều kiện so sánh và khoảng giá
SELECT * FROM products WHERE price > 500;
SELECT * FROM products WHERE price BETWEEN 200 AND 1000;

-- Tìm kiếm chuỗi không phân biệt hoa thường (ILIKE là từ khóa đặc trưng rất tiện của PostgreSQL)
SELECT * FROM products WHERE name ILIKE '%iphone%';

-- Lọc theo danh sách giá trị và kết hợp nhiều điều kiện
SELECT * FROM products WHERE name IN ('iPhone 16', 'iPad Air');
SELECT * FROM products WHERE price > 300 AND name NOT ILIKE '%airpods%';
```

#### 3.3. `ORDER BY`, `LIMIT`, `OFFSET` — Sắp xếp & Phân trang
```sql
-- Lấy 3 sản phẩm đắt nhất (giảm dần: DESC, tăng dần: ASC)
SELECT * FROM products
ORDER BY price DESC
LIMIT 3;

-- Phân trang: Bỏ qua 5 dòng đầu, lấy 5 dòng tiếp theo (Trang 2, mỗi trang 5 sản phẩm)
SELECT * FROM products
ORDER BY id ASC
LIMIT 5 OFFSET 5;
```

#### 3.4. `UPDATE` & `DELETE` — Cập nhật & Xóa dữ liệu
> **Nguyên tắc sống còn:** Luôn kiểm tra kỹ điều kiện `WHERE` trước khi chạy `UPDATE` hoặc `DELETE`, nếu thiếu sẽ sửa/xóa **toàn bộ bảng**!

```sql
-- Cập nhật giá của sản phẩm có id = 1
UPDATE products
SET price = 1099.99
WHERE id = 1;

-- Tăng giá 10% cho các sản phẩm đang dưới 500
UPDATE products
SET price = price * 1.1
WHERE price < 500;

-- Xóa sản phẩm theo id
DELETE FROM products
WHERE id = 4;
```

#### 3.5. Hàm tổng hợp & `GROUP BY` / `HAVING` — Thống kê báo cáo
```sql
-- Thống kê tổng quan: tổng số sản phẩm, giá thấp nhất, cao nhất, trung bình
SELECT
    COUNT(*) AS total_products,
    MIN(price) AS min_price,
    MAX(price) AS max_price,
    ROUND(AVG(price)::numeric, 2) AS avg_price
FROM products;

-- Giả sử bảng có cột category: Đếm số sản phẩm và tổng tiền theo từng danh mục
-- WHERE lọc trước khi nhóm; HAVING lọc sau khi đã GROUP BY
SELECT category, COUNT(*) AS so_luong, SUM(price) AS tong_gia
FROM products
WHERE price > 100
GROUP BY category
HAVING COUNT(*) >= 2;
```

#### 3.6. `JOIN` — Kết hợp dữ liệu từ nhiều bảng
Giả sử bạn có thêm bảng `orders` lưu đơn hàng trỏ tới `products(id)`:
```sql
CREATE TABLE IF NOT EXISTS orders (
    id SERIAL PRIMARY KEY,
    product_id BIGINT REFERENCES products(id),
    quantity INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- INNER JOIN: Chỉ lấy những sản phẩm ĐÃ CÓ đơn hàng
SELECT o.id AS order_id, p.name, p.price, o.quantity, (p.price * o.quantity) AS total
FROM orders o
INNER JOIN products p ON o.product_id = p.id;

-- LEFT JOIN: Lấy TẤT CẢ sản phẩm, kể cả sản phẩm chưa từng bán được đơn nào (order_id sẽ là NULL)
SELECT p.id, p.name, COALESCE(SUM(o.quantity), 0) AS total_sold
FROM products p
LEFT JOIN orders o ON p.id = o.product_id
GROUP BY p.id, p.name;
```

#### 3.7. `CREATE INDEX` — Tăng tốc độ truy vấn khi bảng lớn
```sql
-- Khi bảng products có hàng triệu dòng, tạo Index giúp WHERE name = ... nhanh gấp hàng trăm lần
CREATE INDEX idx_products_name ON products(name);
```

---

### 4. Cách chạy câu SQL tùy chỉnh trong Spring Boot (`@Query`)
Khi các hàm mặc định của `JpaRepository` (`findAll`, `findById`) chưa đáp ứng được các câu query phức tạp (như `JOIN` nhiều bảng hoặc thống kê), bạn có thể viết thẳng câu query trong `ProductRepository.java` bằng `@Query`:

```java
package com.example.demo.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.demo.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Cách 1: Viết JPQL (truy vấn trên tên Class Entity `Product`, không phải tên bảng)
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :min AND :max ORDER BY p.price ASC")
    List<Product> findByPriceRange(@Param("min") Double min, @Param("max") Double max);

    // Cách 2: Viết Native SQL (truy vấn bằng SQL thuần của PostgreSQL với nativeQuery = true)
    @Query(value = "SELECT * FROM products WHERE name ILIKE %:keyword% ORDER BY id DESC", nativeQuery = true)
    List<Product> searchByNameNative(@Param("keyword") String keyword);
}
```

---

## 🚀 Câu hỏi kỹ thuật nâng cao & Cách tối ưu hiệu năng

### Phần A: Các câu hỏi kỹ thuật nâng cao (Mid / Senior Level)

#### 1. Tại sao gắn `@Transactional` rồi mà dữ liệu vẫn KHÔNG Rollback khi có lỗi?
Spring `@Transactional` hoạt động bằng **AOP Proxy** bọc bên ngoài class. Nó sẽ **thất bại (âm thầm không rollback)** trong 3 trường hợp kinh điển sau:
1. **Self-invocation (Tự gọi hàm trong cùng một class):** Khi hàm `A()` (không có `@Transactional`) gọi `this.B()` (có `@Transactional`), lời gọi đi thẳng qua `this` chứ **không đi qua Proxy** → `@Transactional` bị bỏ qua!
2. **Hàm không phải `public`:** Spring Proxy không chặn được hàm `private` / `protected`.
3. **Bắt lỗi `try-catch` rồi nuốt mất, hoặc gặp Checked Exception:** Mặc định Spring chỉ rollback khi gặp `RuntimeException` / `Error`, không rollback với `Exception` kiểm tra (như `IOException`).

**Cách xử lý chuẩn:**
```java
@Service
public class OrderService {
    // Khai báo rollbackFor để rollback với mọi loại Exception
    @Transactional(rollbackFor = Exception.class)
    public void createOrder() throws IOException {
        // Nếu muốn gọi hàm transactional khác, hãy tách hàm đó sang một Bean Service khác
        // thay vì gọi `this.otherMethod()` trong cùng class!
    }
}
```

---

#### 2. Bean Singleton trong Spring có an toàn đa luồng (Thread-Safe) không?
* **Câu trả lời:** Mặc định **KHÔNG tự động thread-safe!**
* **Giải thích:** Bean `@Service`, `@RestController` mặc định có scope là `singleton` (chỉ có 1 instance duy nhất phục vụ hàng nghìn request song song). Nếu bạn khai báo biến thay đổi được ở cấp class (stateful), các luồng sẽ ghi đè dữ liệu của nhau (**Race Condition**).
* **Quy tắc vàng:** Mọi Spring Bean phải thiết kế **Stateless** — chỉ giữ các dependency `final`, còn dữ liệu xử lý của từng request phải là biến cục bộ (local variable) bên trong method.

```java
@Service
public class BadService {
    private int count = 0; // ❌ NGUY HIỂM: nhiều request dùng chung biến này sẽ bị sai số!
}

@Service
public class GoodService {
    private final ProductRepository repo; // ✅ AN TOÀN: final dependency, không chứa state thay đổi
}
```

---

#### 3. Làm sao chống 2 người mua cùng lúc sản phẩm cuối cùng (Concurrency / Race Condition)?
Giả sử kho còn `1` iPhone, 2 khách bấm "Mua ngay" ở cùng 1 mili-giây. Nếu chỉ đọc `stock == 1` bằng Java rồi mới trừ thì cả 2 đều mua được → kho bị âm `-1`!

**3 cách giải quyết trong thực tế:**
1. **Atomic Update SQL (Nhanh & gọn nhất cho trừ kho):** Đẩy điều kiện kiểm tra xuống thẳng 1 câu SQL duy nhất:
   ```java
   @Modifying
   @Query("UPDATE Product p SET p.stock = p.stock - :qty WHERE p.id = :id AND p.stock >= :qty")
   int decreaseStock(@Param("id") Long id, @Param("qty") int qty);
   // Nếu hàm trả về 0 dòng được update -> Hết hàng!
   ```
2. **Optimistic Locking (Khóa lạc quan với `@Version`):** Thêm cột `@Version private Long version;` vào Entity. Ai cập nhật sau với `version` cũ sẽ bị văng lỗi `OptimisticLockException` để thử lại. Phù hợp khi ít xung đột.
3. **Pessimistic Locking (Khóa bi quan):** Dùng `@Lock(LockModeType.PESSIMISTIC_WRITE)` (tương ứng `SELECT ... FOR UPDATE` trong PostgreSQL) để khóa dòng dữ liệu đó lại cho đến khi transaction hiện tại xong.

---

#### 4. Cảnh báo `spring.jpa.open-in-view` (OSIV) là gì? Tại sao nên tắt ở Production?
* **Khái niệm:** Mặc định Spring Boot bật `spring.jpa.open-in-view=true`. Nó giữ kết nối Database **mở suốt từ lúc vào Controller cho đến khi render xong JSON trả về Client** (mục đích để lỡ gọi `LAZY` ở Controller không bị lỗi `LazyInitializationException`).
* **Tác hại:** Nếu Controller phải gọi thêm một API bên ngoài mất 3 giây trước khi trả về, kết nối PostgreSQL bị "chiếm giữ vô ích" suốt 3 giây → nhanh chóng cạn kiệt **Connection Pool** khi có nhiều người dùng.
* **Cách tối ưu:** Tắt OSIV trong `application.properties` và lấy đủ dữ liệu (qua DTO / `JOIN FETCH`) ngay trong tầng `@Service`:
  ```properties
  spring.jpa.open-in-view=false
  ```

---

#### 5. Xử lý tác vụ nặng bất đồng bộ (`@Async`) như thế nào cho đúng?
* **Vấn đề:** Đặt hàng xong cần gửi email, xuất hóa đơn PDF mất 3 giây. Nếu chạy đồng bộ, user phải xoay vòng chờ 3 giây.
* **Giải pháp:** Bật `@EnableAsync` và gắn `@Async` cho hàm gửi email để chạy ở luồng nền, trả response đặt hàng thành công ngay lập tức.
* **Lưu ý nâng cao:** Phải tự cấu hình `ThreadPoolTaskExecutor` (giới hạn `corePoolSize`, `maxPoolSize`, `queueCapacity`). Nếu dùng mặc định của Spring, có nguy cơ tạo thread mới liên tục dẫn đến tràn RAM (`OutOfMemoryError`), và nhớ `@Async` cũng dùng Proxy nên **không được gọi trong cùng class**.

---

#### 6. Tại sao `@Transactional` không dùng được giữa nhiều Microservices? (Saga & Outbox Pattern)
* Trong Microservices, `OrderService` và `PaymentService` nằm ở 2 server & 2 database khác nhau, nên `@Transactional` của Spring chỉ quản lý được 1 DB cục bộ.
* **Giải pháp:** Dùng **Saga Pattern** (chia quy trình thành các bước nhỏ nối tiếp nhau qua Kafka/RabbitMQ; nếu bước sau lỗi thì bắn sự kiện **Compensating Transaction** để hoàn tác bước trước) kết hợp **Transactional Outbox** để đảm bảo không bị mất sự kiện khi DB đã lưu nhưng gửi message bị rớt mạng.

---

### Phần B: Các kỹ thuật tối ưu hóa hiệu năng (Performance Optimization)

> **Nguyên tắc 80/20:** 80% tình trạng chậm của ứng dụng Spring Boot đến từ **Database & JPA**, chỉ 20% đến từ code Java. Hãy tối ưu theo thứ tự ưu tiên từ 1 → 4 dưới đây.

#### 1. Tối ưu Database & Spring Data JPA (Quan trọng nhất)

| Vấn đề thường gặp | Cách tối ưu chuẩn | Code / Config minh họa |
|---|---|---|
| **Lỗi N+1 Query** (1 query lấy list + N query lấy quan hệ) | Dùng `JOIN FETCH` hoặc `@EntityGraph` | `@Query("SELECT p FROM Product p JOIN FETCH p.category")` |
| **Kéo thừa cột nặng** (`SELECT *` dù chỉ cần tên & giá) | Dùng **DTO Projection** chỉ select đúng cột cần thiết | `@Query("SELECT new com.example.demo.dto.ProductResponse(p.id, p.name, p.price) FROM Product p")` |
| **Tốn CPU cho Dirty Checking** ở các hàm chỉ đọc | Gắn `readOnly = true` (Hibernate bỏ theo dõi thay đổi, dễ trỏ sang DB Read Replica) | `@Transactional(readOnly = true)` trên hàm `getAllProducts()` |
| **Lưu 10.000 dòng cực chậm** do gọi `save()` từng cái | Dùng `saveAll()` + bật **JDBC Batching** | `spring.jpa.properties.hibernate.jdbc.batch_size=50`<br>`spring.jpa.properties.hibernate.order_inserts=true` |
| **Phân trang sâu bị chậm** (`OFFSET 100000`) | Dùng **Cursor/Keyset Pagination** dựa theo `id` cuối cùng của trang trước | `SELECT * FROM products WHERE id > :lastId ORDER BY id ASC LIMIT 20` |
| **Query chạy chậm trên bảng lớn** | Đánh **Index** đúng cột hay `WHERE`/`JOIN` và kiểm tra bằng `EXPLAIN ANALYZE` trong PostgreSQL | `EXPLAIN ANALYZE SELECT * FROM products WHERE name = 'iPhone 16';` |

---

#### 2. Tối ưu Connection Pool (HikariCP)
Nhiều người lầm tưởng tăng `maximum-pool-size` lên `100` hay `500` sẽ nhanh hơn — thực tế điều này làm PostgreSQL bị nghẽn vì phải chuyển ngữ cảnh (context switching) liên tục.
* **Công thức tối ưu thực tế:** Số kết nối lý tưởng thường chỉ từ **10 đến 20 kết nối** cho mỗi instance ứng dụng (`(Số core CPU của DB * 2) + số ổ đĩa`).
```properties
spring.datasource.hikari.maximum-pool-size=15
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=3000
```

---

#### 3. Tối ưu bằng Caching & Nén dữ liệu mạng
* **Redis Cache (`@Cacheable`):** Những dữ liệu ít thay đổi nhưng đọc nhiều (danh mục sản phẩm, bảng giá, top bán chạy) nên cache vào Redis trên RAM để tránh đánh vào PostgreSQL mỗi lần tải trang.
  ```java
  @Cacheable(value = "products", key = "#id")
  public ProductResponse getProductById(Long id) { ... }

  @CacheEvict(value = "products", key = "#id") // Xóa cache ngay khi sản phẩm bị sửa/xóa
  public ProductResponse updateProduct(Long id, ProductRequest req) { ... }
  ```
* **Bật nén Gzip cho JSON Response:** Giảm 60-80% kích thước JSON trả về qua mạng (rất hiệu quả với API list nhiều dữ liệu):
  ```properties
  server.compression.enabled=true
  server.compression.min-response-size=1024
  ```

---

#### 4. Tối ưu Java 21+ & JVM (Virtual Threads)
* **Bật Virtual Threads (Java 21 + Spring Boot 3.2+):**
  * Truyền thống: 1 HTTP request chiếm 1 Platform Thread (~1MB RAM) → chờ DB phản hồi thì thread đó ngồi chơi không.
  * **Virtual Threads (Project Loom):** Nhẹ hơn hàng nghìn lần; khi thread chờ DB/API ngoài, JVM tự nhường CPU cho request khác → tăng khả năng chịu tải đồng thời lên gấp nhiều lần chỉ với **1 dòng cấu hình**:
    ```properties
    spring.threads.virtual.enabled=true
    ```
* **Tối ưu JVM trong Container (Docker):**
  * Giới hạn RAM hợp lý để tránh bị OS kill (OOMKilled), thường đặt heap chiếm ~70-75% RAM container:
    ```bash
    java -XX:+UseG1GC -XX:MaxRAMPercentage=75.0 -jar app.jar
    ```
* **Viết code Java sạch hiệu năng:** Tránh nối chuỗi bằng `+` trong vòng lặp lớn (dùng `StringBuilder`), dùng `HashMap`/`HashSet` thay cho tìm kiếm tuyến tính `list.contains()` khi dữ liệu lớn.
