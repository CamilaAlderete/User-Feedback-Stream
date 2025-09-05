package org.example.user_feedback_stream.kafka;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

//Creacion del topico si no existe

/*@Configuration
public class KafkaTopicsConfig {
    @Bean
    public NewTopic feedbackTopic(@Value("${spring.kafka.template.default-topic}") String name){
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }
}*/
