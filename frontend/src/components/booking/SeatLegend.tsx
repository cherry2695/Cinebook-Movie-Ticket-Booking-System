import React from 'react';

export const SeatLegend: React.FC = () => {
  const items = [
    { label: 'Available', boxClass: 'bg-emerald-600 border-emerald-400' },
    { label: 'Selected', boxClass: 'bg-sky-500 border-sky-300' },
    { label: 'Locked', boxClass: 'bg-amber-400 border-amber-200' },
    { label: 'Booked', boxClass: 'bg-red-600 border-red-400' },
  ];

  return (
    <div className="flex flex-wrap items-center justify-center gap-6 py-3 px-4 rounded-xl bg-cinema-surface border border-cinema-border text-xs text-slate-200">
      {items.map((item) => (
        <div key={item.label} className="flex items-center gap-2">
          <span className={`w-4 h-4 rounded-t-md border ${item.boxClass} inline-block`} />
          <span className="font-semibold">{item.label}</span>
        </div>
      ))}
    </div>
  );
};
