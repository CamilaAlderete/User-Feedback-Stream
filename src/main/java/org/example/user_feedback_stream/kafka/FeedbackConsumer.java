package org.example.user_feedback_stream.kafka;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.example.user_feedback_stream.model.FeedbackEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;

@Service
@Slf4j
public class FeedbackConsumer {

    @Autowired
    private WebClient recommenderWebClient;

    @Value("${app.recommender.incoming-path}")
    private String incomingPath;

    @Value("${app.recommender.timeout:10s}")
    private Duration timeout;

    @KafkaListener(topics = "${app.topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void onMessage(ConsumerRecord<String, FeedbackEvent> record, Acknowledgment ack) {
        FeedbackEvent event = record.value();
        log.info("Evento de feedback consumido: key={}, userId={}, itemId={}, timestamp={}", 
                record.key(), event.getUserId(), event.getItemId(), event.getTimestamp());

        sendToRecommender(event);
        ack.acknowledge();
        log.debug("Evento procesado y confirmado para usuario: {}", event.getUserId());
    }

    private void sendToRecommender(FeedbackEvent event) {
        log.debug("Enviando evento de feedback al servicio recomendador: userId={}", event.getUserId());
        
        try {
            recommenderWebClient.post()
                    .uri(incomingPath)
                    .bodyValue(event)
                    .retrieve()
                    .toBodilessEntity()
                    .timeout(timeout)
                    .doOnSuccess(response -> 
                        log.info("Evento de feedback enviado exitosamente al recomendador para usuario: {}", event.getUserId())
                    )
                    .block();
        } catch (Exception e) {
            log.error("Error al conectar con el servicio recomendador para usuario: {}. Servicio no disponible: {}", 
                     event.getUserId(), e.getMessage());
            // No relanzamos la excepción para evitar que el consumer se detenga
        }
    }



    //@KafkaListener(topics = "${app.topic}", containerFactory = "kafkaListenerContainerFactory")
    //public void onMessage(ConsumerRecord<String, FeedbackEvent> record, Acknowledgment ack) {
//        FeedbackEvent event = record.value();
//        System.out.printf("Consumed -> key=%s value=%s%n", record.key(), event);
//
//        // Reintento simple (3 intentos) antes de NACK (no confirmar offset)
//        int attempts = 0;
//        int maxAttempts = 3;
//        long backoffMs = 200;
//
//        while (true) {
//            try {
//                recommenderClient.post()
//                        .uri(incomingPath)
//                        .body(event)
//                        .retrieve()
//                        .toBodilessEntity();
//                // OK → confirmamos offset
//                ack.acknowledge();
//                return;
//            } catch (Exception ex) {
//                attempts++;
//                System.err.printf("Error POST a Flask (intento %d/%d): %s%n",
//                        attempts, maxAttempts, ex.getMessage());
//                if (attempts >= maxAttempts) {
//                    // No confirmamos: el mensaje queda pendiente para re-proceso
//                    // (o será redeliver en el próximo poll)
//                    return;
//                }
//                try { Thread.sleep(backoffMs); } catch (InterruptedException ignored) {}
//                backoffMs *= 2; // backoff exponencial
//            }
//        }
//    }
//

}
