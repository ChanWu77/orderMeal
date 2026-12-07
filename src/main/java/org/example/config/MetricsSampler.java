package org.example.config;

import org.example.service.MetricsService;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/***
 * 定期取樣QPS與P95延遲，寫入時間序列供前端折線圖使用
 */

@Component
@EnableScheduling
public class MetricsSampler {

    private final MetricsService metricsService;

    public MetricsSampler(MetricsService metricsService){
        this.metricsService = metricsService;
    }

    @Scheduled(fixedRate = 1000)
    public void sample(){
        metricsService.sampleSeries();
    }
}
