package org.example.user_feedback_stream.web;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.user_feedback_stream.kafka.FeedbackProducer;
import org.example.user_feedback_stream.model.FeedbackEvent;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Slf4j
public class FeedbackController {
    private final FeedbackProducer producer;

    public FeedbackController(FeedbackProducer producer){
        this.producer = producer;
    }

    @PostMapping("/feedback")
    public ResponseEntity<?> publish(@Valid @RequestBody FeedbackEvent event){
        log.debug("Evento de feedback recibido: userId={}, itemId={}", event.getUserId(), event.getItemId());
        
        try {
            producer.send(event);
            log.info("Evento de feedback publicado exitosamente para usuario: {}", event.getUserId());
            return ResponseEntity.accepted().build();
        } catch (Exception e) {
            log.error("Error al publicar evento de feedback para usuario: {}", event.getUserId(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
