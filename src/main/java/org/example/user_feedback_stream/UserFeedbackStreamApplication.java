package org.example.user_feedback_stream;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class UserFeedbackStreamApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserFeedbackStreamApplication.class, args);
	}

}
