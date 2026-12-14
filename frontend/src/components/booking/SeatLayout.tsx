import React, { useMemo } from 'react';
import { SeatCategory, ShowSeat } from '../../types';

interface SeatLayoutProps {
  seats: ShowSeat[];
  selectedSeatIds: number[];
  onToggleSeat: (seat: ShowSeat) => void;
}

export const SeatLayout: React.FC<SeatLayoutProps> = ({
  seats,
  selectedSeatIds,
  onToggleSeat,
}) => {
  const groupedByCategory = useMemo(() => {
    const categories: SeatCategory[] = ['PREMIUM', 'GOLD', 'SILVER'];
    return categories
      .map((cat) => {
        const catSeats = seats.filter((s) => s.category === cat);
        if (catSeats.length === 0) return null;

        const rowsMap = new Map<string, ShowSeat[]>();
        for (const seat of catSeats) {
          const list = rowsMap.get(seat.rowLabel) || [];
          list.push(seat);
          rowsMap.set(seat.rowLabel, list);
        }

        const rows = Array.from(rowsMap.entries()).map(([rowLabel, rowSeats]) => ({
          rowLabel,
          seats: rowSeats.sort((a, b) => a.colIndex - b.colIndex),
        }));

        return {
          category: cat,
          price: catSeats[0].price,
          rows,
        };
      })
      .filter(Boolean) as {
      category: SeatCategory;
      price: number;
      rows: { rowLabel: string; seats: ShowSeat[] }[];
    }[];
  }, [seats]);

  const getSeatButtonStyle = (seat: ShowSeat, isSelected: boolean) => {
    if (isSelected) {
      return 'bg-emerald-500 border-emerald-300 text-white shadow-md shadow-emerald-500/30 scale-105';
    }
    if (seat.status === 'BOOKED') {
      return 'bg-red-600/85 border-red-400/70 text-white/70 cursor-not-allowed';
    }
    if (seat.status === 'LOCKED') {
      return 'bg-orange-500/85 border-orange-300/70 text-white cursor-not-allowed';
    }
    return 'bg-slate-600/80 border-slate-400/60 text-slate-100 hover:bg-slate-500 hover:border-white cursor-pointer';
  };

  return (
    <div className="space-y-8 overflow-x-auto pb-4">
      <div className="min-w-[640px] max-w-4xl mx-auto space-y-6">
        {groupedByCategory.map((group) => (
          <div key={group.category} className="space-y-2.5">
            <div className="flex items-center justify-between border-b border-cinema-border pb-1.5 px-2">
              <span className="text-xs font-bold tracking-widest uppercase text-slate-300">
                {group.category} TIER
              </span>
              <span className="text-xs font-semibold text-amber-400">
                Rs. {Number(group.price).toFixed(0)}
              </span>
            </div>

            <div className="space-y-2">
              {group.rows.map((row) => (
                <div key={row.rowLabel} className="flex items-center justify-center gap-3">
                  <span className="w-6 text-right text-xs font-bold text-slate-400 select-none">
                    {row.rowLabel}
                  </span>
                  <div className="flex items-center gap-1.5">
                    {row.seats.map((seat) => {
                      const isSelected = selectedSeatIds.includes(seat.seatId);
                      const isUnavailable =
                        seat.status === 'BOOKED' || (seat.status === 'LOCKED' && !isSelected);
                      return (
                        <React.Fragment key={seat.showSeatId}>
                          <button
                            type="button"
                            disabled={isUnavailable}
                            onClick={() => onToggleSeat(seat)}
                            title={`${seat.seatCode} • ${seat.category} • Rs. ${seat.price} (${seat.status})`}
                            className={`w-8 h-8 rounded-t-lg border text-[11px] font-bold transition-all flex items-center justify-center ${getSeatButtonStyle(
                              seat,
                              isSelected
                            )}`}
                          >
                            {seat.seatNumber}
                          </button>
                          {seat.aisleAfter && <div className="w-6" aria-hidden="true" />}
                        </React.Fragment>
                      );
                    })}
                  </div>
                  <span className="w-6 text-left text-xs font-bold text-slate-400 select-none">
                    {row.rowLabel}
                  </span>
                </div>
              ))}
            </div>
          </div>
        ))}

        {/* Screen Indicator at front of auditorium */}
        <div className="pt-8 flex flex-col items-center">
          <div className="w-3/4 h-3 rounded-t-full bg-gradient-to-r from-transparent via-sky-400/70 to-transparent shadow-[0_-8px_24px_rgba(56,189,248,0.45)]" />
          <p className="text-[11px] font-semibold tracking-[0.35em] text-slate-400 uppercase mt-2">
            All Eyes This Way Please — Cinema Screen
          </p>
        </div>
      </div>
    </div>
  );
};
