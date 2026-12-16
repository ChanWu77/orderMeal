import { useState } from 'react';
import StatCard from '../components/StatCard';
import LineChart from '../components/LineChart';
import ResultBarChart from '../components/ResultBarChart';
import LatencyBarChart from '../components/LatencyBarChart';
import { getMetricsSummary, resetStock, verify } from '../api/client';
import { usePolling } from '../hooks/usePolling';
import type { MetricsSummary, VerifyResponse } from '../types';

const SCENARIOS =[50,200,500,1000];

export default function DashboardPage() {
    const { data, error } = usePolling<MetricsSummary>(getMetricsSummary, 1000);
    const [verifyResult, setVerifyResult] = useState<VerifyResponse | null>(null);
    const [busy, setBusy] = useState(false);

    const handleReset = async (stock: number) => {
        setBusy(true);
        try {
            // 重新設定 dishId=1 的庫存，對應壓測情境
            await resetStock(1, stock);
            setVerifyResult(null);
        } finally {
            setBusy(false);
        }
    };

    const handleVerify = async () => {
        setBusy(true);
        try {
            setVerifyResult(await verify(1));
        } finally {
            setBusy(false);
        }
    };

    return (
        <div>
            <div className="mb-6 flex items-center justify-between">
                <div>
                    <h2 className="text-2xl font-bold">效能驗證儀表板</h2>
                    <p className="text-sm text-slate-500">每秒輪詢後端指標，驗證高併發下的穩定性與防超賣</p>
                </div>
            </div>

            {error && (
                <div className="mb-4 rounded-lg bg-red-50 p-3 text-sm text-red-700">
                    無法載入指標: {error}
                </div>
            )}

            {/* 壓測準備工具列 */}
            <div className="mb-6 rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
                <div className="text-sm font-medium text-slate-600 mb-2">壓測準備 (針對排骨便當 dishId=1)</div>
                <div className="flex flex-wrap gap-2">
                    {SCENARIOS.map((s) => (
                        <button
                            key={s}
                            disabled={busy}
                            onClick={() => handleReset(s)}
                            className="rounded-lg bg-slate-100 px-3 py-1.5 text-sm hover:bg-slate-200 disabled:opacity-50"
                        >
                            重設庫存={s}
                        </button>
                    ))}
                    <button
                        disabled={busy}
                        onClick={handleVerify}
                        className="rounded-lg bg-brand px-3 py-1.5 text-sm text-white hover:bg-brand-dark disabled:opacity-50"
                    >
                        驗證是否超賣
                    </button>
                </div>

                {verifyResult && (
                    <div
                        className={`mt-3 rounded-lg p-3 text-sm ${
                            verifyResult.oversell ? 'bg-red-50 text-red-700' : 'bg-green-50 text-green-700'
                        }`}
                    >
                        {verifyResult.oversell ? '!' : '✓'} 初始庫存 {verifyResult.initialStock} / 成功訂單量{' '}
                        {verifyResult.successfulQuantity} / 剩餘 {verifyResult.availableStock} (
                        {verifyResult.oversell ? '偵測到超賣' : '無超賣'})
                    </div>
                )}
            </div>

            {/* 關鍵指標卡片 */}
            <div className="grid grid-cols-2 gap-4 lg:grid-cols-4 mb-6">
                <StatCard label="即時QPS" value={data ? data.qps.toFixed(0) : '-'} />
                <StatCard
                    label="P95延遲"
                    value={data ? `${data.latencyP95Ms.toFixed(1)}ms` : '-'}
                    sub={data ? `P99 ${data.latencyP99Ms.toFixed(1)}ms` : undefined}
                />
                <StatCard
                    label="成功/售罄"
                    value={data ? `${data.successCount}/${data.soldOutCount}` : '-'}
                    sub={data ? `錯誤 ${data.errorCount}` : undefined}
                    tone="success"
                />
                <StatCard
                    label="超賣次數"
                    value={data ? data.oversellCount : '-'}
                    tone={data && data.oversellCount > 0 ? 'danger' : 'success'}
                    sub={data && data.oversellCount > 0 ? '偵測到超賣!' : '防超賣正常'}
                />
            </div>

            {/* 圖表 */}
            <div className="mb-6 grid grid-cols-1 gap-4 lg:grid-cols-2">
                <div className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
                    <LineChart title="QPS(每秒請求數)" series={data?.qpsSeries ?? []} color="#f97316" />
                </div>
                <div className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
                    <LineChart
                        title="P95延遲趨勢"
                        series={data?.latencyP95Series ?? []}
                        color="#8b5cf6"
                        unit="ms"
                    />
                </div>
                <div className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
                    <ResultBarChart
                        success={data?.successCount ?? 0}
                        soldOut={data?.soldOutCount ?? 0}
                        error={data?.errorCount ?? 0}
                    />
                </div>
                <div className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
                    <LatencyBarChart
                        p50={data?.latencyP50Ms ?? 0}
                        p95={data?.latencyP95Ms ?? 0}
                        p99={data?.latencyP99Ms ?? 0}
                    />
                </div>
            </div>

            {/* 即時庫存 */}
            <div className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
                <div className="mb-3 text-sm font-medium text-slate-600">即時庫存</div>
                <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
                    {data &&
                        Object.entries(data.stockRemaining).map(([dishId, stock]) => (
                            <div key={dishId} className="rounded-lg bg-slate-50 p-3 text-center">
                                <div className="text-xs text-slate-500">菜色#{dishId}</div>
                                <div className="text-xl font-bold">{stock}</div>
                            </div>
                        ))}
                </div>
            </div>
        </div>
    );
}
