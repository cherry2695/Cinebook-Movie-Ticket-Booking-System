import React, { useEffect, useState } from 'react';
import { Plus, Ban, X } from 'lucide-react';
import { adminApi } from '../../api/adminApi';
import { movieApi } from '../../api/movieApi';
import { extractApiErrorMessage } from '../../api/axiosClient';
import { Movie, Show, ShowFormat, Theatre } from '../../types';
import { AdminSidebar } from '../../components/admin/AdminSidebar';
import toast from 'react-hot-toast';

export const AdminShowsPage: React.FC = () => {
  const [shows, setShows] = useState<Show[]>([]);
  const [movies, setMovies] = useState<Movie[]>([]);
  const [theatres, setTheatres] = useState<Theatre[]>([]);
  const [modalOpen, setModalOpen] = useState(false);

  const [form, setForm] = useState({
    movieId: 0,
    theatreId: 0,
    screenId: 0,
    showDate: new Date().toISOString().slice(0, 10),
    startTime: '18:30',
    language: 'Hindi',
    format: '2D' as ShowFormat,
    silverPrice: 180,
    goldPrice: 280,
    premiumPrice: 420,
  });

  const loadAll = () => {
    Promise.all([adminApi.getShows(), movieApi.getMovies({ size: 100 }), adminApi.getTheatres()]).then(
      ([sh, mv, th]) => {
        setShows(sh);
        setMovies(mv.content);
        setTheatres(th);
        if (mv.content.length > 0 && th.length > 0) {
          setForm((prev) => ({
            ...prev,
            movieId: prev.movieId || mv.content[0].id,
            theatreId: prev.theatreId || th[0].id,
            screenId: prev.screenId || th[0].screens?.[0]?.id || 0,
            language: mv.content[0].language,
          }));
        }
      }
    );
  };

  useEffect(() => {
    loadAll();
  }, []);

  const selectedTheatre = theatres.find((t) => t.id === form.theatreId);
  const screens = selectedTheatre?.screens || [];

  const handleCreateShow = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await adminApi.createShow(form);
      toast.success('Show scheduled successfully');
      setModalOpen(false);
      loadAll();
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Failed to schedule show'));
    }
  };

  const handleCancelShow = async (id: number) => {
    if (!window.confirm('Cancel this showtime?')) return;
    try {
      await adminApi.cancelShow(id);
      toast.success('Show cancelled');
      loadAll();
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Failed to cancel show'));
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 flex flex-col lg:flex-row gap-8">
      <AdminSidebar />
      <div className="flex-1 space-y-6">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-extrabold text-white">Showtime Management</h1>
            <p className="text-xs text-slate-400">
              Schedule shows with automatic screen overlap prevention and tier pricing
            </p>
          </div>
          <button
            onClick={() => setModalOpen(true)}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-cinema-red hover:bg-cinema-red-hover text-xs font-bold text-white"
          >
            <Plus className="w-4 h-4" /> Schedule Show
          </button>
        </div>

        <div className="rounded-2xl bg-cinema-surface border border-cinema-border overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="text-slate-400 border-b border-cinema-border">
                <th className="p-4">Movie</th>
                <th className="p-4">Theatre / Screen</th>
                <th className="p-4">Date &amp; Time</th>
                <th className="p-4">Format</th>
                <th className="p-4">Pricing (S/G/P)</th>
                <th className="p-4">Status</th>
                <th className="p-4 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-cinema-border/60">
              {shows.slice(0, 60).map((s) => (
                <tr key={s.id} className="text-slate-200">
                  <td className="p-4 font-bold text-white">{s.movieTitle}</td>
                  <td className="p-4">
                    <div>{s.theatreName}</div>
                    <div className="text-slate-400">{s.screenName}</div>
                  </td>
                  <td className="p-4">
                    {s.showDate} • {s.startTime.slice(0, 5)}
                  </td>
                  <td className="p-4">
                    {s.format} ({s.language})
                  </td>
                  <td className="p-4">
                    Rs. {s.silverPrice}/{s.goldPrice}/{s.premiumPrice}
                  </td>
                  <td className="p-4">
                    <span
                      className={`px-2 py-0.5 rounded-full text-[10px] font-bold ${
                        s.status === 'ACTIVE'
                          ? 'bg-emerald-500/20 text-emerald-300'
                          : 'bg-rose-500/20 text-rose-300'
                      }`}
                    >
                      {s.status}
                    </span>
                  </td>
                  <td className="p-4 text-right">
                    {s.status === 'ACTIVE' && (
                      <button
                        onClick={() => handleCancelShow(s.id)}
                        className="p-1.5 rounded-lg bg-rose-500/15 text-rose-400 hover:bg-rose-500/25"
                        title="Cancel show"
                      >
                        <Ban className="w-3.5 h-3.5" />
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {modalOpen && (
        <div className="fixed inset-0 z-50 bg-black/75 flex items-center justify-center p-4">
          <div className="w-full max-w-lg rounded-2xl bg-cinema-surface border border-cinema-border p-6 space-y-4">
            <div className="flex justify-between items-center border-b border-cinema-border pb-3">
              <h2 className="text-lg font-bold text-white">Schedule New Show</h2>
              <button onClick={() => setModalOpen(false)} className="text-slate-400">
                <X className="w-5 h-5" />
              </button>
            </div>

            <form onSubmit={handleCreateShow} className="grid grid-cols-2 gap-3 text-xs">
              <div className="col-span-2">
                <label className="text-slate-300 block mb-1">Movie</label>
                <select
                  value={form.movieId}
                  onChange={(e) => {
                    const mId = Number(e.target.value);
                    const mv = movies.find((m) => m.id === mId);
                    setForm({ ...form, movieId: mId, language: mv?.language || form.language });
                  }}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                >
                  {movies.map((m) => (
                    <option key={m.id} value={m.id}>
                      {m.title} ({m.language})
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="text-slate-300 block mb-1">Theatre</label>
                <select
                  value={form.theatreId}
                  onChange={(e) => {
                    const tId = Number(e.target.value);
                    const th = theatres.find((t) => t.id === tId);
                    setForm({
                      ...form,
                      theatreId: tId,
                      screenId: th?.screens?.[0]?.id || 0,
                    });
                  }}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                >
                  {theatres.map((t) => (
                    <option key={t.id} value={t.id}>
                      {t.name}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="text-slate-300 block mb-1">Screen</label>
                <select
                  value={form.screenId}
                  onChange={(e) => setForm({ ...form, screenId: Number(e.target.value) })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                >
                  {screens.map((sc) => (
                    <option key={sc.id} value={sc.id}>
                      {sc.name}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="text-slate-300 block mb-1">Date</label>
                <input
                  type="date"
                  required
                  value={form.showDate}
                  onChange={(e) => setForm({ ...form, showDate: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>

              <div>
                <label className="text-slate-300 block mb-1">Start Time</label>
                <input
                  type="time"
                  required
                  value={form.startTime}
                  onChange={(e) => setForm({ ...form, startTime: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>

              <div>
                <label className="text-slate-300 block mb-1">Format</label>
                <select
                  value={form.format}
                  onChange={(e) => setForm({ ...form, format: e.target.value as ShowFormat })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                >
                  <option value="2D">2D</option>
                  <option value="3D">3D</option>
                  <option value="IMAX">IMAX</option>
                </select>
              </div>

              <div>
                <label className="text-slate-300 block mb-1">Language</label>
                <input
                  required
                  value={form.language}
                  onChange={(e) => setForm({ ...form, language: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>

              <div className="col-span-2 grid grid-cols-3 gap-2">
                <div>
                  <label className="text-slate-300 block mb-1">Silver Rs.</label>
                  <input
                    type="number"
                    min={50}
                    value={form.silverPrice}
                    onChange={(e) => setForm({ ...form, silverPrice: Number(e.target.value) })}
                    className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                  />
                </div>
                <div>
                  <label className="text-slate-300 block mb-1">Gold Rs.</label>
                  <input
                    type="number"
                    min={50}
                    value={form.goldPrice}
                    onChange={(e) => setForm({ ...form, goldPrice: Number(e.target.value) })}
                    className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                  />
                </div>
                <div>
                  <label className="text-slate-300 block mb-1">Premium Rs.</label>
                  <input
                    type="number"
                    min={50}
                    value={form.premiumPrice}
                    onChange={(e) => setForm({ ...form, premiumPrice: Number(e.target.value) })}
                    className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                  />
                </div>
              </div>

              <div className="col-span-2 flex justify-end gap-2 pt-2">
                <button
                  type="button"
                  onClick={() => setModalOpen(false)}
                  className="px-4 py-2 rounded-xl bg-cinema-elevated text-slate-300"
                >
                  Cancel
                </button>
                <button type="submit" className="px-5 py-2 rounded-xl bg-cinema-red font-bold text-white">
                  Schedule Show
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
