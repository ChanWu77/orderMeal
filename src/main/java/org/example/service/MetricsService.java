package org.example.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.example.dto.MetricsSummary;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MetricsService {
    private final MeterRegistry meterRegistry;

    private Counter successCounter;
    private Counter soldOutCounter;
    private Counter errorCounter;
    private Counter oversellCounter;
    private Timer orderTimer;

    /***
     * 用於計算QPS的滑動視窗(紀錄每次成功/失敗請求的時間戳)
     */
    private final Deque<Long> requestTimestamps = new ArrayDeque<>();
    private static final long QPS_WINDOWS_MS = 1000;

    /***
     * 時間序列歷史(最多保留N點)
     */
    private static final int MAX_SERIES = 120;
    private final Deque<MetricsSummary.TimePoint> qpsSeries = new ArrayDeque<>();
    private final Deque<MetricsSummary.TimePoint> p95Series = new ArrayDeque<>();

    private final AtomicLong oversellCount = new AtomicLong(0);

    public MetricsService(MeterRegistry registry){this.meterRegistry = registry;}

    @PostConstruct
    void init() {
        this.successCounter = Counter.builder("order_requests_total").tag("result", "success")
                .description("訂餐成功次數").register(meterRegistry);
        this.soldOutCounter = Counter.builder("order_requests_total").tag("result", "sold_out")
                .description("訂餐售罄次數").register(meterRegistry);
        this.errorCounter = Counter.builder("order_requests_total").tag("result", "error")
                .description("訂餐錯誤次數").register(meterRegistry);
        this.oversellCounter = Counter.builder("order_oversell_total")
                .description("訂餐超賣次數").register(meterRegistry);
        this.orderTimer = Timer.builder("order_request_duration")
                .description("訂餐請求處理時間")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(meterRegistry);
    }

    public void recordSuccess(long nanos) {
        successCounter.increment();
        orderTimer.record(nanos, java.util.concurrent.TimeUnit.NANOSECONDS);
        markRequest();
    }

    public void recordSoldOut(long nanos){
        soldOutCounter.increment();
        orderTimer.record(nanos, java.util.concurrent.TimeUnit.NANOSECONDS);
        markRequest();
    }

    public void recordError(){errorCounter.increment();}

    public void recordOversell(){oversellCounter.increment(); oversellCount.incrementAndGet();}

    private synchronized void markRequest() {
        long now = System.currentTimeMillis();
        requestTimestamps.addLast(now);
        //清除視窗外的時間戳
        while (!requestTimestamps.isEmpty() && now - requestTimestamps.peekFirst() > QPS_WINDOWS_MS) {
            requestTimestamps.pollFirst();
        }
    }

    public synchronized double currentQps() {
        long now = System.currentTimeMillis();
        while(!requestTimestamps.isEmpty() && now - requestTimestamps.peekFirst() > QPS_WINDOWS_MS) {
            requestTimestamps.pollFirst();
        }
        return requestTimestamps.size();
    }

    /***
     * 由排程器定期呼叫,將當前QPS與P95延遲寫入時間序列
     */
    public synchronized void sampleSeries(){
        long now = System.currentTimeMillis();
        double qps = currentQps();
        double p95Ms = p95Ms();
        pushSeries(qpsSeries,new MetricsSummary.TimePoint(now,qps));
        pushSeries(p95Series,new MetricsSummary.TimePoint(now,p95Ms));
    }

    private void pushSeries(Deque<MetricsSummary.TimePoint> series, MetricsSummary.TimePoint point){
        series.addLast(point);
        while(series.size() > MAX_SERIES){
            series.pollFirst();
        }
    }

    private double p95Ms(){
        return percentileMs(0.95);
    }

    private double percentileMs(double percentile){
        io.micrometer.core.instrument.distribution.HistogramSnapshot snapshot = orderTimer.takeSnapshot();
        for(io.micrometer.core.instrument.distribution.ValueAtPercentile value : snapshot.percentileValues()){
            if(value.percentile() == percentile){
                return value.value() / 1_000_000.0; //轉換為毫秒
            }
        }
        return 0d;
    }

    public synchronized MetricsSummary buildSummary(Map<Long,Long> stockRemainingMap){
        io.micrometer.core.instrument.distribution.HistogramSnapshot snapshot = orderTimer.takeSnapshot();
        long success = (long) successCounter.count();
        long soldOut = (long) soldOutCounter.count();
        long error = (long) errorCounter.count();

        return MetricsSummary.builder()
                .totalRequests(success+soldOut+error)
                .successCount(success)
                .soldOutCount(soldOut)
                .errorCount(error)
                .qps(currentQps())
                .latencyP50Ms(percentileMs(0.5))
                .latencyP95Ms(percentileMs(0.95))
                .latencyP99Ms(percentileMs(0.99))
                .latencyMaxMs(snapshot.max(TimeUnit.MILLISECONDS))
                .latencyMeanMs(snapshot.mean(TimeUnit.MILLISECONDS))
                .oversellCount(oversellCount.get())
                .stockRemaining(stockRemainingMap)
                .qpsSeries(new ArrayList<>(qpsSeries))
                .latencyP95Series(new ArrayList<>(p95Series))
                .build();


    }




}
