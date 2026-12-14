import React from 'react';
import { Users, Film, Ticket, IndianRupee } from 'lucide-react';
import { AdminDashboardStats } from '../../types';

export const DashboardStats: React.FC<{ stats: AdminDashboardStats }> = ({ stats }) => {
  const cards = [
    {
      label: 'Total Revenue',
      value: `Rs. ${Number(stats.totalRevenue).toLocaleString('en-IN')}`,
      sub: `${stats.confirmedBookings} confirmed bookings`,
      icon: IndianRupee,
      accent: 'text-emerald-400 bg-emerald-500/15 border-emerald-500/30',
    },
    {
      label: 'Total Bookings',
      value: stats.totalBookings,
      sub: `${stats.cancelledBookings} cancelled`,
      icon: Ticket,
      accent: 'text-cinema-red bg-cinema-red/15 border-cinema-red/30',
    },
    {
      label: 'Total Users',
      value: stats.totalUsers,
      sub: 'Registered accounts',
      icon: Users,
      accent: 'text-sky-400 bg-sky-500/15 border-sky-500/30',
    },
    {
      label: 'Movies & Shows',
      value: `${stats.totalMovies} / ${stats.totalShows}`,
      sub: `${stats.totalTheatres} active theatres`,
      icon: Film,
      accent: 'text-amber-400 bg-amber-500/15 border-amber-500/30',
    },
  ];

  return (
    <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
      {cards.map((c) => {
        const Icon = c.icon;
        return (
          <div
            key={c.label}
            className="rounded-2xl bg-cinema-surface border border-cinema-border p-5 flex items-start justify-between gap-3"
          >
            <div>
              <p className="text-xs font-semibold uppercase tracking-wider text-slate-400">{c.label}</p>
              <p className="text-2xl font-extrabold text-white mt-1.5">{c.value}</p>
              <p className="text-xs text-slate-400 mt-1">{c.sub}</p>
            </div>
            <div className={`w-10 h-10 rounded-xl border flex items-center justify-center shrink-0 ${c.accent}`}>
              <Icon className="w-5 h-5" />
            </div>
          </div>
        );
      })}
    </div>
  );
};
