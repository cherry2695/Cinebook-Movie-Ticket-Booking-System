import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Flame, Popcorn, Sparkles, Tag, Ticket as TicketIcon } from 'lucide-react';
import { movieApi } from '../../api/movieApi';
import { cityTheatreApi } from '../../api/cityTheatreApi';
import { bookingApi } from '../../api/bookingApi';
import { useCity } from '../../context/CityContext';
import { Coupon, FoodItem, Movie, Theatre } from '../../types';
import { MovieCarousel } from '../../components/movies/MovieCarousel';
import { MovieCard } from '../../components/movies/MovieCard';
import { TheatreCard } from '../../components/booking/TheatreCard';
import { LoadingSkeleton } from '../../components/common/LoadingSkeleton';
import { ImageWithFallback } from '../../components/common/ImageWithFallback';

export const HomePage: React.FC = () => {
  const { selectedCity } = useCity();
  const [nowShowing, setNowShowing] = useState<Movie[]>([]);
  const [comingSoon, setComingSoon] = useState<Movie[]>([]);
  const [theatres, setTheatres] = useState<Theatre[]>([]);
  const [coupons, setCoupons] = useState<Coupon[]>([]);
  const [foodItems, setFoodItems] = useState<FoodItem[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    Promise.all([
      movieApi.getNowShowing(),
      movieApi.getComingSoon(),
      bookingApi.getActiveCoupons(),
      bookingApi.getFoodItems(),
    ])
      .then(([now, soon, cps, food]) => {
        if (!active) return;
        setNowShowing(now);
        setComingSoon(soon);
        setCoupons(cps);
        setFoodItems(food.slice(0, 4));
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    if (!selectedCity) return;
    cityTheatreApi.getTheatresByCity(selectedCity.id).then(setTheatres).catch(() => setTheatres([]));
  }, [selectedCity]);

  const heroMovies = nowShowing.slice(0, 4);
  const trendingMovies = [...nowShowing].sort((a, b) => b.rating - a.rating).slice(0, 5);
  const recommendedMovies = nowShowing.slice(2, 7).length >= 5 ? nowShowing.slice(2, 7) : nowShowing.slice(0, 5);

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-14">
      {/* Hero Carousel */}
      {loading ? (
        <div className="h-[420px] rounded-3xl bg-cinema-surface border border-cinema-border animate-pulse" />
      ) : (
        <MovieCarousel movies={heroMovies} />
      )}

      {/* Now Showing */}
      <section className="space-y-5">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="text-2xl font-extrabold text-white tracking-tight">Now Showing</h2>
            <p className="text-sm text-slate-400">
              Catch the latest blockbusters in {selectedCity?.name || 'your city'}
            </p>
          </div>
          <Link
            to="/movies?status=NOW_SHOWING"
            className="text-sm font-semibold text-cinema-red hover:text-cinema-red-hover flex items-center gap-1"
          >
            See All <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
        {loading ? (
          <LoadingSkeleton count={5} />
        ) : (
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-5">
            {nowShowing.slice(0, 5).map((movie) => (
              <MovieCard key={movie.id} movie={movie} />
            ))}
          </div>
        )}
      </section>

      {/* Trending Movies */}
      <section className="space-y-5">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <Flame className="w-6 h-6 text-cinema-red" />
            <div>
              <h2 className="text-2xl font-extrabold text-white tracking-tight">Trending Movies</h2>
              <p className="text-sm text-slate-400">Top-rated audience favorites this week</p>
            </div>
          </div>
          <Link to="/movies" className="text-sm font-semibold text-cinema-red flex items-center gap-1">
            Explore <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
        {loading ? (
          <LoadingSkeleton count={5} />
        ) : (
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-5">
            {trendingMovies.map((movie) => (
              <MovieCard key={movie.id} movie={movie} />
            ))}
          </div>
        )}
      </section>

      {/* Recommended Movies */}
      <section className="space-y-5">
        <div className="flex items-center gap-2.5">
          <Sparkles className="w-6 h-6 text-amber-400" />
          <div>
            <h2 className="text-2xl font-extrabold text-white tracking-tight">Recommended For You</h2>
            <p className="text-sm text-slate-400">Curated picks across regional &amp; global cinema</p>
          </div>
        </div>
        {!loading && (
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-5">
            {recommendedMovies.map((movie) => (
              <MovieCard key={movie.id} movie={movie} />
            ))}
          </div>
        )}
      </section>

      {/* Coming Soon */}
      <section className="space-y-5">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="text-2xl font-extrabold text-white tracking-tight">Coming Soon</h2>
            <p className="text-sm text-slate-400">Upcoming premieres and highly anticipated releases</p>
          </div>
          <Link
            to="/movies?status=COMING_SOON"
            className="text-sm font-semibold text-cinema-red flex items-center gap-1"
          >
            View All <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
        {!loading && (
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-5">
            {comingSoon.map((movie) => (
              <MovieCard key={movie.id} movie={movie} />
            ))}
          </div>
        )}
      </section>

      {/* Popular Theatres in Selected City */}
      <section className="space-y-5">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="text-2xl font-extrabold text-white tracking-tight">
              Popular Theatres in {selectedCity?.name || 'Hyderabad'}
            </h2>
            <p className="text-sm text-slate-400">
              IMAX Laser, Dolby Atmos, and luxury recliner auditoriums near you
            </p>
          </div>
        </div>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {theatres.map((t) => (
            <TheatreCard key={t.id} theatre={t} />
          ))}
        </div>
      </section>

      {/* Exclusive Offers */}
      <section className="space-y-5">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <Tag className="w-6 h-6 text-emerald-400" />
            <div>
              <h2 className="text-2xl font-extrabold text-white tracking-tight">Exclusive Offers</h2>
              <p className="text-sm text-slate-400">Apply verified promo codes at checkout</p>
            </div>
          </div>
          <Link to="/offers" className="text-sm font-semibold text-cinema-red flex items-center gap-1">
            All Offers <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          {coupons.map((coupon) => (
            <div
              key={coupon.id}
              className="rounded-2xl bg-gradient-to-br from-cinema-surface to-cinema-elevated border border-cinema-border p-5 flex flex-col justify-between gap-4"
            >
              <div>
                <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-lg bg-cinema-red/15 border border-cinema-red/40 text-cinema-red font-mono text-xs font-extrabold">
                  <TicketIcon className="w-3.5 h-3.5" />
                  {coupon.code}
                </div>
                <p className="text-sm font-semibold text-white mt-3">{coupon.description}</p>
              </div>
              <p className="text-xs text-slate-400">
                Min. order Rs. {Number(coupon.minOrderAmount).toFixed(0)}
              </p>
            </div>
          ))}
        </div>
      </section>

      {/* Food & Beverage Promotions */}
      <section className="space-y-5">
        <div className="flex items-center gap-2.5">
          <Popcorn className="w-6 h-6 text-amber-400" />
          <div>
            <h2 className="text-2xl font-extrabold text-white tracking-tight">
              Cinema Snacks &amp; Gourmet Combos
            </h2>
            <p className="text-sm text-slate-400">
              Pre-order hot popcorn, nachos, and chilled beverages with your seats
            </p>
          </div>
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
          {foodItems.map((item) => (
            <div
              key={item.id}
              className="rounded-2xl bg-cinema-surface border border-cinema-border overflow-hidden"
            >
              <div className="h-36 overflow-hidden">
                <ImageWithFallback
                  src={item.imageUrl}
                  alt={item.name}
                  fallbackSrc="/images/food/popcorn-salted.svg"
                  className="w-full h-full object-cover"
                />
              </div>
              <div className="p-4">
                <span className="text-[10px] font-bold uppercase tracking-wider text-amber-400">
                  {item.category}
                </span>
                <h3 className="text-sm font-bold text-white mt-1 line-clamp-1">{item.name}</h3>
                <p className="text-xs text-slate-400 mt-1 line-clamp-2">{item.description}</p>
                <p className="text-sm font-extrabold text-white mt-3">Rs. {Number(item.price).toFixed(0)}</p>
              </div>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
};
