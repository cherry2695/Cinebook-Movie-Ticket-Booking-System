import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Calendar, Clock, Play, Star, Ticket, User as UserIcon, X } from 'lucide-react';
import { movieApi } from '../../api/movieApi';
import { showSeatApi } from '../../api/showSeatApi';
import { useCity } from '../../context/CityContext';
import { useAuth } from '../../context/AuthContext';
import { extractApiErrorMessage } from '../../api/axiosClient';
import { Movie, MovieReviewSummary, Show } from '../../types';
import { ImageWithFallback } from '../../components/common/ImageWithFallback';
import { ShowtimeCard } from '../../components/booking/ShowtimeCard';
import toast from 'react-hot-toast';

export const MovieDetailsPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const movieId = Number(id);
  const { selectedCity } = useCity();
  const { isAuthenticated } = useAuth();
  const navigate = useNavigate();

  const [movie, setMovie] = useState<Movie | null>(null);
  const [shows, setShows] = useState<Show[]>([]);
  const [selectedDate, setSelectedDate] = useState<string>('');
  const [reviewsData, setReviewsData] = useState<MovieReviewSummary | null>(null);
  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');
  const [submittingReview, setSubmittingReview] = useState(false);
  const [trailerOpen, setTrailerOpen] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!movieId) return;
    setLoading(true);
    Promise.all([movieApi.getById(movieId), movieApi.getReviews(movieId)])
      .then(([m, r]) => {
        setMovie(m);
        setReviewsData(r);
      })
      .finally(() => setLoading(false));
  }, [movieId]);

  useEffect(() => {
    if (!movieId) return;
    showSeatApi
      .getShowsByMovie(movieId, { cityId: selectedCity?.id })
      .then((list) => {
        setShows(list);
        if (list.length > 0 && !selectedDate) {
          setSelectedDate(list[0].showDate);
        }
      })
      .catch(() => setShows([]));
  }, [movieId, selectedCity?.id]);

  const uniqueDates = Array.from(new Set(shows.map((s) => s.showDate))).sort();
  const activeDate = uniqueDates.includes(selectedDate) ? selectedDate : uniqueDates[0] || '';
  const showsForDate = shows.filter((s) => s.showDate === activeDate);

  const groupedByTheatre = showsForDate.reduce<Record<number, { theatreName: string; address: string; shows: Show[] }>>(
    (acc, s) => {
      if (!acc[s.theatreId]) {
        acc[s.theatreId] = { theatreName: s.theatreName, address: s.theatreAddress, shows: [] };
      }
      acc[s.theatreId].shows.push(s);
      return acc;
    },
    {}
  );

  const handleReviewSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }
    setSubmittingReview(true);
    try {
      await movieApi.submitReview({ movieId, rating, comment });
      toast.success('Review submitted!');
      setComment('');
      const updated = await movieApi.getReviews(movieId);
      setReviewsData(updated);
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Could not submit review'));
    } finally {
      setSubmittingReview(false);
    }
  };

  if (loading || !movie) {
    return (
      <div className="max-w-7xl mx-auto px-4 py-12">
        <div className="h-96 rounded-3xl bg-cinema-surface animate-pulse" />
      </div>
    );
  }

  return (
    <div className="space-y-12">
      {/* Banner Hero */}
      <div className="relative border-b border-cinema-border overflow-hidden">
        <div className="absolute inset-0">
          <ImageWithFallback
            src={movie.bannerUrl}
            alt={movie.title}
            className="w-full h-full object-cover opacity-35"
          />
          <div className="absolute inset-0 bg-gradient-to-t from-[#0B0E14] via-[#0B0E14]/85 to-[#0B0E14]/60" />
        </div>

        <div className="relative max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 flex flex-col md:flex-row gap-8 items-start">
          <div className="w-56 sm:w-64 aspect-[2/3] rounded-2xl overflow-hidden border border-white/15 shadow-2xl shrink-0">
            <ImageWithFallback
              src={movie.posterUrl}
              alt={movie.title}
              className="w-full h-full object-cover"
            />
          </div>

          <div className="space-y-4 flex-1">
            <div className="flex flex-wrap items-center gap-2">
              <span className="px-3 py-1 rounded-full bg-cinema-red text-xs font-bold text-white">
                {movie.status === 'NOW_SHOWING' ? 'Now Showing' : 'Coming Soon'}
              </span>
              <span className="px-3 py-1 rounded-full bg-white/10 text-xs font-semibold text-slate-200">
                {movie.certification}
              </span>
              <span className="px-3 py-1 rounded-full bg-white/10 text-xs font-semibold text-slate-200">
                {movie.language}
              </span>
            </div>

            <h1 className="text-3xl sm:text-5xl font-extrabold text-white">{movie.title}</h1>

            <div className="flex flex-wrap items-center gap-5 text-sm text-slate-300">
              <span className="flex items-center gap-1.5 text-amber-400 font-bold">
                <Star className="w-4 h-4 fill-amber-400" />
                {Number(movie.rating).toFixed(1)}/10
              </span>
              <span className="flex items-center gap-1.5">
                <Clock className="w-4 h-4 text-slate-400" />
                {movie.durationMinutes} mins
              </span>
              <span className="flex items-center gap-1.5">
                <Calendar className="w-4 h-4 text-slate-400" />
                Release: {movie.releaseDate}
              </span>
              <span>{movie.genre}</span>
            </div>

            <p className="text-slate-300 text-sm sm:text-base max-w-3xl leading-relaxed">
              {movie.description}
            </p>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2 text-sm">
              <div>
                <span className="text-slate-400 block text-xs uppercase tracking-wider">Director</span>
                <span className="text-white font-semibold">{movie.director}</span>
              </div>
              <div>
                <span className="text-slate-400 block text-xs uppercase tracking-wider">Cast</span>
                <span className="text-white font-semibold">{movie.castMembers}</span>
              </div>
            </div>

            <div className="flex flex-wrap gap-3 pt-3">
              {movie.status === 'NOW_SHOWING' && (
                <Link
                  to={`/book/movie/${movie.id}`}
                  className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-cinema-red hover:bg-cinema-red-hover text-white font-bold text-sm shadow-lg shadow-cinema-red/30 transition"
                >
                  <Ticket className="w-4 h-4" />
                  Book Tickets
                </Link>
              )}
              {movie.trailerUrl && (
                <button
                  onClick={() => setTrailerOpen(true)}
                  className="inline-flex items-center gap-2 px-5 py-3 rounded-xl bg-cinema-elevated hover:bg-slate-700 border border-cinema-border text-white font-semibold text-sm transition"
                >
                  <Play className="w-4 h-4 text-cinema-red" />
                  Watch Trailer
                </button>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Showtimes in Selected City */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 space-y-6">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <h2 className="text-2xl font-extrabold text-white">
              Showtimes in {selectedCity?.name || 'All Cities'}
            </h2>
            <p className="text-sm text-slate-400">Select a date and showtime to pick your seats</p>
          </div>
          {uniqueDates.length > 0 && (
            <div className="flex flex-wrap gap-2">
              {uniqueDates.map((d) => (
                <button
                  key={d}
                  onClick={() => setSelectedDate(d)}
                  className={`px-4 py-2 rounded-xl text-xs font-bold border transition ${
                    activeDate === d
                      ? 'bg-cinema-red border-cinema-red text-white'
                      : 'bg-cinema-surface border-cinema-border text-slate-300 hover:border-slate-500'
                  }`}
                >
                  {d}
                </button>
              ))}
            </div>
          )}
        </div>

        {Object.keys(groupedByTheatre).length === 0 ? (
          <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-8 text-center text-slate-400 text-sm">
            {movie.status === 'COMING_SOON'
              ? 'Bookings for this upcoming movie will open soon.'
              : `No active shows scheduled in ${selectedCity?.name || 'this city'} yet.`}
          </div>
        ) : (
          <div className="space-y-4">
            {Object.entries(groupedByTheatre).map(([theatreId, group]) => (
              <div
                key={theatreId}
                className="rounded-2xl bg-cinema-surface border border-cinema-border p-5 space-y-4"
              >
                <div>
                  <h3 className="text-lg font-bold text-white">{group.theatreName}</h3>
                  <p className="text-xs text-slate-400">{group.address}</p>
                </div>
                <div className="flex flex-wrap gap-3">
                  {group.shows.map((s) => (
                    <ShowtimeCard
                      key={s.id}
                      show={s}
                      onSelect={(selected) => navigate(`/book/show/${selected.id}/seats`)}
                    />
                  ))}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Ratings & Reviews */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 space-y-6 pb-8">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="text-2xl font-extrabold text-white">Audience Reviews</h2>
            <p className="text-sm text-slate-400">
              Average User Rating: {reviewsData?.averageRating || 0} / 5 ({reviewsData?.totalReviews || 0}{' '}
              reviews)
            </p>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <form
            onSubmit={handleReviewSubmit}
            className="rounded-2xl bg-cinema-surface border border-cinema-border p-6 space-y-4 h-fit"
          >
            <h3 className="text-base font-bold text-white">Rate &amp; Review</h3>
            <div>
              <label className="text-xs text-slate-400 block mb-2">Your Rating (1–5 Stars)</label>
              <div className="flex gap-2">
                {[1, 2, 3, 4, 5].map((star) => (
                  <button
                    key={star}
                    type="button"
                    onClick={() => setRating(star)}
                    className="p-1.5 rounded-lg bg-cinema-elevated border border-cinema-border"
                  >
                    <Star
                      className={`w-5 h-5 ${
                        star <= rating ? 'text-amber-400 fill-amber-400' : 'text-slate-600'
                      }`}
                    />
                  </button>
                ))}
              </div>
            </div>
            <div>
              <label className="text-xs text-slate-400 block mb-1.5">Your Review</label>
              <textarea
                rows={4}
                required
                minLength={5}
                value={comment}
                onChange={(e) => setComment(e.target.value)}
                placeholder="Share what you loved about the movie..."
                className="w-full bg-cinema-elevated border border-cinema-border rounded-xl p-3 text-sm text-white placeholder-slate-500 focus:outline-none focus:border-cinema-red"
              />
            </div>
            <button
              type="submit"
              disabled={submittingReview}
              className="w-full py-2.5 rounded-xl bg-cinema-red hover:bg-cinema-red-hover text-sm font-bold text-white disabled:opacity-50 transition"
            >
              {submittingReview ? 'Submitting...' : isAuthenticated ? 'Submit Review' : 'Login to Review'}
            </button>
          </form>

          <div className="lg:col-span-2 space-y-3">
            {reviewsData?.reviews.length === 0 ? (
              <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-8 text-center text-slate-400 text-sm">
                No reviews yet. Be the first to review {movie.title}!
              </div>
            ) : (
              reviewsData?.reviews.map((rev) => (
                <div
                  key={rev.id}
                  className="rounded-2xl bg-cinema-surface border border-cinema-border p-5 space-y-2"
                >
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2">
                      <div className="w-8 h-8 rounded-full bg-cinema-elevated border border-cinema-border flex items-center justify-center">
                        <UserIcon className="w-4 h-4 text-slate-300" />
                      </div>
                      <span className="text-sm font-bold text-white">{rev.userName}</span>
                    </div>
                    <span className="flex items-center gap-1 px-2.5 py-1 rounded-lg bg-amber-500/15 text-amber-400 text-xs font-bold">
                      <Star className="w-3.5 h-3.5 fill-amber-400" />
                      {rev.rating}/5
                    </span>
                  </div>
                  <p className="text-sm text-slate-300 leading-relaxed">{rev.comment}</p>
                </div>
              ))
            )}
          </div>
        </div>
      </div>

      {/* Trailer Modal */}
      {trailerOpen && movie.trailerUrl && (
        <div className="fixed inset-0 z-50 bg-black/85 flex items-center justify-center p-4">
          <div className="w-full max-w-4xl rounded-2xl bg-cinema-surface border border-cinema-border overflow-hidden">
            <div className="flex items-center justify-between px-5 py-3 border-b border-cinema-border">
              <h3 className="font-bold text-white">{movie.title} — Official Trailer</h3>
              <button
                onClick={() => setTrailerOpen(false)}
                className="p-1.5 rounded-lg text-slate-400 hover:text-white"
              >
                <X className="w-5 h-5" />
              </button>
            </div>
            <div className="aspect-video bg-black">
              <iframe
                src={movie.trailerUrl}
                title={`${movie.title} Trailer`}
                className="w-full h-full"
                allowFullScreen
              />
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
