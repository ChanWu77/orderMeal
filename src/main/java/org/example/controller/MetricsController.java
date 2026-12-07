package org.example.controller;

import org.example.dto.MetricsSummary;
import org.example.service.MetricsService;
import org.example.service.StockService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/***
 * 效能指標彙總(供前端ECharts儀錶板消費)。Prometheus原始指標另見/actuator/prometheus
 */

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {
    private final MetricsService metricsService;
    private final StockService stockService;

    public MetricsController(MetricsService metricsService,StockService stockService){
        this.metricsService = metricsService;
        this.stockService = stockService;
    }

    @GetMapping("/summary")
    public MetricsSummary summary(){
        return metricsService.buildSummary(stockService.getAllStock());
    }

}
