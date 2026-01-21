package org.example.user_feedback_stream.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Component("recommenderService")
public class HealthConfig implements HealthIndicator {

    private final WebClient recommenderWebClient;
    
    @Value("${app.recommender.timeout:5s}")
    private Duration timeout;

    public HealthConfig(WebClient recommenderWebClient) {
        this.recommenderWebClient = recommenderWebClient;
    }

    @Override
    public Health health() {
        try {
            recommenderWebClient.get()
                    .uri("/health")
                    .retrieve()
                    .toBodilessEntity()
                    .timeout(timeout)
                    .block();
            
            return Health.up()
                    .withDetail("recommenderService", "Disponible")
                    .build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail("recommenderService", "No disponible")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}