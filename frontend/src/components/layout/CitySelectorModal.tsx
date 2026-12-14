import React, { useState } from 'react';
import { MapPin, Search, X, Check } from 'lucide-react';
import { useCity } from '../../context/CityContext';

export const CitySelectorModal: React.FC = () => {
  const { cities, selectedCity, setSelectedCity, isCityModalOpen, setCityModalOpen } = useCity();
  const [search, setSearch] = useState('');

  if (!isCityModalOpen) return null;

  const filtered = cities.filter(
    (c) =>
      c.name.toLowerCase().includes(search.toLowerCase()) ||
      c.state.toLowerCase().includes(search.toLowerCase()) ||
      c.regionGroup.toLowerCase().includes(search.toLowerCase())
  );

  const metroCities = filtered.filter((c) => c.regionGroup !== 'Andhra Pradesh');
  const apCities = filtered.filter((c) => c.regionGroup === 'Andhra Pradesh');

  return (
    <div className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="w-full max-w-2xl rounded-2xl bg-cinema-surface border border-cinema-border shadow-2xl overflow-hidden">
        <div className="flex items-center justify-between px-6 py-4 border-b border-cinema-border">
          <div className="flex items-center gap-2">
            <MapPin className="w-5 h-5 text-cinema-red" />
            <h2 className="text-lg font-bold text-white">Select Your City / Region</h2>
          </div>
          <button
            onClick={() => setCityModalOpen(false)}
            className="p-1.5 rounded-lg text-slate-400 hover:text-white hover:bg-cinema-elevated transition"
            aria-label="Close city selector"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="p-6 space-y-6 max-h-[80vh] overflow-y-auto">
          <div className="relative">
            <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Search Hyderabad, Chennai, Bengaluru, Vijayawada, Visakhapatnam, Guntur, Tirupati, Mumbai..."
              className="w-full bg-cinema-elevated border border-cinema-border rounded-xl pl-10 pr-4 py-2.5 text-sm text-white placeholder-slate-400 focus:outline-none focus:border-cinema-red"
            />
          </div>

          {metroCities.length > 0 && (
            <div className="space-y-2.5">
              <h3 className="text-xs font-bold uppercase tracking-wider text-slate-400">
                Major Metro Cities
              </h3>
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
                {metroCities.map((city) => {
                  const active = selectedCity?.id === city.id;
                  return (
                    <button
                      key={city.id}
                      onClick={() => setSelectedCity(city)}
                      className={`flex items-center justify-between px-3.5 py-3 rounded-xl border text-left transition ${
                        active
                          ? 'bg-cinema-red/15 border-cinema-red text-white'
                          : 'bg-cinema-elevated border-cinema-border text-slate-300 hover:border-slate-500 hover:text-white'
                      }`}
                    >
                      <div>
                        <div className="font-bold text-sm">{city.name}</div>
                        <div className="text-[11px] text-slate-400">{city.state}</div>
                      </div>
                      {active && <Check className="w-4 h-4 text-cinema-red shrink-0" />}
                    </button>
                  );
                })}
              </div>
            </div>
          )}

          {apCities.length > 0 && (
            <div className="space-y-2.5">
              <h3 className="text-xs font-bold uppercase tracking-wider text-amber-400">
                Andhra Pradesh Cities
              </h3>
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
                {apCities.map((city) => {
                  const active = selectedCity?.id === city.id;
                  return (
                    <button
                      key={city.id}
                      onClick={() => setSelectedCity(city)}
                      className={`flex items-center justify-between px-3.5 py-3 rounded-xl border text-left transition ${
                        active
                          ? 'bg-cinema-red/15 border-cinema-red text-white'
                          : 'bg-cinema-elevated border-cinema-border text-slate-300 hover:border-slate-500 hover:text-white'
                      }`}
                    >
                      <div>
                        <div className="font-bold text-sm">{city.name}</div>
                        <div className="text-[11px] text-slate-400">Andhra Pradesh</div>
                      </div>
                      {active && <Check className="w-4 h-4 text-cinema-red shrink-0" />}
                    </button>
                  );
                })}
              </div>
            </div>
          )}

          {filtered.length === 0 && (
            <p className="text-center text-sm text-slate-400 py-4">No matching cities found.</p>
          )}
        </div>
      </div>
    </div>
  );
};
