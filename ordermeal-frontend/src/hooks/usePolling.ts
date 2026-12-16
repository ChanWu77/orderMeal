import {useEffect,useRef,useState} from 'react';

/**
 * 輪詢Hook:以固定間隔呼叫非同步函式，回傳最新資料
 */
export function usePolling<T>(
    fetcher:()=>Promise<T>,
    intervalMs:number,
    enabled=true,
):{data:T|null;error:string|null}{
    const[data,setData]=useState<T|null>(null);
    const[error,setError]=useState<string|null>(null);
    const savedFetcher=useRef(fetcher);
    savedFetcher.current=fetcher;

    useEffect(()=>{
        if(!enabled)return;
        let active=true;

    const tick = async()=>{
        try{
            const result=await savedFetcher.current();
            if(active){
                setData(result);
                setError(null);
            }
        }catch(e){
            if(active)setError(e instanceof Error?e.message:'載入失敗');
        }
    };
    tick();
    const id = setInterval(tick,intervalMs);
    return () => {
        active=false;
        clearInterval(id);
            };
    },[intervalMs,enabled]);

    return {data,error};
}