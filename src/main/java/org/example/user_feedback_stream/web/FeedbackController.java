package org.example.user_feedback_stream.web;

import org.example.user_feedback_stream.kafka.FeedbackProducer;
import org.example.user_feedback_stream.model.FeedbackEvent;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class FeedbackController {
    // Rest para publicar evento
    private final FeedbackProducer producer;

    public FeedbackController(FeedbackProducer producer){
        this.producer = producer;
    }

    @PostMapping("/feedback")
    public ResponseEntity<?> publish(@RequestBody FeedbackEvent event){
        producer.send(event);
        return ResponseEntity.accepted().build();
    }
}
