import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeft, XCircle } from 'lucide-react';
import { bookingApi } from '../../api/bookingApi';
import { extractApiErrorMessage } from '../../api/axiosClient';
import { Booking } from '../../types';
import { TicketCard } from '../../components/booking/TicketCard';
import toast from 'react-hot-toast';

export const BookingDetailsPage: React.FC = () => {
  const { bookingId } = useParams<{ bookingId: string }>();
  const id = Number(bookingId);
  const [booking, setBooking] = useState<Booking | null>(null);

  const load = () => {
    if (!id) return;
    bookingApi.getBookingById(id).then(setBooking).catch(() => {});
  };

  useEffect(() => {
    load();
  }, [id]);

  const handleCancel = async () => {
    if (!booking || !window.confirm('Are you sure you want to cancel this booking?')) return;
    try {
      const updated = await bookingApi.cancelBooking(booking.id, 'Cancelled by customer');
      setBooking(updated);
      toast.success('Booking cancelled & refunded.');
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Unable to cancel booking'));
    }
  };

  if (!booking) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-12">
        <div className="h-80 rounded-3xl bg-cinema-surface animate-pulse" />
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <div className="flex items-center justify-between">
        <Link
          to="/my-bookings"
          className="inline-flex items-center gap-1.5 text-sm text-slate-400 hover:text-white"
        >
          <ArrowLeft className="w-4 h-4" /> Back to My Bookings
        </Link>

        {booking.cancellable && (
          <button
            onClick={handleCancel}
            className="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl bg-rose-500/15 hover:bg-rose-500/25 border border-rose-500/40 text-xs font-bold text-rose-300"
          >
            <XCircle className="w-4 h-4" /> Cancel Booking
          </button>
        )}
      </div>

      <TicketCard booking={booking} />

      {booking.foodItems.length > 0 && (
        <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-5 max-w-3xl mx-auto space-y-2">
          <h3 className="text-sm font-bold text-white">Pre-ordered Food &amp; Beverages</h3>
          {booking.foodItems.map((f) => (
            <div key={f.id} className="flex justify-between text-xs text-slate-300">
              <span>
                {f.quantity} &times; {f.itemName}
              </span>
              <span>Rs. {Number(f.totalPrice).toFixed(2)}</span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
