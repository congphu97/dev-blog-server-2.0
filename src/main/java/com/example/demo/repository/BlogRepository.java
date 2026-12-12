package com.example.demo.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Blog;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Long> {
	interface AuthorBlogCount {
		String getAuthor();
		Long getTotal();
	}

	@Override
	@EntityGraph(attributePaths = "user")
	List<Blog> findAll();

	@Override
	@EntityGraph(attributePaths = "user")
	Page<Blog> findAll(Pageable pageable);

	@EntityGraph(attributePaths = "user")
	List<Blog> findByUserId(Long userId);

	List<Blog> findAllByOrderByCreatedAtDesc();

	// Spring Data JPA tự sinh SQL: SELECT COUNT(*) FROM blog WHERE LOWER(author) = LOWER(?)
	long countByAuthorIgnoreCase(String author);

	// Để PostgreSQL tự GROUP BY + COUNT(*) và sắp xếp giảm dần, chỉ trả kết quả đã tổng hợp về Java
	@Query(value = """
			SELECT COALESCE(NULLIF(TRIM(author), ''), 'Ẩn danh') AS author,
			       COUNT(*) AS total
			FROM blog
			GROUP BY COALESCE(NULLIF(TRIM(author), ''), 'Ẩn danh')
			ORDER BY total DESC
			""", nativeQuery = true)
	List<AuthorBlogCount> countBlogsByAuthorInDb();

	// SQL tự GROUP BY + COUNT(*) + ORDER BY + LIMIT lấy thẳng Top N tác giả
	@Query(value = """
			SELECT COALESCE(NULLIF(TRIM(author), ''), 'Ẩn danh') AS author,
			       COUNT(*) AS total
			FROM blog
			GROUP BY COALESCE(NULLIF(TRIM(author), ''), 'Ẩn danh')
			ORDER BY total DESC
			LIMIT :limit
			""", nativeQuery = true)
	List<AuthorBlogCount> findTopAuthorsInDb(@Param("limit") int limit);
}
