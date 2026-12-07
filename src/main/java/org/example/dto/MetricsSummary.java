package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/***
 * 前端效能儀表板用的匯總指標
 */
@Data
@Builder
@AllArgsConstructor
public class MetricsSummary {

    //總請求數(成功+售罄+錯誤)
    private long totalRequests;
    private long successCount;
    private long soldOutCount;
    private long errorCount;

    //近期估算QPS
    private double qps;

    //延遲(毫秒)
    private double latencyP50Ms;
    private double latencyP95Ms;
    private double latencyP99Ms;
    private double latencyMaxMs;
    private double latencyMeanMs;

    //偵測到的超賣次數(理論上恆為0)
    private long oversellCount;

    //各菜色即時庫存(dishId -> 剩餘庫存)
    private Map<Long,Long> stockRemaining;

    //時間序列: QPS歷史 (供拆線圖)
    private List<TimePoint> qpsSeries;

    //時間序列: p95延遲歷史
    private List<TimePoint> latencyP95Series;

    @Data
    @Builder
    @AllArgsConstructor
    public static class TimePoint{
        private long timestamp;
        private double value;
    }

}
