package org.example.user_feedback_stream.kafka;

import org.example.user_feedback_stream.model.FeedbackEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class FeedbackProducer {
    private final KafkaTemplate<String, FeedbackEvent> kafkaTemplate;

    public FeedbackProducer(KafkaTemplate<String, FeedbackEvent> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(FeedbackEvent event){
        if (event.getTimestamp() == null) {
            event.setTimestamp(System.currentTimeMillis());
        }
        kafkaTemplate.sendDefault(String.valueOf(event.getUserId()), event);
    }
}
