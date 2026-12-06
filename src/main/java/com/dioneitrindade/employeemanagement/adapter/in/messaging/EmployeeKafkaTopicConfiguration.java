package com.dioneitrindade.employeemanagement.adapter.in.messaging;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.apache.kafka.clients.admin.NewTopic;

@Configuration
public class EmployeeKafkaTopicConfiguration {
    @Bean
    public NewTopic employeeCreatedTopic(
            @Value("${app.kafka.topics.employee-created:employee.created.v1}") String topic) {
        return TopicBuilder.name(topic).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic employeeCreatedDeadLetterTopic(
            @Value("${app.kafka.topics.employee-created:employee.created.v1}") String topic) {
        return TopicBuilder.name(topic + ".DLT").partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic employeeStatusChangedTopic(
            @Value("${app.kafka.topics.employee-status-changed:employee.status-changed.v1}") String topic) {
        return TopicBuilder.name(topic).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic employeeStatusChangedDeadLetterTopic(
            @Value("${app.kafka.topics.employee-status-changed:employee.status-changed.v1}") String topic) {
        return TopicBuilder.name(topic + ".DLT").partitions(1).replicas(1).build();
    }
}
