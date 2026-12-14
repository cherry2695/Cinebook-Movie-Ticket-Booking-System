import React, { useEffect, useState } from 'react';
import { Plus, Pencil, Trash2, X } from 'lucide-react';
import { movieApi } from '../../api/movieApi';
import { adminApi } from '../../api/adminApi';
import { extractApiErrorMessage } from '../../api/axiosClient';
import { Movie, MovieStatus } from '../../types';
import { AdminSidebar } from '../../components/admin/AdminSidebar';
import toast from 'react-hot-toast';

const EMPTY_FORM: Omit<Movie, 'id'> = {
  title: '',
  description: '',
  posterUrl: '/images/posters/solaris-horizon.svg',
  bannerUrl: '/images/banners/solaris-horizon.svg',
  genre: 'Action / Drama',
  language: 'Hindi',
  durationMinutes: 150,
  releaseDate: new Date().toISOString().slice(0, 10),
  certification: 'UA',
  director: '',
  castMembers: '',
  rating: 8.5,
  trailerUrl: '',
  status: 'NOW_SHOWING',
};

export const AdminMoviesPage: React.FC = () => {
  const [movies, setMovies] = useState<Movie[]>([]);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState<Omit<Movie, 'id'>>(EMPTY_FORM);

  const loadMovies = () => {
    movieApi.getMovies({ size: 100 }).then((res) => setMovies(res.content));
  };

  useEffect(() => {
    loadMovies();
  }, []);

  const openCreate = () => {
    setEditingId(null);
    setForm(EMPTY_FORM);
    setModalOpen(true);
  };

  const openEdit = (m: Movie) => {
    setEditingId(m.id);
    setForm({
      title: m.title,
      description: m.description,
      posterUrl: m.posterUrl,
      bannerUrl: m.bannerUrl,
      genre: m.genre,
      language: m.language,
      durationMinutes: m.durationMinutes,
      releaseDate: m.releaseDate,
      certification: m.certification,
      director: m.director,
      castMembers: m.castMembers,
      rating: m.rating,
      trailerUrl: m.trailerUrl || '',
      status: m.status,
    });
    setModalOpen(true);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      if (editingId) {
        await adminApi.updateMovie(editingId, form);
        toast.success('Movie updated');
      } else {
        await adminApi.createMovie(form);
        toast.success('Movie created');
      }
      setModalOpen(false);
      loadMovies();
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Failed to save movie'));
    }
  };

  const handleToggleStatus = async (m: Movie) => {
    const next: MovieStatus = m.status === 'NOW_SHOWING' ? 'COMING_SOON' : 'NOW_SHOWING';
    try {
      await adminApi.updateMovieStatus(m.id, next);
      toast.success(`Status updated to ${next}`);
      loadMovies();
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Failed to update status'));
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete this movie?')) return;
    try {
      await adminApi.deleteMovie(id);
      toast.success('Movie deleted');
      loadMovies();
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Cannot delete movie'));
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 flex flex-col lg:flex-row gap-8">
      <AdminSidebar />
      <div className="flex-1 space-y-6">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-extrabold text-white">Movie Management</h1>
            <p className="text-xs text-slate-400">Add, edit, or toggle status of movies</p>
          </div>
          <button
            onClick={openCreate}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-cinema-red hover:bg-cinema-red-hover text-xs font-bold text-white"
          >
            <Plus className="w-4 h-4" /> Add Movie
          </button>
        </div>

        <div className="rounded-2xl bg-cinema-surface border border-cinema-border overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="text-slate-400 border-b border-cinema-border">
                <th className="p-4">Title</th>
                <th className="p-4">Language</th>
                <th className="p-4">Genre</th>
                <th className="p-4">Rating</th>
                <th className="p-4">Status</th>
                <th className="p-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-cinema-border/60">
              {movies.map((m) => (
                <tr key={m.id} className="text-slate-200 hover:bg-cinema-elevated/40">
                  <td className="p-4 font-bold text-white">{m.title}</td>
                  <td className="p-4">{m.language}</td>
                  <td className="p-4">{m.genre}</td>
                  <td className="p-4">{Number(m.rating).toFixed(1)}</td>
                  <td className="p-4">
                    <button
                      onClick={() => handleToggleStatus(m)}
                      className={`px-2.5 py-1 rounded-full text-[10px] font-bold ${
                        m.status === 'NOW_SHOWING'
                          ? 'bg-emerald-500/20 text-emerald-300'
                          : 'bg-amber-500/20 text-amber-300'
                      }`}
                    >
                      {m.status}
                    </button>
                  </td>
                  <td className="p-4 text-right space-x-2">
                    <button
                      onClick={() => openEdit(m)}
                      className="p-1.5 rounded-lg bg-cinema-elevated hover:text-white inline-flex"
                      title="Edit"
                    >
                      <Pencil className="w-3.5 h-3.5" />
                    </button>
                    <button
                      onClick={() => handleDelete(m.id)}
                      className="p-1.5 rounded-lg bg-rose-500/15 text-rose-400 hover:bg-rose-500/25 inline-flex"
                      title="Delete"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {modalOpen && (
        <div className="fixed inset-0 z-50 bg-black/75 flex items-center justify-center p-4 overflow-y-auto">
          <div className="w-full max-w-2xl rounded-2xl bg-cinema-surface border border-cinema-border p-6 space-y-4 my-8">
            <div className="flex items-center justify-between border-b border-cinema-border pb-3">
              <h2 className="text-lg font-bold text-white">
                {editingId ? 'Edit Movie' : 'Add New Movie'}
              </h2>
              <button onClick={() => setModalOpen(false)} className="text-slate-400 hover:text-white">
                <X className="w-5 h-5" />
              </button>
            </div>

            <form onSubmit={handleSubmit} className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs">
              <div className="sm:col-span-2">
                <label className="text-slate-300 block mb-1">Title</label>
                <input
                  required
                  value={form.title}
                  onChange={(e) => setForm({ ...form, title: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div className="sm:col-span-2">
                <label className="text-slate-300 block mb-1">Description</label>
                <textarea
                  required
                  rows={2}
                  value={form.description}
                  onChange={(e) => setForm({ ...form, description: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Genre</label>
                <input
                  required
                  value={form.genre}
                  onChange={(e) => setForm({ ...form, genre: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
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
              <div>
                <label className="text-slate-300 block mb-1">Duration (mins)</label>
                <input
                  type="number"
                  required
                  min={30}
                  value={form.durationMinutes}
                  onChange={(e) => setForm({ ...form, durationMinutes: Number(e.target.value) })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Release Date</label>
                <input
                  type="date"
                  required
                  value={form.releaseDate}
                  onChange={(e) => setForm({ ...form, releaseDate: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Certification</label>
                <input
                  required
                  value={form.certification}
                  onChange={(e) => setForm({ ...form, certification: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Rating (0–10)</label>
                <input
                  type="number"
                  step="0.1"
                  min={0}
                  max={10}
                  required
                  value={form.rating}
                  onChange={(e) => setForm({ ...form, rating: Number(e.target.value) })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Director</label>
                <input
                  required
                  value={form.director}
                  onChange={(e) => setForm({ ...form, director: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Status</label>
                <select
                  value={form.status}
                  onChange={(e) => setForm({ ...form, status: e.target.value as MovieStatus })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                >
                  <option value="NOW_SHOWING">NOW_SHOWING</option>
                  <option value="COMING_SOON">COMING_SOON</option>
                </select>
              </div>
              <div className="sm:col-span-2">
                <label className="text-slate-300 block mb-1">Cast Members</label>
                <input
                  required
                  value={form.castMembers}
                  onChange={(e) => setForm({ ...form, castMembers: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Poster URL</label>
                <input
                  required
                  value={form.posterUrl}
                  onChange={(e) => setForm({ ...form, posterUrl: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Banner URL</label>
                <input
                  required
                  value={form.bannerUrl}
                  onChange={(e) => setForm({ ...form, bannerUrl: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div className="sm:col-span-2 flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setModalOpen(false)}
                  className="px-4 py-2 rounded-xl bg-cinema-elevated text-slate-300"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-5 py-2 rounded-xl bg-cinema-red hover:bg-cinema-red-hover font-bold text-white"
                >
                  {editingId ? 'Save Changes' : 'Create Movie'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
