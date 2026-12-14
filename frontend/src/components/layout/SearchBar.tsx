import React, { useEffect, useRef, useState } from 'react';
import { Film, MapPin, Search, User, Globe } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { movieApi } from '../../api/movieApi';
import { useCity } from '../../context/CityContext';
import { GlobalSearchResponse } from '../../types';

export const SearchBar: React.FC<{ initialQuery?: string; className?: string }> = ({
  initialQuery = '',
  className = '',
}) => {
  const [query, setQuery] = useState(initialQuery);
  const [suggestions, setSuggestions] = useState<GlobalSearchResponse | null>(null);
  const [open, setOpen] = useState(false);
  const { selectedCity } = useCity();
  const navigate = useNavigate();
  const boxRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const onOutside = (e: MouseEvent) => {
      if (boxRef.current && !boxRef.current.contains(e.target as Node)) {
        setOpen(false);
      }
    };
    document.addEventListener('mousedown', onOutside);
    return () => document.removeEventListener('mousedown', onOutside);
  }, []);

  useEffect(() => {
    const trimmed = query.trim();
    if (trimmed.length < 2) {
      setSuggestions(null);
      return;
    }
    const timer = setTimeout(() => {
      movieApi
        .globalSearch(trimmed, selectedCity?.id)
        .then((res) => {
          setSuggestions(res);
          setOpen(true);
        })
        .catch(() => setSuggestions(null));
    }, 220);
    return () => clearTimeout(timer);
  }, [query, selectedCity?.id]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setOpen(false);
    const trimmed = query.trim();
    if (trimmed) {
      navigate(`/search?q=${encodeURIComponent(trimmed)}`);
    } else {
      navigate('/movies');
    }
  };

  const hasAny =
    suggestions &&
    (suggestions.movies.length > 0 ||
      suggestions.theatres.length > 0 ||
      suggestions.matchedActors.length > 0 ||
      suggestions.matchedLanguages.length > 0);

  return (
    <div ref={boxRef} className={`relative ${className}`}>
      <form onSubmit={handleSubmit} className="relative">
        <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
        <input
          type="text"
          value={query}
          onFocus={() => suggestions && setOpen(true)}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Search movies, theatres, actors, languages..."
          className="w-full bg-cinema-elevated/90 border border-cinema-border rounded-full pl-10 pr-4 py-2 text-sm text-white placeholder-slate-400 focus:outline-none focus:border-cinema-red transition"
        />
      </form>

      {open && suggestions && (
        <div className="absolute left-0 right-0 mt-2 rounded-2xl bg-cinema-surface border border-cinema-border shadow-2xl overflow-hidden z-50 max-h-96 overflow-y-auto">
          {!hasAny ? (
            <div className="p-4 text-xs text-slate-400 text-center">
              No matches found for &ldquo;{query}&rdquo;
            </div>
          ) : (
            <div className="divide-y divide-cinema-border/60 text-xs">
              {suggestions.movies.slice(0, 4).map((m) => (
                <button
                  key={`m-${m.id}`}
                  type="button"
                  onClick={() => {
                    setOpen(false);
                    navigate(`/movies/${m.id}`);
                  }}
                  className="w-full px-4 py-2.5 flex items-center justify-between hover:bg-cinema-elevated text-left"
                >
                  <span className="flex items-center gap-2.5 text-white font-semibold">
                    <Film className="w-3.5 h-3.5 text-cinema-red shrink-0" />
                    {m.title}
                  </span>
                  <span className="text-slate-400">{m.language.split(',')[0]}</span>
                </button>
              ))}

              {suggestions.theatres.slice(0, 3).map((t) => (
                <button
                  key={`t-${t.id}`}
                  type="button"
                  onClick={() => {
                    setOpen(false);
                    navigate(`/theatres/${t.id}`);
                  }}
                  className="w-full px-4 py-2.5 flex items-center justify-between hover:bg-cinema-elevated text-left"
                >
                  <span className="flex items-center gap-2.5 text-slate-200 font-medium">
                    <MapPin className="w-3.5 h-3.5 text-emerald-400 shrink-0" />
                    {t.name}
                  </span>
                  <span className="text-slate-400">{t.cityName}</span>
                </button>
              ))}

              {suggestions.matchedActors.slice(0, 3).map((actor) => (
                <button
                  key={`a-${actor}`}
                  type="button"
                  onClick={() => {
                    setOpen(false);
                    navigate(`/search?q=${encodeURIComponent(actor)}`);
                  }}
                  className="w-full px-4 py-2.5 flex items-center justify-between hover:bg-cinema-elevated text-left"
                >
                  <span className="flex items-center gap-2.5 text-slate-200">
                    <User className="w-3.5 h-3.5 text-amber-400 shrink-0" />
                    {actor}
                  </span>
                  <span className="text-slate-500">Actor / Cast</span>
                </button>
              ))}

              {suggestions.matchedLanguages.slice(0, 2).map((lang) => (
                <button
                  key={`l-${lang}`}
                  type="button"
                  onClick={() => {
                    setOpen(false);
                    navigate(`/movies?language=${encodeURIComponent(lang)}`);
                  }}
                  className="w-full px-4 py-2.5 flex items-center justify-between hover:bg-cinema-elevated text-left"
                >
                  <span className="flex items-center gap-2.5 text-slate-200">
                    <Globe className="w-3.5 h-3.5 text-sky-400 shrink-0" />
                    {lang} Movies
                  </span>
                  <span className="text-slate-500">Language</span>
                </button>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
};
