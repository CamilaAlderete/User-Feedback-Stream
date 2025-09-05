package org.example.user_feedback_stream.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.example.user_feedback_stream.model.FeedbackEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.reactive.function.client.WebClient;


@Service
public class FeedbackConsumer {

    @Autowired
    private WebClient recommenderWebClient;

    @Value("${app.recommender.incoming-path}")
    private String incomingPath;

    public FeedbackConsumer() {
    }

    //simple
    @KafkaListener(topics = "${app.topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void onMessage(FeedbackEvent event){
        System.out.printf("Consumed: user=%d item=%d ts=%d%n", event.getUserId(), event.getItemId(), event.getTimestamp());

        recommenderWebClient.post()
                .uri(incomingPath)
                .bodyValue(event)
                .retrieve()
                .toBodilessEntity()
                .doOnSuccess(response -> System.out.println("Enviado a Flask correctamente"))
                .doOnError(error -> System.err.println("Error al enviar a Flask: " + error.getMessage()))
                .subscribe();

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
