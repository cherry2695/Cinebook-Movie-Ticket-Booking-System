import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { CheckCircle2, Ticket } from 'lucide-react';
import { bookingApi } from '../../api/bookingApi';
import { Booking } from '../../types';
import { TicketCard } from '../../components/booking/TicketCard';

export const TicketConfirmationPage: React.FC = () => {
  const { bookingId } = useParams<{ bookingId: string }>();
  const id = Number(bookingId);
  const [booking, setBooking] = useState<Booking | null>(null);

  useEffect(() => {
    if (!id) return;
    bookingApi.getBookingById(id).then(setBooking).catch(() => {});
  }, [id]);

  if (!booking) {
    return (
      <div className="max-w-3xl mx-auto px-4 py-12">
        <div className="h-80 rounded-3xl bg-cinema-surface animate-pulse" />
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-8">
      <div className="text-center space-y-2">
        <div className="w-14 h-14 rounded-full bg-emerald-500/20 border border-emerald-500/40 text-emerald-400 flex items-center justify-center mx-auto">
          <CheckCircle2 className="w-8 h-8" />
        </div>
        <h1 className="text-3xl font-extrabold text-white">Booking Confirmed!</h1>
        <p className="text-sm text-slate-400">
          Your seats are reserved and your QR e-ticket is ready below.
        </p>
      </div>

      <TicketCard booking={booking} />

      <div className="flex justify-center gap-4">
        <Link
          to="/my-bookings"
          className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-cinema-surface border border-cinema-border hover:border-slate-500 text-sm font-semibold text-white transition"
        >
          <Ticket className="w-4 h-4 text-cinema-red" /> View My Bookings
        </Link>
        <Link
          to="/movies"
          className="px-5 py-2.5 rounded-xl bg-cinema-elevated hover:bg-slate-700 text-sm font-semibold text-slate-200 transition"
        >
          Browse More Movies
        </Link>
      </div>
    </div>
  );
};
