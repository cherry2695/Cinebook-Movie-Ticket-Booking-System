import React, { useEffect, useState } from 'react';
import { MapPin, Search } from 'lucide-react';
import { cityTheatreApi } from '../../api/cityTheatreApi';
import { useCity } from '../../context/CityContext';
import { Theatre, TheatreType } from '../../types';
import { TheatreCard } from '../../components/booking/TheatreCard';
import { LoadingSkeleton } from '../../components/common/LoadingSkeleton';
import { EmptyState } from '../../components/common/EmptyState';

export const TheatresPage: React.FC = () => {
  const { selectedCity, setCityModalOpen } = useCity();
  const [theatres, setTheatres] = useState<Theatre[]>([]);
  const [typeFilter, setTypeFilter] = useState<'ALL' | TheatreType>('ALL');
  const [searchTerm, setSearchTerm] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    cityTheatreApi
      .getTheatres(selectedCity?.id)
      .then(setTheatres)
      .finally(() => setLoading(false));
  }, [selectedCity?.id]);

  const multiplexCount = theatres.filter((t) => t.theatreType === 'MULTIPLEX').length;
  const singleScreenCount = theatres.filter((t) => t.theatreType === 'SINGLE_SCREEN').length;

  const filtered = theatres.filter((t) => {
    if (typeFilter !== 'ALL' && t.theatreType !== typeFilter) return false;
    if (!searchTerm.trim()) return true;
    const q = searchTerm.trim().toLowerCase();
    return (
      t.name.toLowerCase().includes(q) ||
      t.address.toLowerCase().includes(q) ||
      (t.locality || '').toLowerCase().includes(q)
    );
  });

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-extrabold text-white">
            Cinemas in {selectedCity?.name || 'Hyderabad'}
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            {theatres.length} verified operational theatres ({multiplexCount} Multiplexes •{' '}
            {singleScreenCount} Single-Screen Theatres)
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          {(['ALL', 'MULTIPLEX', 'SINGLE_SCREEN'] as const).map((t) => (
            <button
              key={t}
              onClick={() => setTypeFilter(t)}
              className={`px-3.5 py-2 rounded-xl text-xs font-bold border transition ${
                typeFilter === t
                  ? 'bg-cinema-red border-cinema-red text-white'
                  : 'bg-cinema-surface border-cinema-border text-slate-300'
              }`}
            >
              {t === 'ALL'
                ? `All (${theatres.length})`
                : t === 'MULTIPLEX'
                ? `Multiplexes (${multiplexCount})`
                : `Single Screens (${singleScreenCount})`}
            </button>
          ))}
          <button
            onClick={() => setCityModalOpen(true)}
            className="px-3.5 py-2 rounded-xl bg-cinema-elevated border border-cinema-border text-xs font-semibold text-white flex items-center gap-1.5"
          >
            <MapPin className="w-3.5 h-3.5 text-cinema-red" /> Switch City
          </button>
        </div>
      </div>

      <div className="relative max-w-md">
        <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
        <input
          type="text"
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          placeholder="Filter by theatre name or locality (e.g. Miyapur, RTC X Roads, Gachibowli)..."
          className="w-full bg-cinema-surface border border-cinema-border rounded-xl pl-10 pr-4 py-2.5 text-sm text-white placeholder-slate-400 focus:outline-none focus:border-cinema-red"
        />
      </div>

      {loading ? (
        <LoadingSkeleton count={4} variant="list" />
      ) : filtered.length === 0 ? (
        <EmptyState
          title="No theatres match your filter"
          description="Try clearing the search box or switching between Multiplexes and Single Screens."
        />
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
          {filtered.map((t) => (
            <TheatreCard key={t.id} theatre={t} />
          ))}
        </div>
      )}
    </div>
  );
};
