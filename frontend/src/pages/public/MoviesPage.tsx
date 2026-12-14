import React, { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Filter, SlidersHorizontal } from 'lucide-react';
import { movieApi } from '../../api/movieApi';
import { Movie, MovieStatus } from '../../types';
import { MovieCard } from '../../components/movies/MovieCard';
import { LoadingSkeleton } from '../../components/common/LoadingSkeleton';
import { EmptyState } from '../../components/common/EmptyState';

const LANGUAGES = ['All', 'Telugu', 'Hindi', 'Tamil', 'Malayalam', 'Kannada', 'English'];
const GENRES = ['All', 'Action', 'Thriller', 'Sci-Fi', 'Drama', 'Comedy', 'Romance', 'Mythology'];
const CERTIFICATIONS = ['All', 'U', 'UA', 'A'];

export const MoviesPage: React.FC = () => {
  const [searchParams, setSearchParams] = useSearchParams();
  const initialStatus = (searchParams.get('status') as MovieStatus) || '';

  const [status, setStatus] = useState<string>(initialStatus);
  const [language, setLanguage] = useState<string>('All');
  const [genre, setGenre] = useState<string>('All');
  const [certification, setCertification] = useState<string>('All');
  const [sortBy, setSortBy] = useState<string>('rating');
  const [movies, setMovies] = useState<Movie[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setStatus(searchParams.get('status') || '');
  }, [searchParams]);

  useEffect(() => {
    setLoading(true);
    movieApi
      .getMovies({
        status: status ? (status as MovieStatus) : undefined,
        language: language === 'All' ? undefined : language,
        genre: genre === 'All' ? undefined : genre,
        certification: certification === 'All' ? undefined : certification,
        sortBy,
        sortDir: sortBy === 'title' ? 'asc' : 'desc',
        size: 50,
      })
      .then((res) => setMovies(res.content))
      .finally(() => setLoading(false));
  }, [status, language, genre, certification, sortBy]);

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
            Filter by language, genre, certification, or sort by rating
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
      <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-4 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div>
          <label className="text-xs font-semibold text-slate-400 flex items-center gap-1.5 mb-1.5">
            <Filter className="w-3.5 h-3.5 text-cinema-red" /> Language
          </label>
          <select
            value={language}
            onChange={(e) => setLanguage(e.target.value)}
            className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-sm text-white focus:outline-none focus:border-cinema-red"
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
            className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-sm text-white focus:outline-none focus:border-cinema-red"
          >
            {GENRES.map((g) => (
              <option key={g} value={g}>
                {g}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="text-xs font-semibold text-slate-400 mb-1.5 block">Certification</label>
          <select
            value={certification}
            onChange={(e) => setCertification(e.target.value)}
            className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-sm text-white focus:outline-none focus:border-cinema-red"
          >
            {CERTIFICATIONS.map((c) => (
              <option key={c} value={c}>
                {c}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="text-xs font-semibold text-slate-400 flex items-center gap-1.5 mb-1.5">
            <SlidersHorizontal className="w-3.5 h-3.5 text-cinema-red" /> Sort By
          </label>
          <select
            value={sortBy}
            onChange={(e) => setSortBy(e.target.value)}
            className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-sm text-white focus:outline-none focus:border-cinema-red"
          >
            <option value="rating">Highest Rating</option>
            <option value="releaseDate">Latest Release</option>
            <option value="title">Title (A–Z)</option>
          </select>
        </div>
      </div>

      {loading ? (
        <LoadingSkeleton count={10} />
      ) : movies.length === 0 ? (
        <EmptyState
          title="No movies match your filters"
          description="Try clearing some language, genre, or certification filters to discover more movies."
          action={
            <button
              onClick={() => {
                setLanguage('All');
                setGenre('All');
                setCertification('All');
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
