package com.example.demo.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.demo.dto.BlogResponse;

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
				log.error(">>> [Kafka Producer] Gửi message thất bại: {}", ex.getMessage(), ex);
				return;
			}
			var metadata = result.getRecordMetadata();
			log.info(">>> [Kafka Producer] Đã gửi thành công topic={}, partition={}, offset={}, message={}",
					metadata.topic(), metadata.partition(), metadata.offset(), message);
		});
	}
}
