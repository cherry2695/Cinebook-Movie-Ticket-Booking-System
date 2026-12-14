import React from 'react';
import { MapPin, Monitor, Sparkles } from 'lucide-react';
import { Theatre } from '../../types';

export const TheatreCard: React.FC<{ theatre: Theatre; onSelect?: () => void }> = ({
  theatre,
  onSelect,
}) => {
  return (
    <div
      onClick={onSelect}
      className={`rounded-2xl bg-cinema-surface border border-cinema-border p-5 hover:border-slate-500 transition ${
        onSelect ? 'cursor-pointer' : ''
      }`}
    >
      <div className="flex items-start justify-between gap-3">
        <div>
          <h3 className="text-base font-bold text-white">{theatre.name}</h3>
          <p className="text-xs text-slate-400 mt-1 flex items-start gap-1.5">
            <MapPin className="w-3.5 h-3.5 text-cinema-red shrink-0 mt-0.5" />
            <span>{theatre.address}</span>
          </p>
        </div>
        <span className="px-2.5 py-1 rounded-lg bg-cinema-elevated border border-cinema-border text-xs font-semibold text-slate-200 flex items-center gap-1 shrink-0">
          <Monitor className="w-3.5 h-3.5 text-cinema-red" />
          {theatre.totalScreens} Screens
        </span>
      </div>

      <div className="mt-4 flex flex-wrap gap-2">
        {theatre.facilities.split(',').map((fac) => (
          <span
            key={fac.trim()}
            className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-white/5 border border-white/10 text-[11px] text-slate-300"
          >
            <Sparkles className="w-3 h-3 text-amber-400" />
            {fac.trim()}
          </span>
        ))}
      </div>
    </div>
  );
};
