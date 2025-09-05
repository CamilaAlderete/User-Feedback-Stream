package org.example.user_feedback_stream.model;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class FeedbackEvent {
    private Long userId;
    private Long itemId;
    private Long timestamp; //EPOCH
}
