package com.tmf.bss.quote.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ConsumerRecordRecoverer;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.ExponentialBackOff;
import tools.jackson.core.JacksonException;

@Configuration
public class KafkaErrorHandlingConfig {
    private static final Logger logger = LoggerFactory.getLogger(KafkaErrorHandlingConfig.class);

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> kafkaTemplate) {
        DeadLetterPublishingRecoverer dltRecoverer =
                new DeadLetterPublishingRecoverer(kafkaTemplate);

        ConsumerRecordRecoverer loggingRecoverer = (record, ex) -> {
            logger.error("Sending event to DLT: topic={}, partition={}, offset={}",
                    record.topic(), record.partition(), record.offset(), ex);

            dltRecoverer.accept(record, ex);
        };


        ExponentialBackOff backoff = new ExponentialBackOff();
        backoff.setInitialInterval(1000L);
        backoff.setMultiplier(2.0);
        backoff.setMaxAttempts(4);
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(loggingRecoverer, backoff);

        errorHandler.addNotRetryableExceptions(
                IllegalArgumentException.class,
                JacksonException.class
        );
        return errorHandler;
    }
}
