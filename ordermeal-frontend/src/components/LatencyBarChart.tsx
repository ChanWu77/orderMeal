import ReactECarts from 'echarts-for-react';

interface Props{
    p50:number;
    p95:number;
    p99:number;
}

export default function LatencyBarChart({p50,p95,p99}:Props){
    const option = {
        title:{text:'延遲分佈(ms)',textStyle:{fontSize:14}},
        tooltip:{trigger:'axis',axisPointer:{type:'shadow'}},
        grid:{left:60,right:20,top:40,bottom:30},
        xAxis:{type:'category',data:['P50','P95','P99']},
        yAxis:{type:'value',axisLabel:{formatter:'{value}ms'}},
        series:[
            {
                type:'bar',
                data:[
                    {value:Number(p50.toFixed(2)),itemStyle:{color:'#3b82f6'}},
                    {value:Number(p95.toFixed(2)),itemStyle:{color:'#8b5cf6'}},
                    {value:Number(p99.toFixed(2)),itemStyle:{color:'#ec4899'}},
                ]
            }
        ],
    };
    return <ReactECarts option={option} style={{height:260}} notMerge lazyUpdate/>;
}