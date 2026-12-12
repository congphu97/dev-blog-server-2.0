package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Product;

/**
 * 1. @Repository:
 * Đánh dấu đây là Bean tầng truy xuất CSDL (Data Access Layer).
 * Tự động chuyển đổi các lỗi SQL cấp thấp (SQLException) thành các ngoại lệ của Spring DataAccessException.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

	// Derived Query: Spring tự dịch tên hàm thành SELECT * FROM products WHERE LOWER(name) LIKE LOWER('%keyword%')
	List<Product> findByNameContainingIgnoreCase(String keyword);

	/**
	 * Native SQL Update trong PostgreSQL:
	 * - Bắt buộc phải có @Modifying khi chạy câu lệnh UPDATE / DELETE.
	 * - clearAutomatically = true: xóa cache cũ của Hibernate để lần SELECT tiếp theo lấy đúng tên mới từ DB.
	 * - Nếu cuối tên có số (vd: "iPhone 16") -> tăng lên 1 ("iPhone 17"), ngược lại nối thêm " 1".
	 */
	@Modifying(clearAutomatically = true)
	@Query(value = """
			UPDATE products
			SET name = CASE
				WHEN name ~ '\\d+$' THEN
					REGEXP_REPLACE(name, '(\\d+)$', (SUBSTRING(name FROM '(\\d+)$')::INT + 1)::TEXT)
				ELSE
					name || ' 1'
			END
			WHERE name ILIKE CONCAT('%', :keyword, '%')
			""", nativeQuery = true)
	int upgradeVersionByKeyword(@Param("keyword") String keyword);
}
