interface Props {
    label: string;
    value: string | number;
    sub?: string;
    tone?: 'default' | 'success' | 'warn' | 'danger';
}

const toneClass: Record<NonNullable<Props['tone']>, string> = {
    default: 'text-slate-900',
    success: 'text-emerald-600',
    warn: 'text-amber-500',
    danger: 'text-rose-600',
};

export default function StatCard({ label, value, sub, tone = 'default' }: Props) {
    return (
        <div className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
            <div className="text-xs font-medium text-slate-500">{label}</div>
            <div className={`mt-1 text-2xl font-bold ${toneClass[tone]}`}>{value}</div>
            {sub && <div className="mt-1 text-xs text-slate-400">{sub}</div>}
        </div>
    );
}
