import React from 'react';
import { SeatCategory, Show } from '../../types';

interface BookingSummaryProps {
  show: Show;
  selectedSeats: { seatId: number; seatCode: string; category: SeatCategory; price: number }[];
  foodTotal?: number;
  convenienceFee?: number;
  taxAmount?: number;
  discountAmount?: number;
  couponCode?: string | null;
  onRemoveSeat?: (seatId: number) => void;
  actionButton?: React.ReactNode;
}

export const BookingSummary: React.FC<BookingSummaryProps> = ({
  show,
  selectedSeats,
  foodTotal = 0,
  convenienceFee,
  taxAmount,
  discountAmount = 0,
  couponCode,
  onRemoveSeat,
  actionButton,
}) => {
  const ticketSubtotal = selectedSeats.reduce((acc, s) => acc + Number(s.price), 0);
  const fee = convenienceFee ?? selectedSeats.length * 30;
  const gst = taxAmount ?? Number((fee * 0.18).toFixed(2));
  const grandTotal = Math.max(0, ticketSubtotal + foodTotal + fee + gst - discountAmount);

  return (
    <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-6 space-y-5 sticky top-24">
      <div className="border-b border-cinema-border pb-4">
        <h3 className="text-lg font-bold text-white">{show.movieTitle}</h3>
        <p className="text-xs text-slate-400 mt-1">
          {show.theatreName} • {show.screenName}
        </p>
        <p className="text-xs text-slate-300 mt-1">
          {show.showDate} • {show.startTime.slice(0, 5)} • {show.format} ({show.language})
        </p>
      </div>

      <div>
        <div className="flex items-center justify-between text-xs text-slate-400 mb-2">
          <span>Selected Seats ({selectedSeats.length}/10)</span>
          <span>Rs. {ticketSubtotal.toFixed(2)}</span>
        </div>
        {selectedSeats.length === 0 ? (
          <p className="text-xs text-slate-500 italic">No seats selected yet.</p>
        ) : (
            <div className="flex flex-wrap gap-1.5">
            {selectedSeats.map((s) => (
              <span
                key={s.seatId}
                className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg bg-sky-500/15 border border-sky-400/40 text-xs font-semibold text-sky-300"
              >
                {s.seatCode} ({s.category})
                {onRemoveSeat && (
                  <button
                    type="button"
                    onClick={() => onRemoveSeat(s.seatId)}
                    className="hover:text-white ml-0.5"
                    aria-label={`Remove seat ${s.seatCode}`}
                  >
                    &times;
                  </button>
                )}
              </span>
            ))}
          </div>
        )}
      </div>

      <div className="space-y-2 pt-3 border-t border-cinema-border text-sm">
        <div className="flex justify-between text-slate-300">
          <span>Tickets ({selectedSeats.length})</span>
          <span>Rs. {ticketSubtotal.toFixed(2)}</span>
        </div>
        {foodTotal > 0 && (
          <div className="flex justify-between text-slate-300">
            <span>Food &amp; Beverages</span>
            <span>Rs. {foodTotal.toFixed(2)}</span>
          </div>
        )}
        <div className="flex justify-between text-slate-400 text-xs">
          <span>Convenience Fee</span>
          <span>Rs. {fee.toFixed(2)}</span>
        </div>
        <div className="flex justify-between text-slate-400 text-xs">
          <span>Taxes (GST 18% on fee)</span>
          <span>Rs. {gst.toFixed(2)}</span>
        </div>
        {discountAmount > 0 && (
          <div className="flex justify-between text-emerald-400 font-medium">
            <span>Discount {couponCode ? `(${couponCode})` : ''}</span>
            <span>- Rs. {discountAmount.toFixed(2)}</span>
          </div>
        )}
        <div className="flex justify-between text-base font-extrabold text-white pt-3 border-t border-cinema-border">
          <span>Total Payable</span>
          <span>Rs. {grandTotal.toFixed(2)}</span>
        </div>
      </div>

      {actionButton}
    </div>
  );
};
