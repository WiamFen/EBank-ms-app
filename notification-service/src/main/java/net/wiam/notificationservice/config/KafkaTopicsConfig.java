package net.wiam.notificationservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicsConfig {

    /** Même déclaration que credit-service : le topic existe quel que soit le service démarré en premier. */
    @Bean
    NewTopic creditDecidedTopic() {
        return TopicBuilder.name("credit.decided").partitions(3).replicas(1).build();
    }
}
