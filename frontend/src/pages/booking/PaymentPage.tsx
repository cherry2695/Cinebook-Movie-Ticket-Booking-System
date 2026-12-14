import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { AlertTriangle, CheckCircle2, Clock, ShieldCheck } from 'lucide-react';
import { bookingApi } from '../../api/bookingApi';
import { extractApiErrorMessage } from '../../api/axiosClient';
import { Booking, PaymentMethod } from '../../types';
import { PaymentSelector } from '../../components/booking/PaymentSelector';
import toast from 'react-hot-toast';

export const PaymentPage: React.FC = () => {
  const { bookingId } = useParams<{ bookingId: string }>();
  const id = Number(bookingId);
  const navigate = useNavigate();

  const [booking, setBooking] = useState<Booking | null>(null);
  const [method, setMethod] = useState<PaymentMethod>('UPI');
  const [processing, setProcessing] = useState(false);
  const [failureBanner, setFailureBanner] = useState<string | null>(null);
  const [secondsLeft, setSecondsLeft] = useState<number | null>(null);

  useEffect(() => {
    if (!id) return;
    bookingApi
      .getBookingById(id)
      .then((b) => {
        if (b.status === 'CONFIRMED') {
          navigate(`/book/confirmation/${b.id}`, { replace: true });
          return;
        }
        setBooking(b);
        if (b.lockExpiresAt) {
          const diff = Math.max(
            0,
            Math.floor((new Date(b.lockExpiresAt).getTime() - Date.now()) / 1000)
          );
          setSecondsLeft(diff);
        }
      })
      .catch((err) => {
        toast.error(extractApiErrorMessage(err, 'Booking not found'));
        navigate('/');
      });
  }, [id, navigate]);

  useEffect(() => {
    if (secondsLeft === null) return;
    const timer = setInterval(() => {
      setSecondsLeft((prev) => (prev !== null && prev > 0 ? prev - 1 : 0));
    }, 1000);
    return () => clearInterval(timer);
  }, [secondsLeft !== null]);

  const handlePay = async (simulateFailure: boolean) => {
    if (!booking) return;
    setProcessing(true);
    setFailureBanner(null);
    try {
      const payment = await bookingApi.processPayment({
        bookingId: booking.id,
        paymentMethod: method,
        simulateFailure,
      });
      if (payment.status === 'SUCCESS') {
        toast.success('Payment successful! Ticket confirmed.');
        navigate(`/book/confirmation/${booking.id}`, { replace: true });
      } else {
        setFailureBanner(
          payment.failureReason || 'Simulated payment failed. Your seats remain locked — you may retry.'
        );
        toast.error('Simulated payment declined. You can retry while your lock is active.');
      }
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Payment failed'));
    } finally {
      setProcessing(false);
    }
  };

  if (!booking) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-12">
        <div className="h-96 rounded-2xl bg-cinema-surface animate-pulse" />
      </div>
    );
  }

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-extrabold text-white">Simulated Payment Gateway</h1>
          <p className="text-xs text-slate-400">
            Booking Ref: <span className="font-mono text-white">{booking.bookingReference}</span> • No
            real card details are collected
          </p>
        </div>
        {secondsLeft !== null && (
          <div className="px-4 py-2 rounded-xl bg-amber-500/15 border border-amber-500/40 text-amber-300 text-xs font-bold flex items-center gap-1.5">
            <Clock className="w-4 h-4" />
            Lock window: {Math.floor(secondsLeft / 60)}:{String(secondsLeft % 60).padStart(2, '0')}
          </div>
        )}
      </div>

      {failureBanner && (
        <div className="rounded-2xl bg-rose-500/15 border border-rose-500/40 p-4 flex items-start gap-3 text-sm text-rose-200">
          <AlertTriangle className="w-5 h-5 text-rose-400 shrink-0 mt-0.5" />
          <div>
            <p className="font-bold">Payment Failed (Simulated)</p>
            <p className="text-xs text-rose-300 mt-0.5">{failureBanner}</p>
          </div>
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div className="lg:col-span-2 rounded-2xl bg-cinema-surface border border-cinema-border p-6 space-y-5">
          <div className="flex items-center justify-between border-b border-cinema-border pb-3">
            <h2 className="text-base font-bold text-white">Choose Payment Method</h2>
            <span className="inline-flex items-center gap-1 text-xs text-emerald-400 font-semibold">
              <ShieldCheck className="w-4 h-4" /> Sandbox Mode
            </span>
          </div>

          <PaymentSelector selected={method} onChange={setMethod} />

          <div className="pt-4 flex flex-col sm:flex-row gap-3">
            <button
              type="button"
              disabled={processing}
              onClick={() => handlePay(false)}
              className="flex-1 py-3.5 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-sm font-bold text-white flex items-center justify-center gap-2 transition disabled:opacity-50 shadow-lg shadow-emerald-600/20"
            >
              <CheckCircle2 className="w-4 h-4" />
              {processing
                ? 'Processing...'
                : `Pay Rs. ${Number(booking.totalAmount).toFixed(2)} (Success)`}
            </button>

            <button
              type="button"
              disabled={processing}
              onClick={() => handlePay(true)}
              className="py-3.5 px-5 rounded-xl bg-cinema-elevated hover:bg-rose-500/20 border border-rose-500/40 text-xs font-bold text-rose-300 transition disabled:opacity-50"
            >
              Simulate Failure
            </button>
          </div>
        </div>

        {/* Order Summary */}
        <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-6 space-y-4 h-fit">
          <h3 className="text-base font-bold text-white border-b border-cinema-border pb-3">
            Order Summary
          </h3>
          <div className="space-y-1">
            <p className="text-sm font-bold text-white">{booking.movieTitle}</p>
            <p className="text-xs text-slate-400">
              {booking.theatreName} • {booking.screenName}
            </p>
            <p className="text-xs text-slate-300">
              {booking.showDate} • {booking.startTime.slice(0, 5)}
            </p>
            <p className="text-xs text-emerald-400 font-semibold pt-1">
              Seats: {booking.seats.map((s) => s.seatCode).join(', ')}
            </p>
          </div>

          <div className="space-y-2 pt-3 border-t border-cinema-border text-xs text-slate-300">
            <div className="flex justify-between">
              <span>Tickets</span>
              <span>Rs. {Number(booking.ticketSubtotal).toFixed(2)}</span>
            </div>
            {Number(booking.foodSubtotal) > 0 && (
              <div className="flex justify-between">
                <span>Food &amp; Beverages</span>
                <span>Rs. {Number(booking.foodSubtotal).toFixed(2)}</span>
              </div>
            )}
            <div className="flex justify-between">
              <span>Convenience Fee</span>
              <span>Rs. {Number(booking.convenienceFee).toFixed(2)}</span>
            </div>
            <div className="flex justify-between">
              <span>Taxes (GST)</span>
              <span>Rs. {Number(booking.taxAmount).toFixed(2)}</span>
            </div>
            {Number(booking.discountAmount) > 0 && (
              <div className="flex justify-between text-emerald-400">
                <span>Discount ({booking.couponCode})</span>
                <span>- Rs. {Number(booking.discountAmount).toFixed(2)}</span>
              </div>
            )}
            <div className="flex justify-between text-base font-extrabold text-white pt-3 border-t border-cinema-border">
              <span>Total</span>
              <span>Rs. {Number(booking.totalAmount).toFixed(2)}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
