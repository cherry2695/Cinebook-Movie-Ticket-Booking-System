import React, { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Filter, SlidersHorizontal } from 'lucide-react';
import { movieApi } from '../../api/movieApi';
import { useCity } from '../../context/CityContext';
import { Movie, MovieStatus } from '../../types';
import { MovieCard } from '../../components/movies/MovieCard';
import { LoadingSkeleton } from '../../components/common/LoadingSkeleton';
import { EmptyState } from '../../components/common/EmptyState';

const LANGUAGES = ['All', 'Telugu', 'Tamil', 'Kannada', 'Hindi', 'English', 'Malayalam'];
const GENRES = ['All', 'Action', 'Thriller', 'Sci-Fi', 'Drama', 'Comedy', 'Romance', 'Fantasy', 'Mythology', 'Animation'];
const FORMATS = ['All', '2D', '3D', 'IMAX'];

export const MoviesPage: React.FC = () => {
  const [searchParams, setSearchParams] = useSearchParams();
  const { selectedCity } = useCity();

  const [status, setStatus] = useState<string>(searchParams.get('status') || '');
  const [language, setLanguage] = useState<string>(searchParams.get('language') || 'All');
  const [genre, setGenre] = useState<string>('All');
  const [format, setFormat] = useState<string>('All');
  const [minRating, setMinRating] = useState<string>('');
  const [onlyCityShows, setOnlyCityShows] = useState<boolean>(false);
  const [sortBy, setSortBy] = useState<string>('rating');
  const [movies, setMovies] = useState<Movie[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setStatus(searchParams.get('status') || '');
    const langParam = searchParams.get('language');
    if (langParam) setLanguage(langParam);
  }, [searchParams]);

  useEffect(() => {
    setLoading(true);
    movieApi
      .getMovies({
        status: status ? (status as MovieStatus) : undefined,
        language: language === 'All' ? undefined : language,
        genre: genre === 'All' ? undefined : genre,
        format: format === 'All' ? undefined : format,
        minRating: minRating ? Number(minRating) : undefined,
        cityId: onlyCityShows && selectedCity ? selectedCity.id : undefined,
        sortBy,
        sortDir: sortBy === 'title' ? 'asc' : 'desc',
        size: 60,
      })
      .then((res) => setMovies(res.content))
      .finally(() => setLoading(false));
  }, [status, language, genre, format, minRating, onlyCityShows, selectedCity?.id, sortBy]);

  const updateStatusTab = (val: string) => {
    setStatus(val);
    if (val) {
      setSearchParams({ status: val });
    } else {
      setSearchParams({});
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-extrabold text-white tracking-tight">Explore Movies</h1>
          <p className="text-sm text-slate-400 mt-1">
            Filter verified listings by language, genre, format, rating, and city availability
          </p>
        </div>

        <div className="flex items-center gap-2 bg-cinema-surface border border-cinema-border p-1 rounded-xl">
          {[
            { label: 'All Movies', val: '' },
            { label: 'Now Showing', val: 'NOW_SHOWING' },
            { label: 'Coming Soon', val: 'COMING_SOON' },
          ].map((tab) => (
            <button
              key={tab.label}
              onClick={() => updateStatusTab(tab.val)}
              className={`px-3.5 py-1.5 rounded-lg text-xs font-bold transition ${
                status === tab.val ? 'bg-cinema-red text-white' : 'text-slate-300 hover:text-white'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>
      </div>

      {/* Filters Bar */}
      <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-4 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-6 gap-4">
        <div>
          <label className="text-xs font-semibold text-slate-400 flex items-center gap-1.5 mb-1.5">
            <Filter className="w-3.5 h-3.5 text-cinema-red" /> Language
          </label>
          <select
            value={language}
            onChange={(e) => setLanguage(e.target.value)}
            className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-sm text-white"
          >
            {LANGUAGES.map((l) => (
              <option key={l} value={l}>
                {l}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="text-xs font-semibold text-slate-400 mb-1.5 block">Genre</label>
          <select
            value={genre}
            onChange={(e) => setGenre(e.target.value)}
            className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-sm text-white"
          >
            {GENRES.map((g) => (
              <option key={g} value={g}>
                {g}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="text-xs font-semibold text-slate-400 mb-1.5 block">Format</label>
          <select
            value={format}
            onChange={(e) => setFormat(e.target.value)}
            className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-sm text-white"
          >
            {FORMATS.map((f) => (
              <option key={f} value={f}>
                {f}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="text-xs font-semibold text-slate-400 mb-1.5 block">Min Rating</label>
          <select
            value={minRating}
            onChange={(e) => setMinRating(e.target.value)}
            className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-sm text-white"
          >
            <option value="">Any</option>
            <option value="8.0">8.0+</option>
            <option value="8.5">8.5+</option>
            <option value="9.0">9.0+</option>
          </select>
        </div>

        <div>
          <label className="text-xs font-semibold text-slate-400 flex items-center gap-1.5 mb-1.5">
            <SlidersHorizontal className="w-3.5 h-3.5 text-cinema-red" /> Sort By
          </label>
          <select
            value={sortBy}
            onChange={(e) => setSortBy(e.target.value)}
            className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-sm text-white"
          >
            <option value="rating">Highest Rating</option>
            <option value="releaseDate">Latest Release</option>
            <option value="title">Title (A–Z)</option>
          </select>
        </div>

        <div className="flex items-end">
          <button
            type="button"
            onClick={() => setOnlyCityShows((v) => !v)}
            className={`w-full py-2 px-3 rounded-xl border text-xs font-bold transition ${
              onlyCityShows
                ? 'bg-cinema-red/20 border-cinema-red text-white'
                : 'bg-cinema-elevated border-cinema-border text-slate-300'
            }`}
          >
            {onlyCityShows ? `In ${selectedCity?.name || 'City'}` : 'All Cities'}
          </button>
        </div>
      </div>

      {loading ? (
        <LoadingSkeleton count={10} />
      ) : movies.length === 0 ? (
        <EmptyState
          title="No movies match your filters"
          description="Try clearing some language, genre, or format filters to discover more movies."
          action={
            <button
              onClick={() => {
                setLanguage('All');
                setGenre('All');
                setFormat('All');
                setMinRating('');
                setOnlyCityShows(false);
                updateStatusTab('');
              }}
              className="px-4 py-2 rounded-xl bg-cinema-red text-sm font-semibold text-white"
            >
              Reset Filters
            </button>
          }
        />
      ) : (
        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-5">
          {movies.map((m) => (
            <MovieCard key={m.id} movie={m} />
          ))}
        </div>
      )}
    </div>
  );
};
