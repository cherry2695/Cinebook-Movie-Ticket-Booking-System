import React, { useEffect, useState } from 'react';
import { Copy, Check, Tag } from 'lucide-react';
import { bookingApi } from '../../api/bookingApi';
import { Coupon } from '../../types';
import toast from 'react-hot-toast';

export const OffersPage: React.FC = () => {
  const [coupons, setCoupons] = useState<Coupon[]>([]);
  const [copied, setCopied] = useState<string | null>(null);

  useEffect(() => {
    bookingApi.getActiveCoupons().then(setCoupons).catch(() => {});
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
        <h1 className="text-3xl font-extrabold text-white">Exclusive CineBook Offers</h1>
        <p className="text-sm text-slate-400 mt-1">
          Copy any active promotional code and apply it on the Checkout screen
        </p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
        {coupons.map((c) => (
          <div
            key={c.id}
            className="rounded-2xl bg-cinema-surface border border-cinema-border p-6 flex flex-col justify-between gap-5"
          >
            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-lg bg-cinema-red/15 border border-cinema-red/40 text-cinema-red font-mono text-sm font-extrabold">
                  <Tag className="w-3.5 h-3.5" />
                  {c.code}
                </span>
                <span className="text-xs font-semibold text-emerald-400">ACTIVE</span>
              </div>
              <p className="text-sm font-semibold text-white">{c.description}</p>
              <p className="text-xs text-slate-400">
                Minimum Order: Rs. {Number(c.minOrderAmount).toFixed(0)}
                {c.maxDiscountAmount ? ` • Max Discount: Rs. ${Number(c.maxDiscountAmount).toFixed(0)}` : ''}
              </p>
            </div>

            <button
              onClick={() => copyCode(c.code)}
              className="w-full py-2.5 rounded-xl bg-cinema-elevated hover:bg-slate-700 border border-cinema-border text-xs font-bold text-white flex items-center justify-center gap-2 transition"
            >
              {copied === c.code ? (
                <>
                  <Check className="w-4 h-4 text-emerald-400" /> Copied!
                </>
              ) : (
                <>
                  <Copy className="w-4 h-4" /> Copy Coupon Code
                </>
              )}
            </button>
          </div>
        ))}
      </div>
    </div>
  );
};
