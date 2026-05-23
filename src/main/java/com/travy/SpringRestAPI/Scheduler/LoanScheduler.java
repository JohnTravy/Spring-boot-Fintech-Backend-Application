package com.travy.SpringRestAPI.Scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.travy.SpringRestAPI.Service.LoanService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class LoanScheduler {

    @Autowired
    private LoanService loanService;

    /**
     * Executes automatically every day at midnight (00:00:00) server time.
     * Evaluates all active disbursed loans to mark overdues and send upcoming reminders.
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void executeDailyLoanChecks() {
        log.info("CRON_SCHEDULER: Starting daily automated loan evaluation cycle...");
        try {
            loanService.processAutomatedSystemChecks();
            log.info("CRON_SCHEDULER: Daily loan evaluation cycle completed successfully.");
        } catch (Exception e) {
            log.error("CRON_SCHEDULER_ERROR: Failed to complete daily loan checks.", e);
        }
    }

    /* *  TESTING TIP: 
     * If you want to see the scheduler run immediately while testing, 
     * comment out the @Scheduled(cron = ...) above and uncomment the line below 
     * to execute the job every 60 seconds.
     */
    // @Scheduled(fixedRate = 60000)
}