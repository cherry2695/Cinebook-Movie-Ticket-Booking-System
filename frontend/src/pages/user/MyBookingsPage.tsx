import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Calendar, Clock, Download, Eye, MapPin, XCircle } from 'lucide-react';
import { bookingApi } from '../../api/bookingApi';
import { extractApiErrorMessage } from '../../api/axiosClient';
import { Booking } from '../../types';
import { ImageWithFallback } from '../../components/common/ImageWithFallback';
import { LoadingSkeleton } from '../../components/common/LoadingSkeleton';
import { EmptyState } from '../../components/common/EmptyState';
import toast from 'react-hot-toast';

type Tab = 'UPCOMING' | 'COMPLETED' | 'CANCELLED' | 'ALL';

export const MyBookingsPage: React.FC = () => {
  const [bookings, setBookings] = useState<Booking[]>([]);
  const [tab, setTab] = useState<Tab>('ALL');
  const [loading, setLoading] = useState(true);

  const loadBookings = () => {
    setLoading(true);
    bookingApi
      .getMyBookings()
      .then(setBookings)
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadBookings();
  }, []);

  const handleCancel = async (bookingId: number) => {
    if (!window.confirm('Cancel this booking? Refund will be initiated and seats released.')) return;
    try {
      await bookingApi.cancelBooking(bookingId, 'Cancelled by user');
      toast.success('Booking cancelled and seats released.');
      loadBookings();
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Could not cancel booking'));
    }
  };

  const now = new Date();
  const filtered = bookings.filter((b) => {
    const showDateTime = new Date(`${b.showDate}T${b.startTime}`);
    if (tab === 'CANCELLED') return b.status === 'CANCELLED';
    if (tab === 'UPCOMING') return b.status === 'CONFIRMED' && showDateTime >= now;
    if (tab === 'COMPLETED') return b.status === 'CONFIRMED' && showDateTime < now;
    return true;
  });

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-extrabold text-white">My Bookings</h1>
          <p className="text-sm text-slate-400 mt-1">
            Access your QR digital tickets, download PDFs, or cancel eligible shows
          </p>
        </div>

        <div className="flex bg-cinema-surface border border-cinema-border p-1 rounded-xl gap-1">
          {(['ALL', 'UPCOMING', 'COMPLETED', 'CANCELLED'] as Tab[]).map((t) => (
            <button
              key={t}
              onClick={() => setTab(t)}
              className={`px-3 py-1.5 rounded-lg text-xs font-bold transition ${
                tab === t ? 'bg-cinema-red text-white' : 'text-slate-300 hover:text-white'
              }`}
            >
              {t}
            </button>
          ))}
        </div>
      </div>

      {loading ? (
        <LoadingSkeleton count={3} variant="list" />
      ) : filtered.length === 0 ? (
        <EmptyState
          title="No bookings found"
          description="You haven't booked any tickets in this category yet."
          action={
            <Link to="/movies" className="px-4 py-2 rounded-xl bg-cinema-red text-sm font-bold text-white">
              Book a Movie
            </Link>
          }
        />
      ) : (
        <div className="space-y-4">
          {filtered.map((b) => (
            <div
              key={b.id}
              className="rounded-2xl bg-cinema-surface border border-cinema-border p-5 flex flex-col sm:flex-row gap-5 justify-between"
            >
              <div className="flex gap-4">
                <div className="w-20 h-28 rounded-xl overflow-hidden shrink-0 border border-cinema-border">
                  <ImageWithFallback
                    src={b.moviePosterUrl}
                    alt={b.movieTitle}
                    className="w-full h-full object-cover"
                  />
                </div>
                <div className="space-y-1.5">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="font-mono text-xs font-bold text-cinema-red">
                      {b.bookingReference}
                    </span>
                    <span
                      className={`px-2 py-0.5 rounded-full text-[10px] font-bold ${
                        b.status === 'CONFIRMED'
                          ? 'bg-emerald-500/20 text-emerald-300'
                          : b.status === 'CANCELLED'
                          ? 'bg-rose-500/20 text-rose-300'
                          : 'bg-amber-500/20 text-amber-300'
                      }`}
                    >
                      {b.status}
                    </span>
                  </div>
                  <h2 className="text-lg font-bold text-white">{b.movieTitle}</h2>
                  <p className="text-xs text-slate-400 flex items-center gap-1">
                    <MapPin className="w-3.5 h-3.5 text-cinema-red" />
                    {b.theatreName} ({b.cityName}) • {b.screenName}
                  </p>
                  <p className="text-xs text-slate-300 flex items-center gap-3">
                    <span className="flex items-center gap-1">
                      <Calendar className="w-3.5 h-3.5 text-slate-400" />
                      {b.showDate}
                    </span>
                    <span className="flex items-center gap-1">
                      <Clock className="w-3.5 h-3.5 text-slate-400" />
                      {b.startTime.slice(0, 5)}
                    </span>
                  </p>
                  <p className="text-xs font-semibold text-white">
                    Seats: {b.seats.map((s) => s.seatCode).join(', ')} • Total: Rs.{' '}
                    {Number(b.totalAmount).toFixed(2)}
                  </p>
                </div>
              </div>

              <div className="flex sm:flex-col justify-end gap-2 shrink-0">
                <Link
                  to={`/bookings/${b.id}`}
                  className="inline-flex items-center justify-center gap-1.5 px-4 py-2 rounded-xl bg-cinema-elevated hover:bg-slate-700 border border-cinema-border text-xs font-bold text-white"
                >
                  <Eye className="w-3.5 h-3.5" /> View Ticket
                </Link>
                {b.status === 'CONFIRMED' && (
                  <button
                    onClick={() => bookingApi.downloadTicketPdf(b.id, b.bookingReference)}
                    className="inline-flex items-center justify-center gap-1.5 px-4 py-2 rounded-xl bg-cinema-red hover:bg-cinema-red-hover text-xs font-bold text-white"
                  >
                    <Download className="w-3.5 h-3.5" /> PDF
                  </button>
                )}
                {b.status === 'PENDING' && (
                  <Link
                    to={`/book/payment/${b.id}`}
                    className="inline-flex items-center justify-center gap-1.5 px-4 py-2 rounded-xl bg-amber-500 text-xs font-bold text-black"
                  >
                    Complete Payment
                  </Link>
                )}
                {b.cancellable && (
                  <button
                    onClick={() => handleCancel(b.id)}
                    className="inline-flex items-center justify-center gap-1.5 px-4 py-2 rounded-xl bg-rose-500/15 hover:bg-rose-500/25 border border-rose-500/40 text-xs font-bold text-rose-300"
                  >
                    <XCircle className="w-3.5 h-3.5" /> Cancel
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
