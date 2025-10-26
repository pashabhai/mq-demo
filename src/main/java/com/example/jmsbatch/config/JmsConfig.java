package com.example.jmsbatch.config;

import com.example.jmsbatch.container.BatchMessageListenerContainer;
import com.example.jmsbatch.listener.BatchMessageListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.Session;

@Configuration
public class JmsConfig {

    @Value("${app.jms.destination:SAMPLE.QUEUE}")
    private String destination;

    @Value("${app.jms.batch.size:10}")
    private int batchSize;

    @Value("${app.jms.receive.timeout:5000}")
    private long receiveTimeout;

    // Custom batch container for processing messages in batches
    @Bean
    public BatchMessageListenerContainer batchMessageListenerContainer(
            ConnectionFactory connectionFactory,
            BatchMessageListener batchMessageListener) {
        BatchMessageListenerContainer container = new BatchMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.setDestinationName(destination);
        container.setMessageListener(batchMessageListener);
        container.setBatchSize(batchSize);
        container.setReceiveTimeout(receiveTimeout);
        container.setSessionTransacted(true);  // Transactions for batch commit/rollback
        container.setSessionAcknowledgeMode(Session.AUTO_ACKNOWLEDGE);
        container.setConcurrency("1");  // Single thread; adjust for parallelism
        container.afterPropertiesSet();
        container.start();
        return container;
    }
}