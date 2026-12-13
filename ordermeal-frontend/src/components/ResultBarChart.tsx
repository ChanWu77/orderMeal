import ReactECharts from "echarts-for-react";

interface Props {
    success: number;
    soldOut: number;
    error: number;
}

export default function ResultBarChart({ success, soldOut, error }: Props) {
    const option = {
        title: { text: '請求結果分佈', textStyle: { fontSize: 14 } },
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: 60, right: 20, top: 40, bottom: 30 },
        xAxis: { type: 'category', data: ['成功', '售罄', '錯誤'] },
        yAxis: { type: 'value' },
        series: [
            {
                type: 'bar',
                data: [
                    { value: success, itemStyle: { color: '#22c55e' } },
                    { value: soldOut, itemStyle: { color: '#eab308' } },
                    { value: error, itemStyle: { color: '#ef4444' } },
                ],
                barWidth: '50%',
            },
        ],
    };

    return <ReactECharts option={option} style={{ height: 260 }} notMerge lazyUpdate />;
}
