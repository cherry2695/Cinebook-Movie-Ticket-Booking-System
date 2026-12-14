import React, { useEffect, useState } from 'react';
import { useSearchParams, Link } from 'react-router-dom';
import { movieApi } from '../../api/movieApi';
import { Movie } from '../../types';
import { MovieCard } from '../../components/movies/MovieCard';
import { LoadingSkeleton } from '../../components/common/LoadingSkeleton';
import { EmptyState } from '../../components/common/EmptyState';

export const SearchResultsPage: React.FC = () => {
  const [searchParams] = useSearchParams();
  const q = searchParams.get('q') || '';
  const [movies, setMovies] = useState<Movie[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    movieApi
      .searchMovies({ q, size: 40 })
      .then((res) => setMovies(res.content))
      .finally(() => setLoading(false));
  }, [q]);

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-white">
          Search results {q ? `for "${q}"` : ''}
        </h1>
        <p className="text-sm text-slate-400 mt-1">{movies.length} matching titles found</p>
      </div>

      {loading ? (
        <LoadingSkeleton count={5} />
      ) : movies.length === 0 ? (
        <EmptyState
          title="No matching movies found"
          description="Try searching by another movie title, language (Hindi, Telugu, Tamil), genre, or actor."
          action={
            <Link to="/movies" className="px-4 py-2 rounded-xl bg-cinema-red text-sm font-bold text-white">
              Browse All Movies
            </Link>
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
