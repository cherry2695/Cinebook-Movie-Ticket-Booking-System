import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { ArrowRight, Clock, Popcorn, SkipForward } from 'lucide-react';
import { showSeatApi } from '../../api/showSeatApi';
import { bookingApi } from '../../api/bookingApi';
import { extractApiErrorMessage } from '../../api/axiosClient';
import { FoodCartItem, FoodCategory, FoodItem, SeatLockResponse } from '../../types';
import { FoodCard } from '../../components/booking/FoodCard';
import { BookingSummary } from '../../components/booking/BookingSummary';
import toast from 'react-hot-toast';

const CATEGORIES: ('ALL' | FoodCategory)[] = ['ALL', 'POPCORN', 'BEVERAGES', 'SNACKS', 'COMBOS'];

export const FoodSelectionPage: React.FC = () => {
  const { lockId } = useParams<{ lockId: string }>();
  const id = Number(lockId);
  const navigate = useNavigate();

  const [lock, setLock] = useState<SeatLockResponse | null>(null);
  const [foodItems, setFoodItems] = useState<FoodItem[]>([]);
  const [category, setCategory] = useState<'ALL' | FoodCategory>('ALL');
  const [cart, setCart] = useState<Record<number, FoodCartItem>>({});
  const [secondsLeft, setSecondsLeft] = useState(0);

  useEffect(() => {
    if (!id) return;
    Promise.all([showSeatApi.getSeatLock(id), bookingApi.getFoodItems()])
      .then(([lockRes, foodRes]) => {
        if (lockRes.status !== 'ACTIVE' || lockRes.remainingSeconds <= 0) {
          toast.error('Your seat lock has expired. Please select seats again.');
          navigate(`/book/show/${lockRes.showId}/seats`);
          return;
        }
        setLock(lockRes);
        setSecondsLeft(lockRes.remainingSeconds);
        setFoodItems(foodRes);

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
        toast.error(extractApiErrorMessage(err, 'Seat lock invalid or expired'));
        navigate('/');
      });
  }, [id, navigate]);

  useEffect(() => {
    if (!lock) return;
    const timer = setInterval(() => {
      setSecondsLeft((s) => {
        if (s <= 1) {
          clearInterval(timer);
          toast.error('Seat lock expired! Returning to seat map.');
          navigate(`/book/show/${lock.showId}/seats`);
          return 0;
        }
        return s - 1;
      });
    }, 1000);
    return () => clearInterval(timer);
  }, [lock, navigate]);

  const updateCart = (item: FoodItem, delta: number) => {
    setCart((prev) => {
      const next = { ...prev };
      const currentQty = next[item.id]?.quantity || 0;
      const newQty = currentQty + delta;
      if (newQty <= 0) {
        delete next[item.id];
      } else {
        next[item.id] = { foodItem: item, quantity: newQty };
      }
      sessionStorage.setItem(`cinebook_food_${id}`, JSON.stringify(next));
      return next;
    });
  };

  const removeItem = (itemId: number) => {
    setCart((prev) => {
      const next = { ...prev };
      delete next[itemId];
      sessionStorage.setItem(`cinebook_food_${id}`, JSON.stringify(next));
      return next;
    });
  };

  const goCheckout = (skipFood: boolean) => {
    if (skipFood) {
      sessionStorage.removeItem(`cinebook_food_${id}`);
    }
    navigate(`/book/lock/${id}/checkout`);
  };

  if (!lock) {
    return (
      <div className="max-w-7xl mx-auto px-4 py-12">
        <div className="h-96 rounded-2xl bg-cinema-surface animate-pulse" />
      </div>
    );
  }

  const filteredFood =
    category === 'ALL' ? foodItems : foodItems.filter((f) => f.category === category);
  const foodTotal = Object.values(cart).reduce(
    (sum, c) => sum + Number(c.foodItem.price) * c.quantity,
    0
  );
  const mins = Math.floor(secondsLeft / 60);
  const secs = String(secondsLeft % 60).padStart(2, '0');

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-amber-500/15 border border-amber-500/30 flex items-center justify-center text-amber-400">
            <Popcorn className="w-5 h-5" />
          </div>
          <div>
            <h1 className="text-2xl font-extrabold text-white">Grab a Bite!</h1>
            <p className="text-xs text-slate-400">
              Pre-order theatre snacks or skip directly to checkout
            </p>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <div className="px-4 py-2 rounded-xl bg-amber-500/15 border border-amber-500/40 text-amber-300 text-xs font-bold flex items-center gap-1.5">
            <Clock className="w-4 h-4" />
            Lock expires in {mins}:{secs}
          </div>
          <button
            type="button"
            onClick={() => goCheckout(true)}
            className="px-4 py-2 rounded-xl bg-cinema-surface border border-cinema-border hover:border-slate-500 text-xs font-semibold text-slate-200 flex items-center gap-1.5"
          >
            <SkipForward className="w-3.5 h-3.5" /> Skip Food
          </button>
        </div>
      </div>

      {/* Category Pills */}
      <div className="flex flex-wrap gap-2">
        {CATEGORIES.map((c) => (
          <button
            key={c}
            onClick={() => setCategory(c)}
            className={`px-4 py-2 rounded-xl text-xs font-bold border transition ${
              category === c
                ? 'bg-cinema-red border-cinema-red text-white'
                : 'bg-cinema-surface border-cinema-border text-slate-300 hover:border-slate-500'
            }`}
          >
            {c}
          </button>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div className="lg:col-span-2 grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-4 h-fit">
          {filteredFood.map((item) => (
            <FoodCard
              key={item.id}
              item={item}
              quantity={cart[item.id]?.quantity || 0}
              onAdd={() => updateCart(item, 1)}
              onIncrement={() => updateCart(item, 1)}
              onDecrement={() => updateCart(item, -1)}
              onRemove={() => removeItem(item.id)}
            />
          ))}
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
            actionButton={
              <button
                type="button"
                onClick={() => goCheckout(false)}
                className="w-full py-3 rounded-xl bg-cinema-red hover:bg-cinema-red-hover text-sm font-bold text-white flex items-center justify-center gap-2 transition"
              >
                Continue to Checkout <ArrowRight className="w-4 h-4" />
              </button>
            }
          />
        </div>
      </div>
    </div>
  );
};
