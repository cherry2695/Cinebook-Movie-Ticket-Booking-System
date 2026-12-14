import React, { useEffect, useState, useCallback } from 'react';
import { useNavigate, useParams, Link } from 'react-router-dom';
import { ArrowLeft, Lock, RefreshCw } from 'lucide-react';
import { showSeatApi } from '../../api/showSeatApi';
import { useAuth } from '../../context/AuthContext';
import { extractApiErrorMessage } from '../../api/axiosClient';
import { Show, ShowSeat } from '../../types';
import { SeatLayout } from '../../components/booking/SeatLayout';
import { SeatLegend } from '../../components/booking/SeatLegend';
import { BookingSummary } from '../../components/booking/BookingSummary';
import toast from 'react-hot-toast';

export const SeatSelectionPage: React.FC = () => {
  const { showId } = useParams<{ showId: string }>();
  const id = Number(showId);
  const { isAuthenticated } = useAuth();
  const navigate = useNavigate();

  const [show, setShow] = useState<Show | null>(null);
  const [seats, setSeats] = useState<ShowSeat[]>([]);
  const [selectedIds, setSelectedIds] = useState<number[]>([]);
  const [loading, setLoading] = useState(true);
  const [locking, setLocking] = useState(false);

  const loadLayout = useCallback(() => {
    if (!id) return;
    showSeatApi
      .getShowSeats(id)
      .then((res) => {
        setShow(res.show);
        setSeats(res.seats);
        setSelectedIds((prev) =>
          prev.filter((sid) => {
            const match = res.seats.find((s) => s.seatId === sid);
            return match && match.status === 'AVAILABLE';
          })
        );
      })
      .catch((err) => toast.error(extractApiErrorMessage(err, 'Failed to load seat layout')))
      .finally(() => setLoading(false));
  }, [id]);

  useEffect(() => {
    loadLayout();
    const poll = setInterval(loadLayout, 10000);
    return () => clearInterval(poll);
  }, [loadLayout]);

  const handleToggleSeat = (seat: ShowSeat) => {
    if (seat.status !== 'AVAILABLE') {
      toast.error(`Seat ${seat.seatCode} is ${seat.status.toLowerCase()}`);
      return;
    }
    setSelectedIds((prev) => {
      if (prev.includes(seat.seatId)) {
        return prev.filter((x) => x !== seat.seatId);
      }
      if (prev.length >= 10) {
        toast.error('Maximum 10 seats can be selected per booking');
        return prev;
      }
      return [...prev, seat.seatId];
    });
  };

  const handleContinue = async () => {
    if (selectedIds.length === 0) {
      toast.error('Please select at least 1 seat');
      return;
    }
    if (!isAuthenticated) {
      toast('Please sign in to lock your seats', { icon: '🔐' });
      navigate('/login', { state: { from: `/book/show/${id}/seats` } });
      return;
    }
    setLocking(true);
    try {
      const lock = await showSeatApi.createSeatLock({ showId: id, seatIds: selectedIds });
      toast.success(`Seats locked for 5 minutes!`);
      navigate(`/book/lock/${lock.lockId}/food`);
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Could not lock selected seats'));
      loadLayout();
    } finally {
      setLocking(false);
    }
  };

  const selectedSeats = seats
    .filter((s) => selectedIds.includes(s.seatId))
    .map((s) => ({
      seatId: s.seatId,
      seatCode: s.seatCode,
      category: s.category,
      price: s.price,
    }));

  if (loading || !show) {
    return (
      <div className="max-w-7xl mx-auto px-4 py-10">
        <div className="h-[520px] rounded-2xl bg-cinema-surface animate-pulse" />
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div className="space-y-1">
          <Link
            to={`/book/movie/${show.movieId}`}
            className="inline-flex items-center gap-1.5 text-xs text-slate-400 hover:text-white"
          >
            <ArrowLeft className="w-3.5 h-3.5" /> Change Showtime
          </Link>
          <h1 className="text-2xl font-extrabold text-white">
            Select Seats — {show.movieTitle}
          </h1>
          <p className="text-xs text-slate-400">
            {show.theatreName} • {show.screenName} • {show.showDate} at {show.startTime.slice(0, 5)}
          </p>
        </div>

        <button
          type="button"
          onClick={loadLayout}
          className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl bg-cinema-surface border border-cinema-border text-xs font-semibold text-slate-300 hover:text-white"
        >
          <RefreshCw className="w-3.5 h-3.5" /> Refresh Availability
        </button>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div className="lg:col-span-2 space-y-5">
          <SeatLegend />
          <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-5 sm:p-8">
            <SeatLayout
              seats={seats}
              selectedSeatIds={selectedIds}
              onToggleSeat={handleToggleSeat}
            />
          </div>
        </div>

        <div>
          <BookingSummary
            show={show}
            selectedSeats={selectedSeats}
            onRemoveSeat={(seatId) => setSelectedIds((prev) => prev.filter((x) => x !== seatId))}
            actionButton={
              <button
                type="button"
                disabled={selectedIds.length === 0 || locking}
                onClick={handleContinue}
                className="w-full py-3 rounded-xl bg-cinema-red hover:bg-cinema-red-hover text-sm font-bold text-white flex items-center justify-center gap-2 disabled:opacity-50 transition shadow-lg shadow-cinema-red/25"
              >
                <Lock className="w-4 h-4" />
                {locking ? 'Locking Seats...' : `Lock ${selectedIds.length || ''} Seat(s) & Continue`}
              </button>
            }
          />
        </div>
      </div>
    </div>
  );
};
