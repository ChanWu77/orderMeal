import type{Dish} from "../types";

interface Props{
    dish: Dish;
    onOrder:(dish: Dish)=>void;
    pending:boolean;
}

export default function MenuCard({ dish, onOrder, pending }: Props) {
    const soldOut = dish.availableStock <= 0;
    const ratio = dish.totalStock > 0 ? dish.availableStock / dish.totalStock : 0;
    const barColor =
        ratio > 0.5 ? 'bg-green-500' : ratio > 0.2 ? 'bg-yellow-500' : 'bg-red-500';

    return (
        <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm flex flex-col">
            <div className="flex items-start justify-between">
                <h3 className="text-lg font-semibold">{dish.name}</h3>
                <span className="text-brand font-bold">${dish.price}</span>
            </div>
            <p className="mt-1 text-sm text-slate-500 flex-1">{dish.description}</p>

            <div className="mt-4">
                <div className="flex justify-between text-xs text-slate-500 mb-1">
                    <span>剩餘庫存</span>
                    <span>
            {dish.availableStock}/{dish.totalStock}
          </span>
                </div>
                <div className="h-2 w-full rounded-full bg-slate-100 overflow-hidden">
                    <div
                        className={`h-full ${barColor} transition-all`}
                        style={{ width: `${Math.max(0, ratio * 100)}%` }}
                    />
                </div>
            </div>

            <button
                disabled={soldOut || pending}
                onClick={() => onOrder(dish)}
                className={`mt-4 rounded-lg px-4 py-2 text-sm font-medium text-white transition ${
                    soldOut
                        ? 'bg-slate-300 cursor-not-allowed'
                        : 'bg-brand hover:bg-brand-dark'
                }`}
            >
                {soldOut ? '已售罄' : pending ? '訂購中...' : '立即訂餐'}
            </button>
        </div>
    );
}
