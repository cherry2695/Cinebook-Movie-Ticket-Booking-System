import React from 'react';
import { Link } from 'react-router-dom';
import { ExternalLink, Film, MapPin, Monitor, Sparkles } from 'lucide-react';
import { Theatre } from '../../types';
import { TheatreImage } from '../common/TheatreImage';

export const TheatreCard: React.FC<{ theatre: Theatre }> = ({ theatre }) => {
  return (
    <div className="rounded-2xl bg-cinema-surface border border-cinema-border overflow-hidden hover:border-slate-500 transition flex flex-col sm:flex-row">
      <div className="sm:w-44 h-40 sm:h-auto shrink-0 relative">
        <TheatreImage src={theatre.imageUrl} alt={theatre.name} />
        <span
          className={`absolute top-2.5 left-2.5 px-2.5 py-0.5 rounded-full text-[10px] font-extrabold uppercase tracking-wider ${
            theatre.theatreType === 'MULTIPLEX'
              ? 'bg-cinema-red text-white'
              : 'bg-amber-500 text-black'
          }`}
        >
          {theatre.theatreType === 'MULTIPLEX' ? 'Multiplex' : 'Single Screen'}
        </span>
      </div>

      <div className="p-5 flex-1 flex flex-col justify-between gap-4">
        <div className="space-y-2">
          <div className="flex flex-wrap items-start justify-between gap-2">
            <div>
              <Link to={`/theatres/${theatre.id}`}>
                <h3 className="text-base font-bold text-white hover:text-cinema-red transition">
                  {theatre.name}
                </h3>
              </Link>
              <p className="text-xs text-slate-400 mt-1 flex items-start gap-1.5">
                <MapPin className="w-3.5 h-3.5 text-cinema-red shrink-0 mt-0.5" />
                <span>{theatre.address}</span>
              </p>
            </div>
            <span className="px-2.5 py-1 rounded-lg bg-cinema-elevated border border-cinema-border text-xs font-semibold text-slate-200 flex items-center gap-1 shrink-0">
              <Monitor className="w-3.5 h-3.5 text-cinema-red" />
              {theatre.totalScreens} {theatre.totalScreens === 1 ? 'Screen' : 'Screens'}
            </span>
          </div>

          <div className="flex flex-wrap gap-1.5 pt-1">
            {theatre.facilities
              .split(',')
              .slice(0, 3)
              .map((fac) => (
                <span
                  key={fac.trim()}
                  className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-white/5 border border-white/10 text-[11px] text-slate-300"
                >
                  <Sparkles className="w-3 h-3 text-amber-400" />
                  {fac.trim()}
                </span>
              ))}
          </div>
        </div>

        <div className="flex flex-wrap items-center justify-between gap-3 pt-2 border-t border-cinema-border/60">
          <div className="flex items-center gap-3 text-xs text-slate-300">
            <span className="inline-flex items-center gap-1">
              <Film className="w-3.5 h-3.5 text-emerald-400" />
              {theatre.availableMoviesCount ?? 0} Movies Screening
            </span>
            {theatre.googleMapsUrl && (
              <a
                href={theatre.googleMapsUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center gap-1 text-sky-400 hover:text-sky-300 font-medium"
              >
                Maps <ExternalLink className="w-3 h-3" />
              </a>
            )}
          </div>

          <Link
            to={`/theatres/${theatre.id}`}
            className="px-4 py-2 rounded-xl bg-cinema-red hover:bg-cinema-red-hover text-xs font-bold text-white transition"
          >
            View Showtimes
          </Link>
        </div>
      </div>
    </div>
  );
};
