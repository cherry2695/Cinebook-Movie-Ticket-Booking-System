import React from 'react';
import { Link } from 'react-router-dom';
import { Clapperboard, Mail, MapPin, ShieldCheck, Globe } from 'lucide-react';

export const Footer: React.FC = () => {
  return (
    <footer className="bg-[#07090E] border-t border-cinema-border mt-16">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-8">
          <div className="md:col-span-2 space-y-3">
            <Link to="/" className="flex items-center gap-2.5">
              <div className="w-9 h-9 rounded-xl bg-cinema-red flex items-center justify-center">
                <Clapperboard className="w-5 h-5 text-white" />
              </div>
              <span className="text-xl font-extrabold text-white">
                Cine<span className="text-cinema-red">Book</span>
              </span>
            </Link>
            <p className="text-sm text-slate-400 max-w-md leading-relaxed">
              CineBook brings verified multiplex and heritage single-screen cinema listings, live seat
              selection, pre-ordered snacks, and instant QR digital tickets across Hyderabad, Chennai,
              Bengaluru, Andhra Pradesh, and Mumbai.
            </p>
            <div className="flex items-center gap-4 pt-2 text-xs text-slate-400">
              <span className="inline-flex items-center gap-1.5">
                <Mail className="w-3.5 h-3.5 text-cinema-red" /> support@cinebook.com
              </span>
              <span className="inline-flex items-center gap-1.5">
                <MapPin className="w-3.5 h-3.5 text-cinema-red" /> India Cinema Network
              </span>
            </div>
          </div>

          <div>
            <h3 className="text-sm font-semibold text-white uppercase tracking-wider mb-3">
              Discover
            </h3>
            <ul className="space-y-2 text-sm text-slate-400">
              <li>
                <Link to="/movies?status=NOW_SHOWING" className="hover:text-white transition">
                  Now Showing
                </Link>
              </li>
              <li>
                <Link to="/movies?status=COMING_SOON" className="hover:text-white transition">
                  Coming Soon
                </Link>
              </li>
              <li>
                <Link to="/cinemas" className="hover:text-white transition">
                  Theatres &amp; Cinemas
                </Link>
              </li>
              <li>
                <Link to="/offers" className="hover:text-white transition">
                  Offers &amp; Coupons
                </Link>
              </li>
              <li>
                <Link to="/my-bookings" className="hover:text-white transition">
                  My Bookings &amp; Tickets
                </Link>
              </li>
            </ul>
          </div>

          <div>
            <h3 className="text-sm font-semibold text-white uppercase tracking-wider mb-3">
              About &amp; Support
            </h3>
            <ul className="space-y-2 text-sm text-slate-400">
              <li>
                <Link to="/offers" className="hover:text-white transition">
                  About CineBook
                </Link>
              </li>
              <li>
                <Link to="/profile" className="hover:text-white transition">
                  Help &amp; Support
                </Link>
              </li>
              <li className="flex items-center gap-1.5">
                <ShieldCheck className="w-3.5 h-3.5 text-cinema-red" />
                Privacy Policy &amp; Terms
              </li>
              <li className="flex items-center gap-1.5">
                <Globe className="w-3.5 h-3.5 text-cinema-red" />
                @CineBookIndia (X • IG • YT)
              </li>
            </ul>
          </div>
        </div>

        <div className="mt-10 pt-6 border-t border-cinema-border flex flex-col sm:flex-row items-center justify-between text-xs text-slate-500 gap-2">
          <p>&copy; {new Date().getFullYear()} CineBook Entertainment. Original Brand Identity.</p>
          <p>Spring Boot 3.3 • Java 17 • React TypeScript • MySQL 8.4</p>
        </div>
      </div>
    </footer>
  );
};
