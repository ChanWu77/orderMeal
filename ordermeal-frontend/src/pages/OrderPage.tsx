import {useCallback, useState} from "react";
import MenuCard from "../components/MenuCard.tsx";
import {getMenu,placeOrder} from '../api/client';
import {usePolling} from '../hooks/usePolling';
import type {Dish} from '../types';

interface Toast{
    type:'success'|'error';
    text:string;
}

export default function OrderPage(){
    const{data:menu,error}=usePolling<Dish[]>(getMenu,2000);
    const[pendingId,setPendingId] = useState<number|null>(null);
    const[toast,setToast] = useState<Toast|null>(null);

    const handleOrder=useCallback(async(dish:Dish)=>{
        setPendingId(dish.id);
        const userId = `emp-${Math.floor(Math.random()*100000)}`;
        const result = await placeOrder({userId,dishId:String(dish.id),quantity:1 });
        if(result.ok&&result.data){
            setToast({
                type:'success',
                text:`訂購成功!訂單#${result.data.orderId}，剩餘庫存${result.data.remainingStock}`,
            });
        }else{
            setToast({
               type:"error",
               text:`訂購失敗:${result.errorMessage??result.errorCode??'未知錯誤'}`,
            });
        }
        setPendingId(null);
        setTimeout(()=>setToast(null),3000);

    },[]);

    return(
       <div>
           <div className="mb-6">
             <h2 className="text-2xl font-bold">今日菜單</h2>
             <p>點擊「立即訂餐」模擬員工下訂，庫存即時更新。</p>
           </div>
           {error&&(
              <div className="mb-4 rounded-lg bg-red-50 p-3 text-sm text-red-600">
                 無法載入菜單:{error}(請確認後端已啟動於8080)
              </div>
           )}

           <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
               {(menu??[]).map((dish)=>(
                 <MenuCard key={dish.id} dish={dish} onOrder={handleOrder} pending={pendingId===dish.id}/>
               ))}
           </div>

           {toast&&(
             <div
              className={`fixed bottom-6 right-6 rounded`}
             >
                 {toast.text}
             </div>
           )}
       </div>
    )
}
