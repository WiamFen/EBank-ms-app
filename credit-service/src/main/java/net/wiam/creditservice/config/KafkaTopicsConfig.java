package net.wiam.creditservice.config;

import net.wiam.creditservice.events.Topics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicsConfig {

    @Bean
    NewTopic creditCreatedTopic() {
        return TopicBuilder.name(Topics.CREDIT_CREATED).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic creditDecidedTopic() {
        return TopicBuilder.name(Topics.CREDIT_DECIDED).partitions(3).replicas(1).build();
    }
}
