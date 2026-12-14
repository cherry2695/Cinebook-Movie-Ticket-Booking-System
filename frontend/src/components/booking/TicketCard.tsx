import React from 'react';
import { Clapperboard, Download, Calendar, Clock, MapPin, Ticket } from 'lucide-react';
import { Booking } from '../../types';
import { ImageWithFallback } from '../common/ImageWithFallback';
import { bookingApi } from '../../api/bookingApi';
import toast from 'react-hot-toast';

export const TicketCard: React.FC<{ booking: Booking }> = ({ booking }) => {
  const handleDownload = async () => {
    try {
      await bookingApi.downloadTicketPdf(booking.id, booking.bookingReference);
      toast.success('Ticket PDF downloaded');
    } catch {
      toast.error('Failed to download PDF ticket');
    }
  };

  return (
    <div className="rounded-3xl bg-cinema-surface border border-cinema-border overflow-hidden shadow-2xl max-w-3xl mx-auto">
      {/* Top CineBook Header */}
      <div className="bg-gradient-to-r from-[#0B0E14] via-[#1B2232] to-cinema-red/40 px-6 py-4 border-b border-cinema-border flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-2.5">
          <div className="w-8 h-8 rounded-lg bg-cinema-red flex items-center justify-center">
            <Clapperboard className="w-4 h-4 text-white" />
          </div>
          <div>
            <span className="font-extrabold text-white tracking-tight">
              Cine<span className="text-cinema-red">Book</span>
            </span>
            <p className="text-[11px] text-slate-400">Digital M-Ticket</p>
          </div>
        </div>
        <div className="text-right">
          <span className="text-[10px] uppercase tracking-wider text-slate-400 block">
            Booking Reference
          </span>
          <span className="font-mono text-sm font-extrabold text-white">
            {booking.bookingReference}
          </span>
        </div>
      </div>

      {/* Ticket Body */}
      <div className="p-6 grid grid-cols-1 md:grid-cols-3 gap-6 items-center">
        <div className="md:col-span-2 flex flex-col sm:flex-row gap-5">
          <div className="w-28 h-40 rounded-xl overflow-hidden border border-cinema-border shrink-0">
            <ImageWithFallback
              src={booking.moviePosterUrl}
              alt={booking.movieTitle}
              className="w-full h-full object-cover"
            />
          </div>
          <div className="space-y-2.5 flex-1">
            <div className="flex flex-wrap items-center gap-2">
              <span
                className={`px-2.5 py-0.5 rounded-full text-[11px] font-bold ${
                  booking.status === 'CONFIRMED'
                    ? 'bg-emerald-500/20 text-emerald-300 border border-emerald-500/30'
                    : booking.status === 'CANCELLED'
                    ? 'bg-rose-500/20 text-rose-300 border border-rose-500/30'
                    : 'bg-amber-500/20 text-amber-300 border border-amber-500/30'
                }`}
              >
                {booking.status}
              </span>
              <span className="px-2 py-0.5 rounded bg-white/10 text-[11px] font-semibold text-slate-200">
                {booking.showFormat} • {booking.movieLanguage}
              </span>
            </div>

            <h2 className="text-xl font-extrabold text-white">{booking.movieTitle}</h2>

            <div className="text-xs text-slate-300 space-y-1.5">
              <p className="flex items-center gap-1.5">
                <MapPin className="w-3.5 h-3.5 text-cinema-red shrink-0" />
                <span>
                  {booking.theatreName}, {booking.cityName} ({booking.screenName})
                </span>
              </p>
              <p className="flex items-center gap-4">
                <span className="flex items-center gap-1.5">
                  <Calendar className="w-3.5 h-3.5 text-cinema-red" />
                  {booking.showDate}
                </span>
                <span className="flex items-center gap-1.5">
                  <Clock className="w-3.5 h-3.5 text-cinema-red" />
                  {booking.startTime.slice(0, 5)}
                </span>
              </p>
              <p className="flex items-center gap-1.5">
                <Ticket className="w-3.5 h-3.5 text-cinema-red" />
                <span className="font-semibold text-white">
                  Seats: {booking.seats.map((s) => s.seatCode).join(', ')}
                </span>
              </p>
            </div>

            <div className="pt-2 border-t border-cinema-border flex items-center justify-between text-sm">
              <span className="text-slate-400">Total Paid</span>
              <span className="font-extrabold text-white">
                Rs. {Number(booking.totalAmount).toFixed(2)}
              </span>
            </div>
          </div>
        </div>

        {/* QR Code Box */}
        <div className="flex flex-col items-center justify-center p-4 rounded-2xl bg-white text-slate-900">
          {booking.qrCodeBase64 ? (
            <img
              src={booking.qrCodeBase64}
              alt={`Ticket QR ${booking.bookingReference}`}
              className="w-40 h-40 object-contain"
            />
          ) : (
            <img
              src={`/api/bookings/${booking.id}/qr`}
              alt={`Ticket QR ${booking.bookingReference}`}
              className="w-40 h-40 object-contain"
            />
          )}
          <span className="text-[10px] font-bold tracking-wider uppercase text-slate-600 mt-1">
            Scan at Theatre Entry
          </span>
        </div>
      </div>

      {/* Footer Actions */}
      <div className="px-6 py-4 bg-cinema-elevated/60 border-t border-cinema-border flex flex-wrap items-center justify-between gap-3">
        <p className="text-xs text-slate-400">
          Show this QR code at the cinema entrance. Arrive 15 minutes before showtime.
        </p>
        <button
          type="button"
          onClick={handleDownload}
          className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-cinema-red hover:bg-cinema-red-hover text-xs font-bold text-white transition"
        >
          <Download className="w-4 h-4" />
          Download PDF Ticket
        </button>
      </div>
    </div>
  );
};
