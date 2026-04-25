package com.familyleague.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Prediction prediction = new Prediction();
    private Scheduler scheduler = new Scheduler();
    private Pagination pagination = new Pagination();

    @Data
    public static class Jwt {
        private String secret;
        private long expirationMs;
    }

    @Data
    public static class Prediction {
        private int matchLockOffsetMinutes = 60;
        private int leagueLockOffsetMinutes = 240;
    }

    @Data
    public static class Scheduler {
        private String preMatchReminderCron;
        private String leagueLockCheckCron;
        private String resultReminderCron;
    }

    @Data
    public static class Pagination {
        private int defaultPageSize = 10;
        private int maxPageSize = 50;
    }
}
