package com.workforce.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.workforce.service.SchedulingService;

@Component
public class SchedulingJob {

    private static final Logger logger =
            LoggerFactory.getLogger(SchedulingJob.class);

    @Autowired
    SchedulingService schedulingService;

    @Scheduled(cron = "${scheduler.cron}")
    public void autoScheduleShifts() {

        logger.info("Cron job started: Auto scheduling shifts");

        try {
            schedulingService.scheduleShifts();
            logger.info("Cron job completed: Shifts scheduled successfully");

        } catch (Exception e) {
            logger.error("Error occurred during cron-based shift scheduling", e);
        }
    }
}
