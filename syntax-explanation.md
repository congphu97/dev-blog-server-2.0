# Giải thích ProductServiceImpl.java — Từng dòng

## Toàn bộ file

```java
package com.example.demo.service;                          // ① Khai báo package

import java.util.List;                                      // ② Import thư viện
import org.springframework.stereotype.Service;
import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;

@Service                                                    // ③ Annotation
public class ProductServiceImpl implements ProductService { // ④ Khai báo class

    private final ProductRepository productRepository;      // ⑤ Dependency

    public ProductServiceImpl(ProductRepository productRepository) { // ⑥ Constructor
        this.productRepository = productRepository;
    }

    @Override                                               // ⑦ Override method
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()                  // ⑧ Method chain
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)    // ⑨ Optional
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        return toResponse(product);
    }

    @Override
    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product(request.getName(), request.getPrice()); // ⑩ Tạo object
        Product saved = productRepository.save(product);
        return toResponse(saved);
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        product.setName(request.getName());                 // ⑪ Setter
        product.setPrice(request.getPrice());
        Product updated = productRepository.save(product);
        return toResponse(updated);
    }

    @Override
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {            // ⑫ Kiểm tra tồn tại
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    private ProductResponse toResponse(Product product) {   // ⑬ Helper method
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice());
    }
}
```

---

## Giải thích từng phần

### ① `package` — Địa chỉ của file
```java
package com.example.demo.service;
```
Giống như **địa chỉ nhà**. File này nằm trong thư mục `service`.

### ② `import` — Mượn đồ từ nơi khác
```java
import java.util.List;
import org.springframework.stereotype.Service;
```
Giống **#include** trong C. Muốn dùng `List`, `@Service` thì phải import trước.

### ③ `@Service` — Đánh dấu đây là Service
```java
@Service
```
Nói với Spring Boot: *"Đây là class xử lý logic, hãy quản lý nó cho tôi."*

Các annotation phổ biến:
| Annotation | Ý nghĩa |
|---|---|
| `@Service` | Class xử lý logic |
| `@RestController` | Class xử lý API request |
| `@Entity` | Class đại diện bảng DB |
| `@Repository` | Class truy vấn DB |
| `@Override` | Ghi đè method từ interface |

### ④ `implements` — Cam kết thực hiện interface
```java
public class ProductServiceImpl implements ProductService
```
- `ProductServiceImpl` **cam kết** sẽ viết code cho tất cả method trong `ProductService`
- Giống ký hợp đồng: interface là hợp đồng, impl là người thực hiện

### ⑤ `private final` — Biến không thay đổi
```java
private final ProductRepository productRepository;
```
- `private` = chỉ dùng trong class này
- `final` = gán 1 lần, không đổi được

### ⑥ Constructor Injection — Spring tự truyền dependency
```java
public ProductServiceImpl(ProductRepository productRepository) {
    this.productRepository = productRepository;
}
```
Spring Boot **tự động** tìm `ProductRepository` và truyền vào. Bạn không cần `new ProductRepository()`.

> Đây gọi là **Dependency Injection (DI)** — một khái niệm cốt lõi của Spring.

### ⑧ Stream API — Xử lý danh sách kiểu hiện đại
```java
productRepository.findAll()    // Lấy List<Product> từ DB
    .stream()                  // Chuyển thành stream (dòng chảy dữ liệu)
    .map(this::toResponse)     // Chuyển mỗi Product → ProductResponse
    .toList();                 // Gom lại thành List
```

Tương đương cách viết cũ:
```java
List<Product> products = productRepository.findAll();
List<ProductResponse> result = new ArrayList<>();
for (Product p : products) {
    result.add(toResponse(p));
}
return result;
```

### ⑨ Optional + orElseThrow — Xử lý "không tìm thấy"
```java
productRepository.findById(id)
    .orElseThrow(() -> new RuntimeException("Product not found"));
```
- `findById()` trả về `Optional<Product>` (có thể có hoặc không)
- `orElseThrow()` = nếu không có → ném lỗi

Tương đương:
```java
Optional<Product> optional = productRepository.findById(id);
if (optional.isEmpty()) {
    throw new RuntimeException("Product not found");
}
Product product = optional.get();
```

### ⑩ `new` — Tạo object mới
```java
Product product = new Product(request.getName(), request.getPrice());
```
Tạo Product mới từ dữ liệu client gửi lên.

### ⑪ Getter/Setter — Đọc/ghi thuộc tính
```java
product.setName(request.getName());
//       ↑ ghi           ↑ đọc
```

### ⑫ `throw` — Ném lỗi
```java
throw new RuntimeException("Product not found");
```
Dừng chương trình và báo lỗi cho client.

### ⑬ Helper method — Hàm phụ trợ
```java
private ProductResponse toResponse(Product product) {
    return new ProductResponse(product.getId(), product.getName(), product.getPrice());
}
```
Chuyển Entity → DTO. Viết riêng ra để **không lặp code**.

---

## 🗺️ Lộ trình học — Từng bước một

> [!IMPORTANT]
> Đừng cố học hết cùng lúc! Đi theo thứ tự từ 1 đến 5.

### Bước 1: Java cơ bản (1-2 tuần)
Cần nắm vững trước khi học Spring:
- Biến, kiểu dữ liệu, if/else, loop
- Class, Object, Constructor
- Interface, implements
- List, Map
- Getter/Setter

📚 Học ở đâu:
- [W3Schools Java](https://www.w3schools.com/java/) — ngắn gọn, dễ hiểu
- [Java Tutorial - Programiz](https://www.programiz.com/java-programming) — có ví dụ chạy online

### Bước 2: Java nâng cao (1 tuần)
- **Stream API** (.stream(), .map(), .filter())
- **Optional** (orElseThrow, isPresent)
- **Lambda** (x -> x.getName())
- **Generics** (List\<Product\>, Optional\<Product\>)

📚 Học: [Baeldung Java Streams](https://www.baeldung.com/java-streams)

### Bước 3: Spring Boot cơ bản (1-2 tuần)
- `@RestController`, `@GetMapping`, `@PostMapping`
- `@Service`, `@Repository`, `@Entity`
- **Dependency Injection** (Constructor Injection)
- `application.properties` config

📚 Học:
- [Spring Boot Official Guide](https://spring.io/guides/gs/spring-boot)
- [Baeldung Spring Boot](https://www.baeldung.com/spring-boot)

### Bước 4: Spring Data JPA (1 tuần)
- `JpaRepository` (findAll, findById, save, delete)
- Custom query methods
- Relationship (@OneToMany, @ManyToOne)

### Bước 5: Nâng cao
- Exception handling (`@ControllerAdvice`)
- Validation (`@Valid`, `@NotNull`)
- Security (JWT, Spring Security)
- Testing (JUnit, Mockito)

> [!TIP]
> **Cách học nhanh nhất:** Đọc lý thuyết 30% + Code thực hành 70%.
> Mỗi khái niệm mới, hãy **tự tay viết code** rồi chạy thử, đừng chỉ đọc!
