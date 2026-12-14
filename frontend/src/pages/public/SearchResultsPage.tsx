import React, { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { Globe, User } from 'lucide-react';
import { movieApi } from '../../api/movieApi';
import { useCity } from '../../context/CityContext';
import { GlobalSearchResponse } from '../../types';
import { MovieCard } from '../../components/movies/MovieCard';
import { TheatreCard } from '../../components/booking/TheatreCard';
import { LoadingSkeleton } from '../../components/common/LoadingSkeleton';
import { EmptyState } from '../../components/common/EmptyState';

export const SearchResultsPage: React.FC = () => {
  const [searchParams] = useSearchParams();
  const q = searchParams.get('q') || '';
  const { selectedCity } = useCity();
  const [results, setResults] = useState<GlobalSearchResponse | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    movieApi
      .globalSearch(q, selectedCity?.id)
      .then(setResults)
      .finally(() => setLoading(false));
  }, [q, selectedCity?.id]);

  const totalCount =
    (results?.movies.length || 0) + (results?.theatres.length || 0);

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <div>
        <h1 className="text-2xl font-extrabold text-white">
          Search results {q ? `for "${q}"` : ''}
        </h1>
        <p className="text-sm text-slate-400 mt-1">
          {totalCount} matching movies &amp; theatres found
        </p>
      </div>

      {loading ? (
        <LoadingSkeleton count={5} />
      ) : !results || (results.movies.length === 0 && results.theatres.length === 0) ? (
        <EmptyState
          title="No matching movies or theatres found"
          description="Try searching by movie title, actor name (e.g. Naga Chaitanya, Vijay Sethupathi), language, or theatre name."
          action={
            <Link to="/movies" className="px-4 py-2 rounded-xl bg-cinema-red text-sm font-bold text-white">
              Browse All Movies
            </Link>
          }
        />
      ) : (
        <div className="space-y-10">
          {(results.matchedActors.length > 0 || results.matchedLanguages.length > 0) && (
            <div className="flex flex-wrap gap-2">
              {results.matchedLanguages.map((lang) => (
                <Link
                  key={lang}
                  to={`/movies?language=${encodeURIComponent(lang)}`}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sky-500/15 border border-sky-500/30 text-xs font-semibold text-sky-300"
                >
                  <Globe className="w-3.5 h-3.5" /> {lang} Movies
                </Link>
              ))}
              {results.matchedActors.map((actor) => (
                <span
                  key={actor}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-amber-500/15 border border-amber-500/30 text-xs font-semibold text-amber-300"
                >
                  <User className="w-3.5 h-3.5" /> {actor}
                </span>
              ))}
            </div>
          )}

          {results.movies.length > 0 && (
            <div className="space-y-4">
              <h2 className="text-xl font-bold text-white">Movies ({results.movies.length})</h2>
              <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-5">
                {results.movies.map((m) => (
                  <MovieCard key={m.id} movie={m} />
                ))}
              </div>
            </div>
          )}

          {results.theatres.length > 0 && (
            <div className="space-y-4">
              <h2 className="text-xl font-bold text-white">
                Theatres in {selectedCity?.name || 'All Cities'} ({results.theatres.length})
              </h2>
              <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
                {results.theatres.map((t) => (
                  <TheatreCard key={t.id} theatre={t} />
                ))}
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
};
