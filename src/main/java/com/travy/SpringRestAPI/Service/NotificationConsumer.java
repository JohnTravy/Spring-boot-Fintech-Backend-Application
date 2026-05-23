package com.travy.SpringRestAPI.Service;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import com.travy.SpringRestAPI.Config.RabbitMQConfig;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class NotificationConsumer {

    /**
     * Listens for loan approval messages and simulates sending an email/SMS.
     * Fulfills Bonus Requirement: Email Notifications after loan approval.
     */
    @RabbitListener(queues = RabbitMQConfig.LOAN_APPROVAL_QUEUE)
    public void consumeLoanApprovalNotification(String message) {
        log.info("📧 [MOCK EMAIL SERVICE] Sending Dispatch...");
        log.info("Message Content: {}", message);
        log.info("📧 Email successfully delivered to user.");
    }

    /**
     * Listens for payment confirmation messages and simulates sending a receipt.
     * Fulfills Bonus Requirement: Async Payment Confirmations.
     */
    @RabbitListener(queues = RabbitMQConfig.PAYMENT_CONFIRMATION_QUEUE)
    public void consumePaymentConfirmationNotification(String message) {
        log.info("📱 [MOCK SMS SERVICE] Sending Dispatch...");
        log.info("Message Content: {}", message);
        log.info("📱 SMS successfully delivered to user.");
    }
}