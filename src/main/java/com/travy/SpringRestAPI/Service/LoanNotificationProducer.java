package com.travy.SpringRestAPI.Service;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.travy.SpringRestAPI.Config.RabbitMQConfig;

@Service
public class LoanNotificationProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendLoanApprovalNotification(String userId, String loanId) {
        String message = String.format("Loan Approved! Loan ID: %s for User: %s", loanId, userId);
        rabbitTemplate.convertAndSend(RabbitMQConfig.LOAN_APPROVAL_QUEUE, message);
    }

    public void sendRepaymentNotification(String userId, String loanId) {
    String message = String.format("Repayment Successful! Loan ID: %s for User: %s", loanId, userId);
    rabbitTemplate.convertAndSend(RabbitMQConfig.LOAN_APPROVAL_QUEUE, message);
}
}