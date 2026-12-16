/* 型別定義: 對應後端DTO */

export interface Dish{
    id:number;
    name:string;
    description:string;
    price:number;
    totalStock:number;
    availableStock:number;
}

export interface PlaceOrderRequest{
    userId:string;
    dishId:string;
    quantity:number;
}

export interface PlaceOrderResponse{
    orderId:number;
    status:string;
    remainingStock: number;
}

export interface VerifyResponse{
    dishId: number;
    dishName: string;
    initialStock: number;
    availableStock: number;
    successfulQuantity: number;
    oversell: boolean;
    message: string;
}

export interface TimePoint{
    timestamp: number;
    value: number;
}

export interface MetricsSummary{
    totalRequests: number;
    successCount: number;
    soldOutCount: number;
    errorCount: number;
    qps: number;
    latencyP50Ms: number;
    latencyP95Ms: number;
    latencyP99Ms: number;
    latencyMaxMs: number;
    latencyMeanMs: number;
    oversellCount: number;
    stockRemaining: Record<string,number>;
    qpsSeries: TimePoint[];
    latencyP95Series: TimePoint[];
}