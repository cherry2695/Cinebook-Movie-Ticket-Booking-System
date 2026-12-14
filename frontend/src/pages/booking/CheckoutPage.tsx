import React, { useEffect, useState } from 'react';
import { useNavigate, useParams, Link } from 'react-router-dom';
import { ArrowLeft, Clock, Tag, CheckCircle2, ArrowRight } from 'lucide-react';
import { showSeatApi } from '../../api/showSeatApi';
import { bookingApi } from '../../api/bookingApi';
import { extractApiErrorMessage } from '../../api/axiosClient';
import { Coupon, FoodCartItem, SeatLockResponse } from '../../types';
import { BookingSummary } from '../../components/booking/BookingSummary';
import { ImageWithFallback } from '../../components/common/ImageWithFallback';
import toast from 'react-hot-toast';

export const CheckoutPage: React.FC = () => {
  const { lockId } = useParams<{ lockId: string }>();
  const id = Number(lockId);
  const navigate = useNavigate();

  const [lock, setLock] = useState<SeatLockResponse | null>(null);
  const [cart, setCart] = useState<Record<number, FoodCartItem>>({});
  const [coupons, setCoupons] = useState<Coupon[]>([]);
  const [couponInput, setCouponInput] = useState('');
  const [appliedCoupon, setAppliedCoupon] = useState<string | null>(null);
  const [discountAmount, setDiscountAmount] = useState(0);
  const [couponMessage, setCouponMessage] = useState<string | null>(null);
  const [secondsLeft, setSecondsLeft] = useState(0);
  const [creating, setCreating] = useState(false);

  useEffect(() => {
    if (!id) return;
    Promise.all([showSeatApi.getSeatLock(id), bookingApi.getActiveCoupons()])
      .then(([lockRes, cps]) => {
        if (lockRes.status !== 'ACTIVE' || lockRes.remainingSeconds <= 0) {
          toast.error('Your seat lock has expired.');
          navigate(`/book/show/${lockRes.showId}/seats`);
          return;
        }
        setLock(lockRes);
        setSecondsLeft(lockRes.remainingSeconds);
        setCoupons(cps);

        const saved = sessionStorage.getItem(`cinebook_food_${id}`);
        if (saved) {
          try {
            setCart(JSON.parse(saved));
          } catch {
            // ignore
          }
        }
      })
      .catch((err) => {
        toast.error(extractApiErrorMessage(err, 'Seat lock invalid'));
        navigate('/');
      });
  }, [id, navigate]);

  useEffect(() => {
    if (!lock) return;
    const timer = setInterval(() => {
      setSecondsLeft((s) => {
        if (s <= 1) {
          clearInterval(timer);
          toast.error('Seat lock expired! Please re-select seats.');
          navigate(`/book/show/${lock.showId}/seats`);
          return 0;
        }
        return s - 1;
      });
    }, 1000);
    return () => clearInterval(timer);
  }, [lock, navigate]);

  const foodSelections = Object.values(cart).map((c) => ({
    foodItemId: c.foodItem.id,
    quantity: c.quantity,
  }));

  const handleApplyCoupon = async (codeOverride?: string) => {
    const code = (codeOverride ?? couponInput).trim().toUpperCase();
    if (!code || !lock) return;
    setCouponInput(code);
    try {
      const res = await bookingApi.validateCoupon({
        code,
        seatLockId: lock.lockId,
        foodItems: foodSelections,
      });
      if (res.valid) {
        setAppliedCoupon(res.code);
        setDiscountAmount(Number(res.discountAmount));
        setCouponMessage(res.message);
        toast.success(res.message);
      } else {
        setAppliedCoupon(null);
        setDiscountAmount(0);
        setCouponMessage(res.message);
        toast.error(res.message);
      }
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Coupon validation failed'));
    }
  };

  const handleProceedToPayment = async () => {
    if (!lock) return;
    setCreating(true);
    try {
      const booking = await bookingApi.createBooking({
        seatLockId: lock.lockId,
        foodItems: foodSelections,
        couponCode: appliedCoupon || undefined,
      });
      sessionStorage.removeItem(`cinebook_food_${id}`);
      navigate(`/book/payment/${booking.id}`);
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Could not create booking'));
    } finally {
      setCreating(false);
    }
  };

  if (!lock) {
    return (
      <div className="max-w-6xl mx-auto px-4 py-12">
        <div className="h-96 rounded-2xl bg-cinema-surface animate-pulse" />
      </div>
    );
  }

  const foodTotal = Object.values(cart).reduce(
    (sum, c) => sum + Number(c.foodItem.price) * c.quantity,
    0
  );
  const mins = Math.floor(secondsLeft / 60);
  const secs = String(secondsLeft % 60).padStart(2, '0');

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <Link
            to={`/book/lock/${id}/food`}
            className="inline-flex items-center gap-1.5 text-xs text-slate-400 hover:text-white mb-1"
          >
            <ArrowLeft className="w-3.5 h-3.5" /> Back to Food &amp; Beverages
          </Link>
          <h1 className="text-2xl font-extrabold text-white">Review Booking &amp; Checkout</h1>
        </div>
        <div className="px-4 py-2 rounded-xl bg-amber-500/15 border border-amber-500/40 text-amber-300 text-xs font-bold flex items-center gap-1.5">
          <Clock className="w-4 h-4" />
          Seats held for {mins}:{secs}
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div className="lg:col-span-2 space-y-6">
          {/* Movie & Seat Details */}
          <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-5 flex gap-4">
            <div className="w-20 h-28 rounded-xl overflow-hidden shrink-0 border border-cinema-border">
              <ImageWithFallback
                src={lock.show.moviePosterUrl}
                alt={lock.show.movieTitle}
                className="w-full h-full object-cover"
              />
            </div>
            <div className="space-y-1">
              <h2 className="text-lg font-bold text-white">{lock.show.movieTitle}</h2>
              <p className="text-xs text-slate-400">
                {lock.show.theatreName} • {lock.show.screenName}
              </p>
              <p className="text-xs text-slate-300">
                {lock.show.showDate} • {lock.show.startTime.slice(0, 5)} • {lock.show.format} ({lock.show.language})
              </p>
              <div className="pt-1 flex flex-wrap gap-1.5">
                {lock.seats.map((s) => (
                  <span
                    key={s.seatId}
                    className="px-2 py-0.5 rounded bg-emerald-500/15 border border-emerald-500/30 text-[11px] font-semibold text-emerald-300"
                  >
                    {s.seatCode} ({s.category})
                  </span>
                ))}
              </div>
            </div>
          </div>

          {/* Food Summary */}
          {Object.keys(cart).length > 0 && (
            <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-5 space-y-3">
              <h3 className="text-sm font-bold text-white">Pre-ordered Food &amp; Beverages</h3>
              <div className="space-y-2 text-sm">
                {Object.values(cart).map((c) => (
                  <div key={c.foodItem.id} className="flex justify-between text-slate-300">
                    <span>
                      {c.quantity} &times; {c.foodItem.name}
                    </span>
                    <span className="font-semibold">
                      Rs. {(Number(c.foodItem.price) * c.quantity).toFixed(2)}
                    </span>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Coupon Section */}
          <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-5 space-y-4">
            <div className="flex items-center gap-2">
              <Tag className="w-4 h-4 text-cinema-red" />
              <h3 className="text-sm font-bold text-white">Apply Promotional Coupon</h3>
            </div>

            <div className="flex gap-2">
              <input
                type="text"
                value={couponInput}
                onChange={(e) => setCouponInput(e.target.value.toUpperCase())}
                placeholder="Enter code (e.g. CINE10, FIRST50, MOVIE20)"
                className="flex-1 bg-cinema-elevated border border-cinema-border rounded-xl px-4 py-2.5 text-sm text-white uppercase font-mono focus:outline-none focus:border-cinema-red"
              />
              <button
                type="button"
                onClick={() => handleApplyCoupon()}
                className="px-5 py-2.5 rounded-xl bg-cinema-red hover:bg-cinema-red-hover text-xs font-bold text-white transition"
              >
                Apply
              </button>
            </div>

            {couponMessage && (
              <p
                className={`text-xs flex items-center gap-1.5 ${
                  appliedCoupon ? 'text-emerald-400' : 'text-rose-400'
                }`}
              >
                {appliedCoupon && <CheckCircle2 className="w-3.5 h-3.5" />}
                {couponMessage}
              </p>
            )}

            <div className="flex flex-wrap gap-2">
              {coupons.map((c) => (
                <button
                  key={c.id}
                  type="button"
                  onClick={() => handleApplyCoupon(c.code)}
                  className="px-3 py-1.5 rounded-lg bg-cinema-elevated hover:border-cinema-red border border-cinema-border text-xs text-slate-200 transition"
                >
                  <span className="font-mono font-bold text-cinema-red">{c.code}</span>
                  <span className="text-slate-400 ml-1.5">({c.description})</span>
                </button>
              ))}
            </div>
          </div>
        </div>

        <div>
          <BookingSummary
            show={lock.show}
            selectedSeats={lock.seats.map((s) => ({
              seatId: s.seatId,
              seatCode: s.seatCode,
              category: s.category,
              price: s.price,
            }))}
            foodTotal={foodTotal}
            discountAmount={discountAmount}
            couponCode={appliedCoupon}
            actionButton={
              <button
                type="button"
                disabled={creating}
                onClick={handleProceedToPayment}
                className="w-full py-3 rounded-xl bg-cinema-red hover:bg-cinema-red-hover text-sm font-bold text-white flex items-center justify-center gap-2 transition disabled:opacity-50"
              >
                {creating ? 'Creating Order...' : 'Proceed to Payment'}
                <ArrowRight className="w-4 h-4" />
              </button>
            }
          />
        </div>
      </div>
    </div>
  );
};
