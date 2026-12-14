import React, { useEffect, useState } from 'react';
import { Copy, Check, Tag } from 'lucide-react';
import { bookingApi } from '../../api/bookingApi';
import { Offer } from '../../types';
import toast from 'react-hot-toast';

export const OffersPage: React.FC = () => {
  const [offers, setOffers] = useState<Offer[]>([]);
  const [copied, setCopied] = useState<string | null>(null);

  useEffect(() => {
    bookingApi.getOffers().then(setOffers).catch(() => {});
  }, []);

  const copyCode = (code: string) => {
    navigator.clipboard.writeText(code);
    setCopied(code);
    toast.success(`Copied ${code}`);
    setTimeout(() => setCopied(null), 2000);
  };

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-8">
      <div>
        <h1 className="text-3xl font-extrabold text-white">CineBook Offers &amp; Promotions</h1>
        <p className="text-sm text-slate-400 mt-1">
          Verified CineBook promo codes alongside transparent placeholder slots
        </p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
        {offers.map((o) => (
          <div
            key={o.id}
            className={`rounded-2xl border p-6 flex flex-col justify-between gap-5 ${
              o.verified
                ? 'bg-cinema-surface border-cinema-border'
                : 'bg-cinema-surface/50 border-dashed border-slate-700'
            }`}
          >
            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <span
                  className={`px-2.5 py-0.5 rounded-full text-[11px] font-bold ${
                    o.verified
                      ? 'bg-emerald-500/20 text-emerald-300 border border-emerald-500/30'
                      : 'bg-slate-700 text-slate-300'
                  }`}
                >
                  {o.badgeText}
                </span>
                {o.couponCode && (
                  <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-lg bg-cinema-red/15 border border-cinema-red/40 text-cinema-red font-mono text-xs font-extrabold">
                    <Tag className="w-3.5 h-3.5" />
                    {o.couponCode}
                  </span>
                )}
              </div>
              <h2 className="text-base font-bold text-white">{o.title}</h2>
              <p className="text-xs text-slate-400 leading-relaxed">{o.subtitle}</p>
            </div>

            {o.couponCode ? (
              <button
                onClick={() => copyCode(o.couponCode!)}
                className="w-full py-2.5 rounded-xl bg-cinema-elevated hover:bg-slate-700 border border-cinema-border text-xs font-bold text-white flex items-center justify-center gap-2 transition"
              >
                {copied === o.couponCode ? (
                  <>
                    <Check className="w-4 h-4 text-emerald-400" /> Copied!
                  </>
                ) : (
                  <>
                    <Copy className="w-4 h-4" /> Copy Coupon Code
                  </>
                )}
              </button>
            ) : (
              <div className="text-xs text-slate-500 italic">
                Promotional placeholder only — no active external bank discount.
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
};
