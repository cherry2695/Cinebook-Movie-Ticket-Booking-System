import React from 'react';
import { Link } from 'react-router-dom';
import { Star, Clock } from 'lucide-react';
import { Movie } from '../../types';
import { ImageWithFallback } from '../common/ImageWithFallback';

export const MovieCard: React.FC<{ movie: Movie }> = ({ movie }) => {
  return (
    <div className="group rounded-2xl bg-cinema-surface border border-cinema-border overflow-hidden shadow-lg hover:shadow-cinema-red/10 hover:border-slate-600 transition-all duration-300 flex flex-col">
      <Link to={`/movies/${movie.id}`} className="relative aspect-[2/3] overflow-hidden block">
        <ImageWithFallback
          src={movie.posterUrl}
          alt={movie.title}
          className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
        />
        <div className="absolute inset-0 bg-gradient-to-t from-black/90 via-black/20 to-transparent" />
        <div className="absolute top-3 left-3 flex items-center gap-1.5">
          <span className="px-2 py-0.5 rounded-md bg-black/70 backdrop-blur-sm border border-white/15 text-[11px] font-semibold text-white">
            {movie.certification}
          </span>
          {movie.status === 'COMING_SOON' && (
            <span className="px-2 py-0.5 rounded-md bg-amber-500/90 text-[11px] font-bold text-black">
              COMING SOON
            </span>
          )}
        </div>
        <div className="absolute bottom-3 left-3 right-3 flex items-center justify-between text-xs">
          <span className="flex items-center gap-1 px-2 py-1 rounded-lg bg-black/75 backdrop-blur-sm text-amber-400 font-bold">
            <Star className="w-3.5 h-3.5 fill-amber-400" />
            {Number(movie.rating).toFixed(1)}
          </span>
          <span className="flex items-center gap-1 px-2 py-1 rounded-lg bg-black/75 backdrop-blur-sm text-slate-200">
            <Clock className="w-3 h-3" />
            {movie.durationMinutes}m
          </span>
        </div>
      </Link>

      <div className="p-4 flex-1 flex flex-col justify-between gap-3">
        <div>
          <Link to={`/movies/${movie.id}`}>
            <h3 className="font-bold text-white text-base leading-snug line-clamp-1 group-hover:text-cinema-red transition">
              {movie.title}
            </h3>
          </Link>
          <p className="text-xs text-slate-400 mt-1 line-clamp-1">{movie.genre}</p>
          <p className="text-xs text-slate-500 mt-0.5">{movie.language}</p>
        </div>

        <Link
          to={movie.status === 'NOW_SHOWING' ? `/book/movie/${movie.id}` : `/movies/${movie.id}`}
          className={`w-full py-2 rounded-xl text-center text-xs font-bold tracking-wide transition ${
            movie.status === 'NOW_SHOWING'
              ? 'bg-cinema-red hover:bg-cinema-red-hover text-white shadow-md shadow-cinema-red/20'
              : 'bg-cinema-elevated hover:bg-slate-700 text-slate-200 border border-cinema-border'
          }`}
        >
          {movie.status === 'NOW_SHOWING' ? 'Book Tickets' : 'View Details'}
        </Link>
      </div>
    </div>
  );
};
