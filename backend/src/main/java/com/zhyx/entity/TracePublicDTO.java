package com.zhyx.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TracePublicDTO {
    // Fish archive basic info
    private String fishId;
    private String batchId;
    private String boxId;
    private String size;
    private String status;
    private LocalDateTime inTime;
    private LocalDateTime outTime;
    private long farmingDays;

    // Real data from the same box (not per-fish)
    private List<WaterQualityEvent> waterQualityRecords;
    private List<FeedEvent> feedRecords;

    @Data
    public static class WaterQualityEvent {
        private LocalDateTime time;
        private Double oxygen;
        private Double temp;
        private Double ph;
    }

    @Data
    public static class FeedEvent {
        private LocalDateTime time;
        private Double feedNum;
        private Double suggestNum;
    }
}
