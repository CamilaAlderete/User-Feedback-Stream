package org.example.user_feedback_stream.kafka;

import lombok.extern.slf4j.Slf4j;
import org.example.user_feedback_stream.model.FeedbackEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class FeedbackProducer {
    private final KafkaTemplate<String, FeedbackEvent> kafkaTemplate;

    public FeedbackProducer(KafkaTemplate<String, FeedbackEvent> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(FeedbackEvent event){
        if (event.getTimestamp() == null) {
            event.setTimestamp(System.currentTimeMillis());
        }
        
        String key = String.valueOf(event.getUserId());
        log.debug("Enviando evento de feedback a Kafka: key={}, event={}", key, event);
        
        CompletableFuture<SendResult<String, FeedbackEvent>> future = kafkaTemplate.sendDefault(key, event);
        
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.debug("Evento de feedback enviado exitosamente: key={}, offset={}", key, result.getRecordMetadata().offset());
            } else {
                log.error("Error al enviar evento de feedback: key={}", key, ex);
                throw new RuntimeException("Error al enviar evento de feedback", ex);
            }
        });
    }
}
