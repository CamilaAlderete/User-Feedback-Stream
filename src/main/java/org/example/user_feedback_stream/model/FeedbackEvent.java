package org.example.user_feedback_stream.model;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class FeedbackEvent {
    @NotNull
    @Positive
    @JsonProperty("user_id")
    private Long userId;
    
    @NotNull
    @Positive
    @JsonProperty("item_id")
    private Long itemId;

    @JsonProperty("timestamp")
    private Long timestamp;
}
