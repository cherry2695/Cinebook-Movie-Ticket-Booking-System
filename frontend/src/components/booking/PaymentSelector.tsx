import React from 'react';
import { CreditCard, Landmark, Smartphone, WalletCards } from 'lucide-react';
import { PaymentMethod } from '../../types';

interface PaymentSelectorProps {
  selected: PaymentMethod;
  onChange: (method: PaymentMethod) => void;
}

const METHODS: { id: PaymentMethod; label: string; sub: string; icon: React.ReactNode }[] = [
  {
    id: 'UPI',
    label: 'UPI (GPay / PhonePe / Paytm)',
    sub: 'Simulated instant UPI approval',
    icon: <Smartphone className="w-5 h-5 text-emerald-400" />,
  },
  {
    id: 'CREDIT_CARD',
    label: 'Credit Card',
    sub: 'Visa / Mastercard / RuPay (Simulated)',
    icon: <CreditCard className="w-5 h-5 text-sky-400" />,
  },
  {
    id: 'DEBIT_CARD',
    label: 'Debit Card',
    sub: 'All major Indian bank debit cards (Simulated)',
    icon: <WalletCards className="w-5 h-5 text-purple-400" />,
  },
  {
    id: 'NET_BANKING',
    label: 'Net Banking',
    sub: 'HDFC / ICICI / SBI / Axis (Simulated)',
    icon: <Landmark className="w-5 h-5 text-amber-400" />,
  },
];

export const PaymentSelector: React.FC<PaymentSelectorProps> = ({ selected, onChange }) => {
  return (
    <div className="space-y-3">
      {METHODS.map((m) => {
        const active = selected === m.id;
        return (
          <button
            key={m.id}
            type="button"
            onClick={() => onChange(m.id)}
            className={`w-full flex items-center gap-4 p-4 rounded-xl border text-left transition ${
              active
                ? 'bg-cinema-red/10 border-cinema-red shadow-md shadow-cinema-red/10'
                : 'bg-cinema-elevated/60 border-cinema-border hover:border-slate-500'
            }`}
          >
            <div className="w-10 h-10 rounded-xl bg-cinema-surface border border-cinema-border flex items-center justify-center shrink-0">
              {m.icon}
            </div>
            <div className="flex-1">
              <div className="text-sm font-bold text-white">{m.label}</div>
              <div className="text-xs text-slate-400">{m.sub}</div>
            </div>
            <div
              className={`w-5 h-5 rounded-full border-2 flex items-center justify-center ${
                active ? 'border-cinema-red' : 'border-slate-500'
              }`}
            >
              {active && <div className="w-2.5 h-2.5 rounded-full bg-cinema-red" />}
            </div>
          </button>
        );
      })}
    </div>
  );
};
