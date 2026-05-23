package com.travy.SpringRestAPI.Config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String LOAN_APPROVAL_QUEUE = "loan.approval.queue";
    public static final String PAYMENT_CONFIRMATION_QUEUE = "payment.confirmation.queue";

    @Bean
    public Queue loanApprovalQueue() {
        return new Queue(LOAN_APPROVAL_QUEUE, true);
    }

    @Bean
    public Queue paymentConfirmationQueue() {
        return new Queue(PAYMENT_CONFIRMATION_QUEUE, true);
    }
}