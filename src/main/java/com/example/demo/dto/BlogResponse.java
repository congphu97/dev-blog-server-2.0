package com.example.demo.dto;

// DTO trả về cho client (có thể ẩn/thêm field tuỳ ý)
public class BlogResponse {

	private Long id;

	private String title;

	private String content;

	private String author;

	private String createdAt;

	private Long userId;

	private String userName;

	public BlogResponse() {
	}

	public BlogResponse(Long id, String title, String content, String author, String createdAt) {
		this.id = id;
		this.title = title;
		this.content = content;
		this.author = author;
		this.createdAt = createdAt;
	}

	public BlogResponse(Long id, String title, String content, String author, String createdAt,
			Long userId, String userName) {
		this(id, title, content, author, createdAt);
		this.userId = userId;
		this.userName = userName;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}

	public String getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(String createdAt) {
		this.createdAt = createdAt;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}
}

