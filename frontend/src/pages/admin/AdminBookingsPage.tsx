import React, { useEffect, useState } from 'react';
import { Search } from 'lucide-react';
import { adminApi } from '../../api/adminApi';
import { Booking, BookingStatus } from '../../types';
import { AdminSidebar } from '../../components/admin/AdminSidebar';

export const AdminBookingsPage: React.FC = () => {
  const [bookings, setBookings] = useState<Booking[]>([]);
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState<BookingStatus | ''>('');

  useEffect(() => {
    adminApi.getBookings({ search, status, size: 50 }).then((res) => setBookings(res.content));
  }, [search, status]);

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 flex flex-col lg:flex-row gap-8">
      <AdminSidebar />
      <div className="flex-1 space-y-6">
        <div>
          <h1 className="text-2xl font-extrabold text-white">Booking Management</h1>
          <p className="text-xs text-slate-400">Search booking references, filter statuses, and inspect payments</p>
        </div>

        <div className="flex flex-col sm:flex-row gap-3">
          <div className="relative flex-1">
            <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Search booking reference, user email, or movie..."
              className="w-full bg-cinema-surface border border-cinema-border rounded-xl pl-10 pr-4 py-2.5 text-sm text-white focus:outline-none focus:border-cinema-red"
            />
          </div>
          <select
            value={status}
            onChange={(e) => setStatus(e.target.value as BookingStatus | '')}
            className="bg-cinema-surface border border-cinema-border rounded-xl px-4 py-2.5 text-sm text-white"
          >
            <option value="">All Statuses</option>
            <option value="CONFIRMED">CONFIRMED</option>
            <option value="PENDING">PENDING</option>
            <option value="CANCELLED">CANCELLED</option>
            <option value="EXPIRED">EXPIRED</option>
          </select>
        </div>

        <div className="rounded-2xl bg-cinema-surface border border-cinema-border overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="text-slate-400 border-b border-cinema-border">
                <th className="p-4">Reference</th>
                <th className="p-4">Customer</th>
                <th className="p-4">Movie &amp; Theatre</th>
                <th className="p-4">Seats</th>
                <th className="p-4">Total</th>
                <th className="p-4">Payment</th>
                <th className="p-4">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-cinema-border/60">
              {bookings.length === 0 ? (
                <tr>
                  <td colSpan={7} className="p-8 text-center text-slate-400">
                    No matching bookings found.
                  </td>
                </tr>
              ) : (
                bookings.map((b) => (
                  <tr key={b.id} className="text-slate-200">
                    <td className="p-4 font-mono text-cinema-red font-bold">{b.bookingReference}</td>
                    <td className="p-4">{b.userEmail}</td>
                    <td className="p-4">
                      <div className="font-semibold text-white">{b.movieTitle}</div>
                      <div className="text-slate-400">
                        {b.theatreName} • {b.showDate}
                      </div>
                    </td>
                    <td className="p-4">{b.seats.map((s) => s.seatCode).join(', ')}</td>
                    <td className="p-4 font-bold">Rs. {Number(b.totalAmount).toFixed(2)}</td>
                    <td className="p-4">
                      {b.payments[0] ? `${b.payments[0].paymentMethod} (${b.payments[0].status})` : '—'}
                    </td>
                    <td className="p-4">{b.status}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
