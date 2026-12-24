import axios from 'axios';
import type{
    Dish,
    MetricsSummary,
    PlaceOrderRequest,
    PlaceOrderResponse,
    VerifyResponse,
} from '../types';


//開發模式:baseURL為'/'，走Vite proxy(/api->localhost:8080)
//正式部屬:設定VITE_API_BASE_URL指向後端公開網址(例: https://ordermeal-backend.onrender.com)
const http = axios.create({
    // 線上環境會讀取 VITE_API_BASE_URL；本地開發沒設定時則為空字串，繼續走 vite.config.ts 的 proxy
    baseURL: import.meta.env.VITE_API_BASE_URL || '',
});

export default http;

export async function getMenu():Promise<Dish[]>{
    const res=await http.get<Dish[]>('/api/menu')    ;
    return res.data;
}

export async function getDish(id:number):Promise<Dish> {
    const res = await http.get<Dish>(`/api/dishes/${id}`);
    return res.data;
}

export interface PlaceOrderResult{
    ok:boolean;
    data?:PlaceOrderResponse;
    errorCode?:string;
    errorMessage?:string;
}

export async function placeOrder(req:PlaceOrderRequest):Promise<PlaceOrderResult>{
    try{
        const res = await http.post<PlaceOrderResponse>('/api/orders',req);
        return {ok:true,data:res.data};
    }catch(e:unknown){
        if(axios.isAxiosError(e)&&e.response?.data){
            const body = e.response.data as {code?:string;message?:string}
            return {ok:false,errorCode:body.code,errorMessage:body.message};
        }
        return {ok:false,errorCode:'NETWORK_ERROR',errorMessage:'連線失敗'};
    }
}

export async function resetStock(dishId:number,stock:number):Promise<Dish>{
    const res = await http.post<Dish>('/api/admin/reset',{dishId,stock});
    return res.data;
}

export async function verify(dishId:number):Promise<VerifyResponse>{
    const res = await http.get<VerifyResponse>('/api/admin/verify',{params:{dishId}});
    return res.data;
}

export async function getMetricsSummary():Promise<MetricsSummary>{
    const res = await http.get<MetricsSummary>('/api/metrics/summary');
    return res.data;
}












