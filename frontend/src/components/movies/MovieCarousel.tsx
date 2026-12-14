import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ChevronLeft, ChevronRight, Play, Star, Ticket } from 'lucide-react';
import { Movie } from '../../types';
import { ImageWithFallback } from '../common/ImageWithFallback';

export const MovieCarousel: React.FC<{ movies: Movie[] }> = ({ movies }) => {
  const [index, setIndex] = useState(0);

  useEffect(() => {
    if (movies.length <= 1) return;
    const timer = setInterval(() => {
      setIndex((prev) => (prev + 1) % movies.length);
    }, 6000);
    return () => clearInterval(timer);
  }, [movies.length]);

  if (movies.length === 0) return null;
  const movie = movies[index];

  return (
    <div className="relative rounded-3xl overflow-hidden border border-cinema-border bg-cinema-surface shadow-2xl">
      <div className="relative h-[380px] sm:h-[440px] lg:h-[480px]">
        <ImageWithFallback
          src={movie.bannerUrl}
          alt={movie.title}
          fallbackSrc="/images/banners/solaris-horizon.svg"
          className="w-full h-full object-cover"
        />
        <div className="absolute inset-0 bg-gradient-to-r from-[#0B0E14] via-[#0B0E14]/80 to-transparent" />
        <div className="absolute inset-0 bg-gradient-to-t from-[#0B0E14] via-transparent to-transparent" />

        <div className="absolute inset-0 flex items-center">
          <div className="max-w-2xl px-6 sm:px-12 space-y-4">
            <div className="flex flex-wrap items-center gap-2">
              <span className="px-3 py-1 rounded-full bg-cinema-red text-xs font-bold uppercase tracking-wider text-white">
                {movie.status === 'NOW_SHOWING' ? 'Now Showing' : 'Coming Soon'}
              </span>
              <span className="px-3 py-1 rounded-full bg-white/10 backdrop-blur-sm text-xs font-semibold text-slate-200">
                {movie.language} • {movie.certification}
              </span>
              <span className="flex items-center gap-1 px-2.5 py-1 rounded-full bg-amber-500/20 border border-amber-400/30 text-amber-300 text-xs font-bold">
                <Star className="w-3.5 h-3.5 fill-amber-400 text-amber-400" />
                {Number(movie.rating).toFixed(1)}/10
              </span>
            </div>

            <h1 className="text-3xl sm:text-5xl font-extrabold text-white tracking-tight leading-tight">
              {movie.title}
            </h1>

            <p className="text-sm sm:text-base text-slate-300 line-clamp-2 sm:line-clamp-3 max-w-xl">
              {movie.description}
            </p>

            <div className="flex flex-wrap items-center gap-3 pt-2">
              <Link
                to={movie.status === 'NOW_SHOWING' ? `/book/movie/${movie.id}` : `/movies/${movie.id}`}
                className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-cinema-red hover:bg-cinema-red-hover text-white font-bold text-sm shadow-lg shadow-cinema-red/30 transition"
              >
                <Ticket className="w-4 h-4" />
                {movie.status === 'NOW_SHOWING' ? 'Book Tickets' : 'Explore Movie'}
              </Link>
              <Link
                to={`/movies/${movie.id}`}
                className="inline-flex items-center gap-2 px-5 py-3 rounded-xl bg-white/10 hover:bg-white/20 backdrop-blur-sm text-white font-semibold text-sm border border-white/15 transition"
              >
                <Play className="w-4 h-4" />
                Details &amp; Trailer
              </Link>
            </div>
          </div>
        </div>

        {movies.length > 1 && (
          <>
            <button
              onClick={() => setIndex((prev) => (prev - 1 + movies.length) % movies.length)}
              className="absolute left-3 top-1/2 -translate-y-1/2 p-2.5 rounded-full bg-black/50 hover:bg-black/80 text-white border border-white/10 transition"
              aria-label="Previous slide"
            >
              <ChevronLeft className="w-5 h-5" />
            </button>
            <button
              onClick={() => setIndex((prev) => (prev + 1) % movies.length)}
              className="absolute right-3 top-1/2 -translate-y-1/2 p-2.5 rounded-full bg-black/50 hover:bg-black/80 text-white border border-white/10 transition"
              aria-label="Next slide"
            >
              <ChevronRight className="w-5 h-5" />
            </button>
            <div className="absolute bottom-4 left-1/2 -translate-x-1/2 flex items-center gap-2">
              {movies.map((m, idx) => (
                <button
                  key={m.id}
                  onClick={() => setIndex(idx)}
                  className={`h-2 rounded-full transition-all ${
                    idx === index ? 'w-7 bg-cinema-red' : 'w-2 bg-white/40 hover:bg-white/70'
                  }`}
                  aria-label={`Go to slide ${idx + 1}`}
                />
              ))}
            </div>
          </>
        )}
      </div>
    </div>
  );
};
