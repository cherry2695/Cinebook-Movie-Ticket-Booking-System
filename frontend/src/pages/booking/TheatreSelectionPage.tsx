import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft, MapPin } from 'lucide-react';
import { movieApi } from '../../api/movieApi';
import { showSeatApi } from '../../api/showSeatApi';
import { useCity } from '../../context/CityContext';
import { Movie, Show } from '../../types';
import { ShowtimeCard } from '../../components/booking/ShowtimeCard';
import { LoadingSkeleton } from '../../components/common/LoadingSkeleton';
import { EmptyState } from '../../components/common/EmptyState';

export const TheatreSelectionPage: React.FC = () => {
  const { movieId } = useParams<{ movieId: string }>();
  const id = Number(movieId);
  const { selectedCity, setCityModalOpen } = useCity();
  const navigate = useNavigate();

  const [movie, setMovie] = useState<Movie | null>(null);
  const [shows, setShows] = useState<Show[]>([]);
  const [selectedDate, setSelectedDate] = useState<string>('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!id) return;
    setLoading(true);
    Promise.all([
      movieApi.getById(id),
      showSeatApi.getShowsByMovie(id, { cityId: selectedCity?.id }),
    ])
      .then(([m, list]) => {
        setMovie(m);
        setShows(list);
        if (list.length > 0) {
          setSelectedDate(list[0].showDate);
        }
      })
      .finally(() => setLoading(false));
  }, [id, selectedCity?.id]);

  const dates = Array.from(new Set(shows.map((s) => s.showDate))).sort();
  const activeDate = dates.includes(selectedDate) ? selectedDate : dates[0] || '';
  const filteredShows = shows.filter((s) => s.showDate === activeDate);

  const grouped = filteredShows.reduce<
    Record<number, { theatreName: string; address: string; shows: Show[] }>
  >((acc, s) => {
    if (!acc[s.theatreId]) {
      acc[s.theatreId] = { theatreName: s.theatreName, address: s.theatreAddress, shows: [] };
    }
    acc[s.theatreId].shows.push(s);
    return acc;
  }, {});

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <Link
        to={`/movies/${id}`}
        className="inline-flex items-center gap-1.5 text-sm text-slate-400 hover:text-white transition"
      >
        <ArrowLeft className="w-4 h-4" /> Back to Movie Details
      </Link>

      {movie && (
        <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <div className="flex items-center gap-2 mb-1">
              <span className="px-2 py-0.5 rounded bg-cinema-red text-[11px] font-bold text-white">
                {movie.certification}
              </span>
              <span className="text-xs text-slate-400">
                {movie.language} • {movie.genre} • {movie.durationMinutes} mins
              </span>
            </div>
            <h1 className="text-2xl sm:text-3xl font-extrabold text-white">{movie.title}</h1>
          </div>

          <button
            onClick={() => setCityModalOpen(true)}
            className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-cinema-elevated border border-cinema-border text-xs font-semibold text-slate-200 hover:border-slate-500 self-start sm:self-auto"
          >
            <MapPin className="w-4 h-4 text-cinema-red" />
            {selectedCity?.name || 'Select City'}
          </button>
        </div>
      )}

      {/* Date Selector */}
      {dates.length > 0 && (
        <div className="flex flex-wrap gap-2">
          {dates.map((d) => (
            <button
              key={d}
              onClick={() => setSelectedDate(d)}
              className={`px-4 py-2 rounded-xl text-xs font-bold border transition ${
                activeDate === d
                  ? 'bg-cinema-red border-cinema-red text-white shadow-md shadow-cinema-red/20'
                  : 'bg-cinema-surface border-cinema-border text-slate-300 hover:border-slate-500'
              }`}
            >
              {d}
            </button>
          ))}
        </div>
      )}

      {loading ? (
        <LoadingSkeleton count={3} variant="list" />
      ) : Object.keys(grouped).length === 0 ? (
        <EmptyState
          title={`No shows found in ${selectedCity?.name || 'this city'}`}
          description="Try switching to another city to view available showtimes for this movie."
          action={
            <button
              onClick={() => setCityModalOpen(true)}
              className="px-4 py-2 rounded-xl bg-cinema-red text-sm font-bold text-white"
            >
              Switch City
            </button>
          }
        />
      ) : (
        <div className="space-y-4">
          {Object.entries(grouped).map(([tId, g]) => (
            <div
              key={tId}
              className="rounded-2xl bg-cinema-surface border border-cinema-border p-5 space-y-4"
            >
              <div>
                <h2 className="text-lg font-bold text-white">{g.theatreName}</h2>
                <p className="text-xs text-slate-400">{g.address}</p>
              </div>
              <div className="flex flex-wrap gap-3">
                {g.shows.map((show) => (
                  <ShowtimeCard
                    key={show.id}
                    show={show}
                    onSelect={(s) => navigate(`/book/show/${s.id}/seats`)}
                  />
                ))}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
