import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  ArrowRight,
  ChevronRight,
  Globe,
  MapPin,
  Sparkles,
  Tag,
  Ticket as TicketIcon,
} from 'lucide-react';
import { movieApi } from '../../api/movieApi';
import { cityTheatreApi } from '../../api/cityTheatreApi';
import { bookingApi } from '../../api/bookingApi';
import { useCity } from '../../context/CityContext';
import { Movie, Offer, Theatre } from '../../types';
import { MovieCarousel } from '../../components/movies/MovieCarousel';
import { MovieCard } from '../../components/movies/MovieCard';
import { TheatreCard } from '../../components/booking/TheatreCard';
import { LoadingSkeleton } from '../../components/common/LoadingSkeleton';
import { EmptyState } from '../../components/common/EmptyState';

const BROWSE_LANGUAGES = ['Telugu', 'Tamil', 'Kannada', 'Hindi', 'English', 'Malayalam'];

export const HomePage: React.FC = () => {
  const { cities, selectedCity, setSelectedCity, setCityModalOpen } = useCity();
  const [nowShowing, setNowShowing] = useState<Movie[]>([]);
  const [filteredNowShowing, setFilteredNowShowing] = useState<Movie[]>([]);
  const [comingSoon, setComingSoon] = useState<Movie[]>([]);
  const [theatres, setTheatres] = useState<Theatre[]>([]);
  const [offers, setOffers] = useState<Offer[]>([]);
  const [loading, setLoading] = useState(true);

  // Now Showing inline filters
  const [langFilter, setLangFilter] = useState('');
  const [genreFilter, setGenreFilter] = useState('');
  const [formatFilter, setFormatFilter] = useState('');
  const [minRating, setMinRating] = useState('');
  const [theatreFilter, setTheatreFilter] = useState('');
  const [dateFilter, setDateFilter] = useState('');

  useEffect(() => {
    let active = true;
    Promise.all([movieApi.getComingSoon(), bookingApi.getOffers()])
      .then(([soon, offs]) => {
        if (!active) return;
        setComingSoon(soon);
        setOffers(offs);
      })
      .catch(() => {});
    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    let active = true;
    setLoading(true);
    Promise.all([
      movieApi.getNowShowing(selectedCity?.id),
      selectedCity ? cityTheatreApi.getTheatresByCity(selectedCity.id) : cityTheatreApi.getTheatres(),
    ])
      .then(([now, ths]) => {
        if (!active) return;
        setNowShowing(now);
        setFilteredNowShowing(now);
        setTheatres(ths);
        setTheatreFilter('');
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [selectedCity?.id]);

  useEffect(() => {
    if (!langFilter && !genreFilter && !formatFilter && !minRating && !theatreFilter && !dateFilter) {
      setFilteredNowShowing(nowShowing);
      return;
    }
    movieApi
      .getMovies({
        status: 'NOW_SHOWING',
        cityId: selectedCity?.id,
        language: langFilter || undefined,
        genre: genreFilter || undefined,
        format: formatFilter || undefined,
        minRating: minRating ? Number(minRating) : undefined,
        theatreId: theatreFilter ? Number(theatreFilter) : undefined,
        date: dateFilter || undefined,
        size: 30,
      })
      .then((res) => setFilteredNowShowing(res.content))
      .catch(() => setFilteredNowShowing([]));
  }, [langFilter, genreFilter, formatFilter, minRating, theatreFilter, dateFilter, selectedCity?.id, nowShowing]);

  const heroMovies = [...comingSoon.slice(0, 2), ...nowShowing.slice(0, 3)].slice(0, 5);

  const regionalExploreCards = [
    {
      label: 'Hyderabad',
      sub: 'Telangana • Multiplex & 70MM Hub',
      matchCity: 'Hyderabad',
    },
    {
      label: 'Chennai',
      sub: 'Tamil Nadu • Sathyam, Vettri & AGS',
      matchCity: 'Chennai',
    },
    {
      label: 'Bengaluru',
      sub: 'Karnataka • IMAX & Koramangala',
      matchCity: 'Bengaluru',
    },
    {
      label: 'Andhra Pradesh',
      sub: 'Vijayawada • Vizag • Guntur • Tirupati',
      matchCity: 'Vijayawada',
      openModal: true,
    },
    {
      label: 'Mumbai',
      sub: 'Maharashtra • Kurla, Malad & Bandra',
      matchCity: 'Mumbai',
    },
  ];

  const handleRegionClick = (card: (typeof regionalExploreCards)[number]) => {
    if (card.openModal) {
      setCityModalOpen(true);
      return;
    }
    const found = cities.find((c) => c.name.toLowerCase() === card.matchCity.toLowerCase());
    if (found) {
      setSelectedCity(found);
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } else {
      setCityModalOpen(true);
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-14">
      {/* Hero Banner Carousel */}
      {loading && heroMovies.length === 0 ? (
        <div className="h-[420px] rounded-3xl bg-cinema-surface border border-cinema-border animate-pulse" />
      ) : (
        <MovieCarousel movies={heroMovies} />
      )}

      {/* Recommended Movies (Horizontal Scrolling Carousel) */}
      <section className="space-y-4">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <Sparkles className="w-6 h-6 text-cinema-red" />
            <div>
              <h2 className="text-2xl font-extrabold text-white tracking-tight">
                Recommended Movies
              </h2>
              <p className="text-sm text-slate-400">
                Top-rated verified screenings &amp; upcoming blockbusters in{' '}
                {selectedCity?.name || 'Hyderabad'}
              </p>
            </div>
          </div>
          <Link
            to="/movies"
            className="text-sm font-semibold text-cinema-red hover:text-cinema-red-hover flex items-center gap-1"
          >
            See All <ChevronRight className="w-4 h-4" />
          </Link>
        </div>

        {loading ? (
          <LoadingSkeleton count={5} />
        ) : (
          <div className="flex gap-5 overflow-x-auto pb-3 snap-x">
            {nowShowing.map((movie) => (
              <div key={movie.id} className="min-w-[200px] sm:min-w-[220px] max-w-[220px] snap-start">
                <MovieCard movie={movie} />
              </div>
            ))}
          </div>
        )}
      </section>

      {/* Now Showing in Selected City + Multi-Facet Filters */}
      <section className="space-y-5">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div>
            <h2 className="text-2xl font-extrabold text-white tracking-tight">
              Now Showing in {selectedCity?.name || 'Hyderabad'}
            </h2>
            <p className="text-sm text-slate-400">
              Filter verified city listings by language, genre, format, rating, cinema, or date
            </p>
          </div>
          {(langFilter || genreFilter || formatFilter || minRating || theatreFilter || dateFilter) && (
            <button
              onClick={() => {
                setLangFilter('');
                setGenreFilter('');
                setFormatFilter('');
                setMinRating('');
                setTheatreFilter('');
                setDateFilter('');
              }}
              className="text-xs font-bold text-cinema-red hover:underline self-start"
            >
              Clear All Filters
            </button>
          )}
        </div>

        <div className="rounded-2xl bg-cinema-surface border border-cinema-border p-4 grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-3 text-xs">
          <select
            value={langFilter}
            onChange={(e) => setLangFilter(e.target.value)}
            className="bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
            aria-label="Filter by language"
          >
            <option value="">All Languages</option>
            {BROWSE_LANGUAGES.map((l) => (
              <option key={l} value={l}>
                {l}
              </option>
            ))}
          </select>

          <select
            value={genreFilter}
            onChange={(e) => setGenreFilter(e.target.value)}
            className="bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
            aria-label="Filter by genre"
          >
            <option value="">All Genres</option>
            {['Action', 'Comedy', 'Drama', 'Thriller', 'Sci-Fi', 'Fantasy', 'Mythology', 'Animation'].map(
              (g) => (
                <option key={g} value={g}>
                  {g}
                </option>
              )
            )}
          </select>

          <select
            value={formatFilter}
            onChange={(e) => setFormatFilter(e.target.value)}
            className="bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
            aria-label="Filter by format"
          >
            <option value="">All Formats</option>
            <option value="2D">2D</option>
            <option value="3D">3D</option>
            <option value="IMAX">IMAX</option>
          </select>

          <select
            value={minRating}
            onChange={(e) => setMinRating(e.target.value)}
            className="bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
            aria-label="Filter by rating"
          >
            <option value="">Any Rating</option>
            <option value="8.0">8.0+ Rated</option>
            <option value="8.5">8.5+ Rated</option>
            <option value="9.0">9.0+ Rated</option>
          </select>

          <select
            value={theatreFilter}
            onChange={(e) => setTheatreFilter(e.target.value)}
            className="bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
            aria-label="Filter by cinema"
          >
            <option value="">All Cinemas</option>
            {theatres.map((t) => (
              <option key={t.id} value={t.id}>
                {t.name}
              </option>
            ))}
          </select>

          <input
            type="date"
            value={dateFilter}
            onChange={(e) => setDateFilter(e.target.value)}
            className="bg-cinema-elevated border border-cinema-border rounded-xl px-3 py-2 text-white"
            aria-label="Filter by date"
          />
        </div>

        {loading ? (
          <LoadingSkeleton count={5} />
        ) : filteredNowShowing.length === 0 ? (
          <EmptyState
            title="No matching movies currently screening"
            description="No verified screenings match this filter combination in the selected city."
          />
        ) : (
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-5">
            {filteredNowShowing.map((movie) => (
              <MovieCard key={movie.id} movie={movie} />
            ))}
          </div>
        )}
      </section>

      {/* Browse by Language */}
      <section className="space-y-4">
        <div className="flex items-center gap-2">
          <Globe className="w-5 h-5 text-cinema-red" />
          <h2 className="text-xl font-extrabold text-white tracking-tight">Browse by Language</h2>
        </div>
        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-3">
          {BROWSE_LANGUAGES.map((lang) => (
            <Link
              key={lang}
              to={`/movies?language=${encodeURIComponent(lang)}`}
              className="rounded-2xl bg-cinema-surface border border-cinema-border hover:border-cinema-red px-4 py-4 text-center transition group"
            >
              <div className="text-sm font-bold text-white group-hover:text-cinema-red transition">
                {lang}
              </div>
              <div className="text-[11px] text-slate-400 mt-0.5">Explore Movies</div>
            </Link>
          ))}
        </div>
      </section>

      {/* Coming Soon */}
      <section className="space-y-5">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="text-2xl font-extrabold text-white tracking-tight">Coming Soon</h2>
            <p className="text-sm text-slate-400">
              Verified upcoming theatrical releases — advance hype &amp; trailers
            </p>
          </div>
          <Link
            to="/movies?status=COMING_SOON"
            className="text-sm font-semibold text-cinema-red flex items-center gap-1"
          >
            View All <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-5">
          {comingSoon.map((movie) => (
            <MovieCard key={movie.id} movie={movie} />
          ))}
        </div>
      </section>

      {/* Popular Theatres in Selected City */}
      <section className="space-y-5">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="text-2xl font-extrabold text-white tracking-tight">
              Popular Theatres in {selectedCity?.name || 'Hyderabad'}
            </h2>
            <p className="text-sm text-slate-400">
              Verified multiplexes and heritage single-screen theatres with live showtimes
            </p>
          </div>
          <Link
            to="/cinemas"
            className="text-sm font-semibold text-cinema-red flex items-center gap-1"
          >
            All Cinemas <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
          {theatres.slice(0, 6).map((t) => (
            <TheatreCard key={t.id} theatre={t} />
          ))}
        </div>
      </section>

      {/* Explore Cities (5 Regions) */}
      <section className="space-y-4">
        <div className="flex items-center gap-2">
          <MapPin className="w-5 h-5 text-cinema-red" />
          <div>
            <h2 className="text-2xl font-extrabold text-white tracking-tight">Explore Cities</h2>
            <p className="text-sm text-slate-400">
              Switch regions to discover local multiplexes, single screens, and regional cinema
            </p>
          </div>
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4">
          {regionalExploreCards.map((card) => {
            const isActive =
              selectedCity?.regionGroup?.toLowerCase() === card.label.toLowerCase() ||
              selectedCity?.name?.toLowerCase() === card.label.toLowerCase();
            return (
              <button
                key={card.label}
                type="button"
                onClick={() => handleRegionClick(card)}
                className={`rounded-2xl p-5 border text-left transition ${
                  isActive
                    ? 'bg-cinema-red/15 border-cinema-red'
                    : 'bg-cinema-surface border-cinema-border hover:border-slate-500'
                }`}
              >
                <div className="flex items-center justify-between">
                  <span className="text-base font-extrabold text-white">{card.label}</span>
                  <MapPin
                    className={`w-4 h-4 ${isActive ? 'text-cinema-red' : 'text-slate-400'}`}
                  />
                </div>
                <p className="text-xs text-slate-400 mt-1.5">{card.sub}</p>
              </button>
            );
          })}
        </div>
      </section>

      {/* Offers Section (Verified vs Promotional Placeholder) */}
      <section className="space-y-5">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <Tag className="w-6 h-6 text-emerald-400" />
            <div>
              <h2 className="text-2xl font-extrabold text-white tracking-tight">
                Offers &amp; Discounts
              </h2>
              <p className="text-sm text-slate-400">
                Verified CineBook promo codes &amp; partner offer slots
              </p>
            </div>
          </div>
          <Link to="/offers" className="text-sm font-semibold text-cinema-red flex items-center gap-1">
            All Offers <ArrowRight className="w-4 h-4" />
          </Link>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          {offers.map((offer) => (
            <div
              key={offer.id}
              className={`rounded-2xl border p-5 flex flex-col justify-between gap-4 ${
                offer.verified
                  ? 'bg-gradient-to-br from-cinema-surface to-cinema-elevated border-cinema-border'
                  : 'bg-cinema-surface/50 border-dashed border-slate-700'
              }`}
            >
              <div className="space-y-2.5">
                <span
                  className={`inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[10px] font-extrabold uppercase ${
                    offer.verified
                      ? 'bg-emerald-500/20 text-emerald-300 border border-emerald-500/30'
                      : 'bg-slate-700/60 text-slate-300 border border-slate-600'
                  }`}
                >
                  {offer.badgeText}
                </span>
                <h3 className="text-sm font-bold text-white">{offer.title}</h3>
                <p className="text-xs text-slate-400 leading-relaxed">{offer.subtitle}</p>
              </div>
              {offer.couponCode ? (
                <div className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-cinema-red/15 border border-cinema-red/40 text-cinema-red font-mono text-xs font-extrabold w-fit">
                  <TicketIcon className="w-3.5 h-3.5" />
                  {offer.couponCode}
                </div>
              ) : (
                <span className="text-[11px] text-slate-500 italic">No external bank offer active</span>
              )}
            </div>
          ))}
        </div>
      </section>
    </div>
  );
};
