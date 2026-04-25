package com.familyleague.notification.service;

public interface SchedulerService {
    void sendPreMatchReminders();
    void checkAndLockLeaguePredictions();
}
