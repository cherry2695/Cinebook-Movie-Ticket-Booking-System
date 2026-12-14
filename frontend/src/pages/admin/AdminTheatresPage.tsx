import React, { useEffect, useState } from 'react';
import { Plus, Pencil, Trash2, Monitor, X } from 'lucide-react';
import { adminApi } from '../../api/adminApi';
import { cityTheatreApi } from '../../api/cityTheatreApi';
import { extractApiErrorMessage } from '../../api/axiosClient';
import { City, Theatre } from '../../types';
import { AdminSidebar } from '../../components/admin/AdminSidebar';
import toast from 'react-hot-toast';

export const AdminTheatresPage: React.FC = () => {
  const [theatres, setTheatres] = useState<Theatre[]>([]);
  const [cities, setCities] = useState<City[]>([]);
  const [theatreModal, setTheatreModal] = useState(false);
  const [editingTheatreId, setEditingTheatreId] = useState<number | null>(null);
  const [theatreForm, setTheatreForm] = useState({
    cityId: 1,
    name: '',
    address: '',
    facilities: 'Dolby Atmos, 4K Laser',
    contactInfo: '+91-40-0000-0000',
    totalScreens: 2,
  });

  const [screenModalTheatreId, setScreenModalTheatreId] = useState<number | null>(null);
  const [screenForm, setScreenForm] = useState({
    name: 'Audi 3',
    rowsCount: 8,
    seatsPerRow: 12,
    silverRows: 3,
    goldRows: 3,
    premiumRows: 2,
    aisleAfterColumn: 6,
  });

  const loadData = () => {
    adminApi.getTheatres().then(setTheatres);
    cityTheatreApi.getCities().then(setCities);
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleSaveTheatre = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      if (editingTheatreId) {
        await adminApi.updateTheatre(editingTheatreId, theatreForm);
        toast.success('Theatre updated');
      } else {
        await adminApi.createTheatre(theatreForm);
        toast.success('Theatre created');
      }
      setTheatreModal(false);
      loadData();
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Failed to save theatre'));
    }
  };

  const handleAddScreen = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!screenModalTheatreId) return;
    try {
      await adminApi.addScreen(screenModalTheatreId, screenForm);
      toast.success('Screen & seat layout created');
      setScreenModalTheatreId(null);
      loadData();
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Failed to add screen'));
    }
  };

  const handleDeleteTheatre = async (id: number) => {
    if (!window.confirm('Delete this theatre?')) return;
    try {
      await adminApi.deleteTheatre(id);
      toast.success('Theatre deleted');
      loadData();
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Cannot delete theatre'));
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 flex flex-col lg:flex-row gap-8">
      <AdminSidebar />
      <div className="flex-1 space-y-6">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-extrabold text-white">Theatres &amp; Screens</h1>
            <p className="text-xs text-slate-400">Manage multiplex locations and auditorium seat layouts</p>
          </div>
          <button
            onClick={() => {
              setEditingTheatreId(null);
              setTheatreForm({
                cityId: cities[0]?.id || 1,
                name: '',
                address: '',
                facilities: 'Dolby Atmos, 4K Laser',
                contactInfo: '+91-40-2345-6789',
                totalScreens: 2,
              });
              setTheatreModal(true);
            }}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-cinema-red hover:bg-cinema-red-hover text-xs font-bold text-white"
          >
            <Plus className="w-4 h-4" /> Add Theatre
          </button>
        </div>

        <div className="space-y-4">
          {theatres.map((t) => (
            <div key={t.id} className="rounded-2xl bg-cinema-surface border border-cinema-border p-5 space-y-4">
              <div className="flex flex-wrap items-start justify-between gap-4">
                <div>
                  <span className="text-[11px] font-bold uppercase text-cinema-red">{t.cityName}</span>
                  <h2 className="text-lg font-bold text-white">{t.name}</h2>
                  <p className="text-xs text-slate-400">{t.address}</p>
                </div>
                <div className="flex items-center gap-2">
                  <button
                    onClick={() => setScreenModalTheatreId(t.id)}
                    className="px-3 py-1.5 rounded-lg bg-cinema-elevated border border-cinema-border text-xs font-semibold text-white hover:border-slate-500 flex items-center gap-1"
                  >
                    <Monitor className="w-3.5 h-3.5 text-cinema-red" /> Add Screen
                  </button>
                  <button
                    onClick={() => {
                      setEditingTheatreId(t.id);
                      setTheatreForm({
                        cityId: t.cityId,
                        name: t.name,
                        address: t.address,
                        facilities: t.facilities,
                        contactInfo: t.contactInfo,
                        totalScreens: t.totalScreens,
                      });
                      setTheatreModal(true);
                    }}
                    className="p-2 rounded-lg bg-cinema-elevated text-slate-200 hover:text-white"
                  >
                    <Pencil className="w-3.5 h-3.5" />
                  </button>
                  <button
                    onClick={() => handleDeleteTheatre(t.id)}
                    className="p-2 rounded-lg bg-rose-500/15 text-rose-400 hover:bg-rose-500/25"
                  >
                    <Trash2 className="w-3.5 h-3.5" />
                  </button>
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
                {t.screens?.map((s) => (
                  <div
                    key={s.id}
                    className="rounded-xl bg-cinema-elevated border border-cinema-border p-3 text-xs flex items-center justify-between"
                  >
                    <span className="font-bold text-white">{s.name}</span>
                    <span className="text-slate-400">{s.seatCapacity} seats</span>
                  </div>
                ))}
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Theatre Modal */}
      {theatreModal && (
        <div className="fixed inset-0 z-50 bg-black/75 flex items-center justify-center p-4">
          <div className="w-full max-w-lg rounded-2xl bg-cinema-surface border border-cinema-border p-6 space-y-4">
            <div className="flex justify-between items-center border-b border-cinema-border pb-3">
              <h2 className="text-lg font-bold text-white">
                {editingTheatreId ? 'Edit Theatre' : 'Add Theatre'}
              </h2>
              <button onClick={() => setTheatreModal(false)} className="text-slate-400">
                <X className="w-5 h-5" />
              </button>
            </div>
            <form onSubmit={handleSaveTheatre} className="space-y-3 text-xs">
              <div>
                <label className="text-slate-300 block mb-1">City</label>
                <select
                  value={theatreForm.cityId}
                  onChange={(e) => setTheatreForm({ ...theatreForm, cityId: Number(e.target.value) })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                >
                  {cities.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.name}
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Theatre Name</label>
                <input
                  required
                  value={theatreForm.name}
                  onChange={(e) => setTheatreForm({ ...theatreForm, name: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Address</label>
                <input
                  required
                  value={theatreForm.address}
                  onChange={(e) => setTheatreForm({ ...theatreForm, address: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Facilities</label>
                <input
                  required
                  value={theatreForm.facilities}
                  onChange={(e) => setTheatreForm({ ...theatreForm, facilities: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Contact Info</label>
                <input
                  required
                  value={theatreForm.contactInfo}
                  onChange={(e) => setTheatreForm({ ...theatreForm, contactInfo: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div className="flex justify-end gap-2 pt-2">
                <button
                  type="button"
                  onClick={() => setTheatreModal(false)}
                  className="px-4 py-2 rounded-xl bg-cinema-elevated text-slate-300"
                >
                  Cancel
                </button>
                <button type="submit" className="px-5 py-2 rounded-xl bg-cinema-red font-bold text-white">
                  Save Theatre
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Screen Modal */}
      {screenModalTheatreId && (
        <div className="fixed inset-0 z-50 bg-black/75 flex items-center justify-center p-4">
          <div className="w-full max-w-md rounded-2xl bg-cinema-surface border border-cinema-border p-6 space-y-4">
            <div className="flex justify-between items-center border-b border-cinema-border pb-3">
              <h2 className="text-lg font-bold text-white">Add Screen &amp; Seat Layout</h2>
              <button onClick={() => setScreenModalTheatreId(null)} className="text-slate-400">
                <X className="w-5 h-5" />
              </button>
            </div>
            <form onSubmit={handleAddScreen} className="grid grid-cols-2 gap-3 text-xs">
              <div className="col-span-2">
                <label className="text-slate-300 block mb-1">Screen Name</label>
                <input
                  required
                  value={screenForm.name}
                  onChange={(e) => setScreenForm({ ...screenForm, name: e.target.value })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Total Rows</label>
                <input
                  type="number"
                  min={3}
                  max={15}
                  value={screenForm.rowsCount}
                  onChange={(e) => setScreenForm({ ...screenForm, rowsCount: Number(e.target.value) })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Seats / Row</label>
                <input
                  type="number"
                  min={4}
                  max={24}
                  value={screenForm.seatsPerRow}
                  onChange={(e) => setScreenForm({ ...screenForm, seatsPerRow: Number(e.target.value) })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Silver Rows</label>
                <input
                  type="number"
                  min={0}
                  value={screenForm.silverRows}
                  onChange={(e) => setScreenForm({ ...screenForm, silverRows: Number(e.target.value) })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Gold Rows</label>
                <input
                  type="number"
                  min={0}
                  value={screenForm.goldRows}
                  onChange={(e) => setScreenForm({ ...screenForm, goldRows: Number(e.target.value) })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Premium Rows</label>
                <input
                  type="number"
                  min={0}
                  value={screenForm.premiumRows}
                  onChange={(e) => setScreenForm({ ...screenForm, premiumRows: Number(e.target.value) })}
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div>
                <label className="text-slate-300 block mb-1">Aisle After Col</label>
                <input
                  type="number"
                  min={0}
                  value={screenForm.aisleAfterColumn}
                  onChange={(e) =>
                    setScreenForm({ ...screenForm, aisleAfterColumn: Number(e.target.value) })
                  }
                  className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
                />
              </div>
              <div className="col-span-2 flex justify-end gap-2 pt-2">
                <button
                  type="button"
                  onClick={() => setScreenModalTheatreId(null)}
                  className="px-4 py-2 rounded-xl bg-cinema-elevated text-slate-300"
                >
                  Cancel
                </button>
                <button type="submit" className="px-5 py-2 rounded-xl bg-cinema-red font-bold text-white">
                  Create Screen
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
