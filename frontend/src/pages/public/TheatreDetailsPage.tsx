import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft, ExternalLink, MapPin, Monitor, Phone, Sparkles } from 'lucide-react';
import { cityTheatreApi } from '../../api/cityTheatreApi';
import { TheatreMoviesResponse } from '../../types';
import { TheatreImage } from '../../components/common/TheatreImage';
import { MovieImage } from '../../components/common/MovieImage';
import { ShowtimeCard } from '../../components/booking/ShowtimeCard';
import { EmptyState } from '../../components/common/EmptyState';

type TimeSlotPeriod = 'ALL' | 'MORNING' | 'AFTERNOON' | 'EVENING' | 'NIGHT';

export const TheatreDetailsPage: React.FC = () => {
  const { theatreId } = useParams<{ theatreId: string }>();
  const id = Number(theatreId);
  const navigate = useNavigate();

  const [data, setData] = useState<TheatreMoviesResponse | null>(null);
  const [selectedDate, setSelectedDate] = useState<string>('');
  const [period, setPeriod] = useState<TimeSlotPeriod>('ALL');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!id) return;
    setLoading(true);
    cityTheatreApi
      .getTheatreMovies(id)
      .then((res) => {
        setData(res);
        const allDates = Array.from(
          new Set(res.movies.flatMap((m) => m.shows.map((s) => s.showDate)))
        ).sort();
        if (allDates.length > 0) setSelectedDate(allDates[0]);
      })
      .finally(() => setLoading(false));
  }, [id]);

  if (loading || !data) {
    return (
      <div className="max-w-6xl mx-auto px-4 py-12">
        <div className="h-72 rounded-3xl bg-cinema-surface animate-pulse" />
      </div>
    );
  }

  const { theatre, movies } = data;
  const allDates = Array.from(new Set(movies.flatMap((m) => m.shows.map((s) => s.showDate)))).sort();
  const activeDate = allDates.includes(selectedDate) ? selectedDate : allDates[0] || '';

  const matchesPeriod = (startTime: string) => {
    if (period === 'ALL') return true;
    const hour = Number(startTime.split(':')[0]);
    if (period === 'MORNING') return hour < 12;
    if (period === 'AFTERNOON') return hour >= 12 && hour < 16;
    if (period === 'EVENING') return hour >= 16 && hour < 20;
    return hour >= 20;
  };

  const filteredMovies = movies
    .map((m) => ({
      movie: m.movie,
      shows: m.shows.filter((s) => (!activeDate || s.showDate === activeDate) && matchesPeriod(s.startTime)),
    }))
    .filter((m) => m.shows.length > 0);

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <Link
        to="/cinemas"
        className="inline-flex items-center gap-1.5 text-sm text-slate-400 hover:text-white"
      >
        <ArrowLeft className="w-4 h-4" /> All Cinemas in {theatre.cityName}
      </Link>

      {/* Theatre Header */}
      <div className="rounded-3xl bg-cinema-surface border border-cinema-border overflow-hidden grid grid-cols-1 md:grid-cols-3">
        <div className="h-56 md:h-auto relative">
          <TheatreImage src={theatre.imageUrl} alt={theatre.name} />
          <span
            className={`absolute top-4 left-4 px-3 py-1 rounded-full text-xs font-extrabold uppercase ${
              theatre.theatreType === 'MULTIPLEX'
                ? 'bg-cinema-red text-white'
                : 'bg-amber-500 text-black'
            }`}
          >
            {theatre.theatreType === 'MULTIPLEX' ? 'Multiplex' : 'Single Screen'}
          </span>
        </div>

        <div className="md:col-span-2 p-6 sm:p-8 space-y-4">
          <div>
            <p className="text-xs font-bold uppercase tracking-wider text-cinema-red">
              {theatre.cityName}, {theatre.state}
            </p>
            <h1 className="text-2xl sm:text-3xl font-extrabold text-white mt-1">{theatre.name}</h1>
            <p className="text-sm text-slate-300 mt-2 flex items-start gap-2">
              <MapPin className="w-4 h-4 text-cinema-red shrink-0 mt-0.5" />
              <span>{theatre.address}</span>
            </p>
          </div>

          <div className="flex flex-wrap gap-2">
            {theatre.facilities.split(',').map((fac) => (
              <span
                key={fac.trim()}
                className="inline-flex items-center gap-1 px-3 py-1 rounded-full bg-cinema-elevated border border-cinema-border text-xs text-slate-200"
              >
                <Sparkles className="w-3.5 h-3.5 text-amber-400" />
                {fac.trim()}
              </span>
            ))}
          </div>

          <div className="flex flex-wrap items-center gap-4 pt-2 text-xs text-slate-300">
            <span className="inline-flex items-center gap-1.5">
              <Monitor className="w-4 h-4 text-cinema-red" />
              {theatre.totalScreens} {theatre.totalScreens === 1 ? 'Screen' : 'Screens'}
            </span>
            <span className="inline-flex items-center gap-1.5">
              <Phone className="w-4 h-4 text-cinema-red" />
              {theatre.contactInfo}
            </span>
            {theatre.googleMapsUrl && (
              <a
                href={theatre.googleMapsUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl bg-sky-500/15 border border-sky-500/40 text-sky-300 font-bold hover:bg-sky-500/25 transition"
              >
                Open Google Maps Directions <ExternalLink className="w-3.5 h-3.5" />
              </a>
            )}
          </div>
        </div>
      </div>

      {/* Date & Time-of-Day Controls */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="flex flex-wrap gap-2">
          {allDates.map((d) => (
            <button
              key={d}
              onClick={() => setSelectedDate(d)}
              className={`px-4 py-2 rounded-xl text-xs font-bold border transition ${
                activeDate === d
                  ? 'bg-cinema-red border-cinema-red text-white'
                  : 'bg-cinema-surface border-cinema-border text-slate-300'
              }`}
            >
              {d}
            </button>
          ))}
        </div>

        <div className="flex flex-wrap gap-1.5 bg-cinema-surface border border-cinema-border p-1 rounded-xl">
          {(['ALL', 'MORNING', 'AFTERNOON', 'EVENING', 'NIGHT'] as TimeSlotPeriod[]).map((p) => (
            <button
              key={p}
              onClick={() => setPeriod(p)}
              className={`px-3 py-1.5 rounded-lg text-xs font-bold transition ${
                period === p ? 'bg-cinema-red text-white' : 'text-slate-300 hover:text-white'
              }`}
            >
              {p}
            </button>
          ))}
        </div>
      </div>

      {/* Movies & Verified Showtimes */}
      {filteredMovies.length === 0 ? (
        <EmptyState
          title="No verified shows for this filter"
          description="Try selecting another date or switching the Morning/Afternoon/Evening/Night time filter."
        />
      ) : (
        <div className="space-y-4">
          {filteredMovies.map(({ movie, shows }) => (
            <div
              key={movie.id}
              className="rounded-2xl bg-cinema-surface border border-cinema-border p-5 flex flex-col sm:flex-row gap-5"
            >
              <Link
                to={`/movies/${movie.id}`}
                className="w-24 aspect-[2/3] rounded-xl overflow-hidden border border-cinema-border shrink-0"
              >
                <MovieImage src={movie.posterUrl} alt={movie.title} />
              </Link>
              <div className="flex-1 space-y-3">
                <div>
                  <Link
                    to={`/movies/${movie.id}`}
                    className="text-lg font-extrabold text-white hover:text-cinema-red transition"
                  >
                    {movie.title}
                  </Link>
                  <p className="text-xs text-slate-400">
                    {movie.language} • {movie.genre} • {movie.certification} • {movie.durationMinutes}m
                  </p>
                </div>
                <div className="flex flex-wrap gap-3">
                  {shows.map((s) => (
                    <div key={s.id} className="space-y-1">
                      <ShowtimeCard
                        show={s}
                        onSelect={(selected) => navigate(`/book/show/${selected.id}/seats`)}
                      />
                      <div className="text-[10px] text-slate-400 text-center">{s.screenName}</div>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
