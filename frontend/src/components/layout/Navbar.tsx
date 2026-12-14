import React, { useState, useRef, useEffect } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import {
  Clapperboard,
  MapPin,
  ChevronDown,
  User as UserIcon,
  Ticket,
  ShieldCheck,
  LogOut,
  Menu,
  X,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { useCity } from '../../context/CityContext';
import { SearchBar } from './SearchBar';
import toast from 'react-hot-toast';

export const Navbar: React.FC = () => {
  const { user, isAuthenticated, isAdmin, logout } = useAuth();
  const { selectedCity, setCityModalOpen } = useCity();
  const [dropdownOpen, setDropdownOpen] = useState(false);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const dropdownRef = useRef<HTMLDivElement>(null);
  const navigate = useNavigate();

  useEffect(() => {
    const handler = (e: MouseEvent) => {
      if (dropdownRef.current && !dropdownRef.current.contains(e.target as Node)) {
        setDropdownOpen(false);
      }
    };
    document.addEventListener('mousedown', handler);
    return () => document.removeEventListener('mousedown', handler);
  }, []);

  const handleLogout = async () => {
    await logout();
    setDropdownOpen(false);
    toast.success('Logged out successfully');
    navigate('/');
  };

  const navLinkClass = ({ isActive }: { isActive: boolean }) =>
    `text-sm font-medium transition ${
      isActive ? 'text-white' : 'text-slate-300 hover:text-white'
    }`;

  return (
    <header className="sticky top-0 z-40 bg-[#0B0E14]/90 backdrop-blur-md border-b border-cinema-border">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="h-16 flex items-center justify-between gap-4">
          {/* Logo + City */}
          <div className="flex items-center gap-4">
            <Link to="/" className="flex items-center gap-2.5 group">
              <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-cinema-red to-rose-700 flex items-center justify-center shadow-lg shadow-cinema-red/30 group-hover:scale-105 transition">
                <Clapperboard className="w-5 h-5 text-white" />
              </div>
              <span className="text-xl font-extrabold tracking-tight text-white">
                Cine<span className="text-cinema-red">Book</span>
              </span>
            </Link>

            <button
              onClick={() => setCityModalOpen(true)}
              className="hidden sm:flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-cinema-surface border border-cinema-border hover:border-slate-500 text-xs font-medium text-slate-200 transition"
            >
              <MapPin className="w-3.5 h-3.5 text-cinema-red" />
              <span>{selectedCity?.name || 'Hyderabad'}</span>
              <ChevronDown className="w-3.5 h-3.5 text-slate-400" />
            </button>
          </div>

          {/* Search */}
          <div className="hidden md:block flex-1 max-w-sm">
            <SearchBar />
          </div>

          {/* Desktop Links */}
          <nav className="hidden lg:flex items-center gap-6">
            <NavLink to="/" className={navLinkClass}>
              Home
            </NavLink>
            <NavLink to="/movies" className={navLinkClass}>
              Movies
            </NavLink>
            <NavLink to="/cinemas" className={navLinkClass}>
              Cinemas
            </NavLink>
            <NavLink to="/offers" className={navLinkClass}>
              Offers
            </NavLink>
            {isAuthenticated && (
              <NavLink to="/my-bookings" className={navLinkClass}>
                My Bookings
              </NavLink>
            )}
            {isAdmin && (
              <NavLink
                to="/admin"
                className="text-sm font-semibold text-amber-400 hover:text-amber-300 transition flex items-center gap-1"
              >
                <ShieldCheck className="w-4 h-4" />
                Admin
              </NavLink>
            )}
          </nav>

          {/* Auth / Profile */}
          <div className="flex items-center gap-3">
            {!isAuthenticated ? (
              <div className="hidden sm:flex items-center gap-2">
                <Link
                  to="/login"
                  className="px-4 py-2 rounded-lg text-sm font-medium text-slate-200 hover:text-white hover:bg-cinema-surface transition"
                >
                  Login
                </Link>
                <Link
                  to="/register"
                  className="px-4 py-2 rounded-lg text-sm font-semibold bg-cinema-red hover:bg-cinema-red-hover text-white shadow-md shadow-cinema-red/25 transition"
                >
                  Register
                </Link>
              </div>
            ) : (
              <div className="relative" ref={dropdownRef}>
                <button
                  onClick={() => setDropdownOpen((o) => !o)}
                  className="flex items-center gap-2 px-3 py-1.5 rounded-full bg-cinema-surface border border-cinema-border hover:border-slate-500 transition"
                >
                  <div className="w-7 h-7 rounded-full bg-cinema-red/20 border border-cinema-red/50 flex items-center justify-center text-xs font-bold text-cinema-red">
                    {user?.fullName.charAt(0).toUpperCase()}
                  </div>
                  <span className="hidden sm:inline text-sm font-medium text-white max-w-[120px] truncate">
                    {user?.fullName.split(' ')[0]}
                  </span>
                  <ChevronDown className="w-4 h-4 text-slate-400" />
                </button>

                {dropdownOpen && (
                  <div className="absolute right-0 mt-2 w-56 rounded-xl bg-cinema-surface border border-cinema-border shadow-2xl py-2 z-50">
                    <div className="px-4 py-2 border-b border-cinema-border">
                      <p className="text-sm font-semibold text-white truncate">{user?.fullName}</p>
                      <p className="text-xs text-slate-400 truncate">{user?.email}</p>
                    </div>
                    <Link
                      to="/profile"
                      onClick={() => setDropdownOpen(false)}
                      className="flex items-center gap-2.5 px-4 py-2.5 text-sm text-slate-200 hover:bg-cinema-elevated hover:text-white"
                    >
                      <UserIcon className="w-4 h-4 text-slate-400" />
                      My Profile
                    </Link>
                    <Link
                      to="/my-bookings"
                      onClick={() => setDropdownOpen(false)}
                      className="flex items-center gap-2.5 px-4 py-2.5 text-sm text-slate-200 hover:bg-cinema-elevated hover:text-white"
                    >
                      <Ticket className="w-4 h-4 text-slate-400" />
                      My Bookings
                    </Link>
                    {isAdmin && (
                      <Link
                        to="/admin"
                        onClick={() => setDropdownOpen(false)}
                        className="flex items-center gap-2.5 px-4 py-2.5 text-sm text-amber-400 hover:bg-cinema-elevated"
                      >
                        <ShieldCheck className="w-4 h-4" />
                        Admin Dashboard
                      </Link>
                    )}
                    <button
                      onClick={handleLogout}
                      className="w-full flex items-center gap-2.5 px-4 py-2.5 text-sm text-rose-400 hover:bg-cinema-elevated text-left"
                    >
                      <LogOut className="w-4 h-4" />
                      Logout
                    </button>
                  </div>
                )}
              </div>
            )}

            <button
              onClick={() => setMobileMenuOpen((v) => !v)}
              className="lg:hidden p-2 rounded-lg bg-cinema-surface border border-cinema-border text-slate-200"
              aria-label="Toggle menu"
            >
              {mobileMenuOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
            </button>
          </div>
        </div>

        {/* Mobile Drawer */}
        {mobileMenuOpen && (
          <div className="lg:hidden py-4 border-t border-cinema-border space-y-4">
            <SearchBar />
            <button
              onClick={() => {
                setCityModalOpen(true);
                setMobileMenuOpen(false);
              }}
              className="w-full flex items-center justify-between px-3 py-2 rounded-lg bg-cinema-surface border border-cinema-border text-sm text-slate-200"
            >
              <span className="flex items-center gap-2">
                <MapPin className="w-4 h-4 text-cinema-red" />
                City: {selectedCity?.name || 'Hyderabad'}
              </span>
              <span className="text-xs text-cinema-red">Change</span>
            </button>
            <div className="flex flex-col gap-2">
              <Link to="/" onClick={() => setMobileMenuOpen(false)} className="px-3 py-2 rounded-lg hover:bg-cinema-surface text-sm">
                Home
              </Link>
              <Link to="/movies" onClick={() => setMobileMenuOpen(false)} className="px-3 py-2 rounded-lg hover:bg-cinema-surface text-sm">
                Movies
              </Link>
              <Link to="/cinemas" onClick={() => setMobileMenuOpen(false)} className="px-3 py-2 rounded-lg hover:bg-cinema-surface text-sm">
                Cinemas
              </Link>
              <Link to="/offers" onClick={() => setMobileMenuOpen(false)} className="px-3 py-2 rounded-lg hover:bg-cinema-surface text-sm">
                Offers
              </Link>
              {isAuthenticated ? (
                <>
                  <Link to="/my-bookings" onClick={() => setMobileMenuOpen(false)} className="px-3 py-2 rounded-lg hover:bg-cinema-surface text-sm">
                    My Bookings
                  </Link>
                  <Link to="/profile" onClick={() => setMobileMenuOpen(false)} className="px-3 py-2 rounded-lg hover:bg-cinema-surface text-sm">
                    Profile
                  </Link>
                  {isAdmin && (
                    <Link to="/admin" onClick={() => setMobileMenuOpen(false)} className="px-3 py-2 rounded-lg hover:bg-cinema-surface text-sm text-amber-400">
                      Admin Dashboard
                    </Link>
                  )}
                </>
              ) : (
                <div className="flex gap-2 pt-2">
                  <Link to="/login" onClick={() => setMobileMenuOpen(false)} className="flex-1 text-center py-2 rounded-lg bg-cinema-surface border border-cinema-border text-sm">
                    Login
                  </Link>
                  <Link to="/register" onClick={() => setMobileMenuOpen(false)} className="flex-1 text-center py-2 rounded-lg bg-cinema-red text-sm font-semibold">
                    Register
                  </Link>
                </div>
              )}
            </div>
          </div>
        )}
      </div>
    </header>
  );
};
