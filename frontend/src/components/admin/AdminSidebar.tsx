import React from 'react';
import { NavLink } from 'react-router-dom';
import {
  LayoutDashboard,
  Film,
  Building2,
  CalendarClock,
  TicketCheck,
  Users,
} from 'lucide-react';

const LINKS = [
  { to: '/admin', label: 'Overview', icon: LayoutDashboard, end: true },
  { to: '/admin/movies', label: 'Movies', icon: Film },
  { to: '/admin/theatres', label: 'Theatres & Screens', icon: Building2 },
  { to: '/admin/shows', label: 'Showtimes', icon: CalendarClock },
  { to: '/admin/bookings', label: 'Bookings', icon: TicketCheck },
  { to: '/admin/users', label: 'Users', icon: Users },
];

export const AdminSidebar: React.FC = () => {
  return (
    <aside className="w-full lg:w-64 shrink-0">
      <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-3 space-y-1 sticky top-24">
        <div className="px-3 py-2 text-[11px] font-bold uppercase tracking-widest text-slate-400">
          Admin Console
        </div>
        {LINKS.map((link) => {
          const Icon = link.icon;
          return (
            <NavLink
              key={link.to}
              to={link.to}
              end={link.end}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3.5 py-2.5 rounded-xl text-sm font-medium transition ${
                  isActive
                    ? 'bg-cinema-red text-white shadow-md shadow-cinema-red/20'
                    : 'text-slate-300 hover:bg-cinema-elevated hover:text-white'
                }`
              }
            >
              <Icon className="w-4 h-4" />
              {link.label}
            </NavLink>
          );
        })}
      </div>
    </aside>
  );
};
