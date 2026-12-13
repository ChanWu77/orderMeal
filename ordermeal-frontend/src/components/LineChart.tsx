import ReactECarts from "echarts-for-react";
import type {TimePoint} from "../types";

interface Props{
    title: string;
    series: TimePoint[];
    color: string;
    unit?: string;
}

function fmtTime(ts: number):string{
    const d = new Date(ts);
    return `${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}:
    ${String(d.getSeconds(),).padStart(2,'0')}`;
}

export default function LineChart({ title, series, color, unit }: Props) {
    const option = {
        title: { text: title, textStyle: { fontSize: 14 } },
        tooltip: { trigger: 'axis' },
        grid: { left: 50, right: 20, top: 40, bottom: 30 },
        xAxis: {
            type: 'category',
            data: series.map((p) => fmtTime(p.timestamp)),
            axisLabel: { fontSize: 10 },
        },
        yAxis: {
            type: 'value',
            axisLabel: { formatter: `{value}${unit ?? ''}` },
        },
        series: [
            {
                data: series.map((p) => Number(p.value.toFixed(2))),
                type: 'line',
                smooth: true,
                showSymbol: false,
                lineStyle: { color },
                areaStyle: { color, opacity: 0.1 },
            },
        ],
    };

    return (
        <ReactECarts
            option={option}
            style={{ height: 260 }}
            notMerge={false}
            lazyUpdate
        />
    );
}
