import React from 'react';
import { Show } from '../../types';

export const ShowtimeCard: React.FC<{ show: Show; onSelect: (show: Show) => void }> = ({
  show,
  onSelect,
}) => {
  const formatTime = (t: string) => {
    const [hStr, mStr] = t.split(':');
    const h = Number(hStr);
    const suffix = h >= 12 ? 'PM' : 'AM';
    const hour12 = h % 12 || 12;
    return `${hour12}:${mStr} ${suffix}`;
  };

  const soldOut = show.availableSeats <= 0;
  const lowSeats = show.availableSeats > 0 && show.availableSeats <= 20;

  return (
    <button
      onClick={() => !soldOut && onSelect(show)}
      disabled={soldOut}
      className={`group px-4 py-2.5 rounded-xl border text-left transition min-w-[130px] ${
        soldOut
          ? 'bg-cinema-elevated/40 border-cinema-border/50 opacity-50 cursor-not-allowed'
          : 'bg-cinema-elevated border-cinema-border hover:border-emerald-400 hover:bg-emerald-500/10'
      }`}
    >
      <div className="flex items-center justify-between gap-2">
        <span className="text-sm font-bold text-emerald-400 group-hover:text-emerald-300">
          {formatTime(show.startTime)}
        </span>
        <span className="px-1.5 py-0.5 rounded bg-white/10 text-[10px] font-bold text-slate-200">
          {show.format}
        </span>
      </div>
      <div className="text-[11px] text-slate-400 mt-1 flex items-center justify-between gap-2">
        <span>Rs. {Number(show.startingPrice).toFixed(0)}+</span>
        <span className={lowSeats ? 'text-amber-400 font-semibold' : 'text-slate-400'}>
          {soldOut ? 'Full' : `${show.availableSeats} left`}
        </span>
      </div>
    </button>
  );
};
