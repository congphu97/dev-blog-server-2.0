package com.example.demo.kafka;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class BlogKafkaConsumer {

	private static final Logger log = LoggerFactory.getLogger(BlogKafkaConsumer.class);
	private final List<String> receivedMessages = new CopyOnWriteArrayList<>();

	@KafkaListener(topics = BlogKafkaProducer.TOPIC, groupId = "${spring.kafka.consumer.group-id}")
	public void handleBlogEvent(String message) {
		log.info("<<< [Kafka Consumer] Nhận được message từ Aiven Kafka: {}", message);
		receivedMessages.add(message);
	}

	public List<String> getReceivedMessages() {
		return List.copyOf(receivedMessages);
	}
}
