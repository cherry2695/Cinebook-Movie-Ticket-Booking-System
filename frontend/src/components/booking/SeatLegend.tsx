import React from 'react';

export const SeatLegend: React.FC = () => {
  const items = [
    { label: 'Available', boxClass: 'bg-slate-600 border-slate-400' },
    { label: 'Selected', boxClass: 'bg-emerald-500 border-emerald-300' },
    { label: 'Locked', boxClass: 'bg-orange-500 border-orange-300' },
    { label: 'Booked', boxClass: 'bg-red-600 border-red-400' },
  ];

  return (
    <div className="flex flex-wrap items-center justify-center gap-5 py-3 px-4 rounded-xl bg-cinema-surface border border-cinema-border text-xs text-slate-300">
      {items.map((item) => (
        <div key={item.label} className="flex items-center gap-2">
          <span className={`w-4 h-4 rounded-t-md border ${item.boxClass} inline-block`} />
          <span className="font-medium">{item.label}</span>
        </div>
      ))}
    </div>
  );
};
