import React, { useEffect, useState } from 'react';
import { adminApi } from '../../api/adminApi';
import { AdminDashboardStats } from '../../types';
import { AdminSidebar } from '../../components/admin/AdminSidebar';
import { DashboardStats } from '../../components/admin/DashboardStats';
import { TrendingUp, Award } from 'lucide-react';

export const AdminDashboardPage: React.FC = () => {
  const [stats, setStats] = useState<AdminDashboardStats | null>(null);

  useEffect(() => {
    adminApi.getDashboard().then(setStats).catch(() => {});
  }, []);

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 flex flex-col lg:flex-row gap-8">
      <AdminSidebar />

      <div className="flex-1 space-y-6">
        <div>
          <h1 className="text-3xl font-extrabold text-white">Platform Analytics</h1>
          <p className="text-sm text-slate-400 mt-1">
            Real-time database-backed metrics across bookings, revenue, theatres, and users
          </p>
        </div>

        {!stats ? (
          <div className="h-40 rounded-2xl bg-cinema-surface animate-pulse" />
        ) : (
          <>
            <DashboardStats stats={stats} />

            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
              {/* 7-Day Booking Trends */}
              <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-6 space-y-4">
                <div className="flex items-center gap-2 text-base font-bold text-white">
                  <TrendingUp className="w-5 h-5 text-cinema-red" /> 7-Day Booking Trends
                </div>
                <div className="space-y-3">
                  {stats.bookingTrends.map((pt) => {
                    const maxCount = Math.max(1, ...stats.bookingTrends.map((x) => x.bookingsCount));
                    const pct = Math.round((pt.bookingsCount / maxCount) * 100);
                    return (
                      <div key={pt.date} className="space-y-1">
                        <div className="flex justify-between text-xs text-slate-300">
                          <span>{pt.date}</span>
                          <span>
                            {pt.bookingsCount} bookings • Rs. {Number(pt.revenue).toFixed(0)}
                          </span>
                        </div>
                        <div className="h-2 rounded-full bg-cinema-elevated overflow-hidden">
                          <div
                            className="h-full bg-cinema-red rounded-full transition-all"
                            style={{ width: `${pct}%` }}
                          />
                        </div>
                      </div>
                    );
                  })}
                </div>
              </div>

              {/* Popular Movies */}
              <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-6 space-y-4">
                <div className="flex items-center gap-2 text-base font-bold text-white">
                  <Award className="w-5 h-5 text-amber-400" /> Top Movies by Bookings
                </div>
                {stats.popularMovies.length === 0 ? (
                  <p className="text-sm text-slate-400">No confirmed bookings recorded yet.</p>
                ) : (
                  <div className="space-y-3">
                    {stats.popularMovies.map((pm) => (
                      <div
                        key={pm.movieId}
                        className="flex items-center justify-between p-3 rounded-xl bg-cinema-elevated border border-cinema-border text-sm"
                      >
                        <span className="font-semibold text-white">{pm.title}</span>
                        <span className="text-xs text-slate-300">
                          {pm.bookingsCount} orders •{' '}
                          <strong className="text-emerald-400">
                            Rs. {Number(pm.revenue).toFixed(0)}
                          </strong>
                        </span>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>

            {/* Recent Bookings */}
            <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-6 space-y-4">
              <h2 className="text-base font-bold text-white">Recent Bookings</h2>
              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs">
                  <thead>
                    <tr className="text-slate-400 border-b border-cinema-border">
                      <th className="pb-3 pr-4">Ref</th>
                      <th className="pb-3 pr-4">Customer</th>
                      <th className="pb-3 pr-4">Movie</th>
                      <th className="pb-3 pr-4">Show</th>
                      <th className="pb-3 pr-4">Amount</th>
                      <th className="pb-3">Status</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-cinema-border/60">
                    {stats.recentBookings.length === 0 ? (
                      <tr>
                        <td colSpan={6} className="py-6 text-center text-slate-400">
                          No bookings yet.
                        </td>
                      </tr>
                    ) : (
                      stats.recentBookings.map((b) => (
                        <tr key={b.id} className="text-slate-200">
                          <td className="py-3 pr-4 font-mono text-cinema-red font-bold">
                            {b.bookingReference}
                          </td>
                          <td className="py-3 pr-4">{b.userEmail}</td>
                          <td className="py-3 pr-4 font-semibold">{b.movieTitle}</td>
                          <td className="py-3 pr-4">
                            {b.showDate} {b.startTime.slice(0, 5)}
                          </td>
                          <td className="py-3 pr-4 font-bold">Rs. {Number(b.totalAmount).toFixed(2)}</td>
                          <td className="py-3">{b.status}</td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </>
        )}
      </div>
    </div>
  );
};
