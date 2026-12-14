import React from 'react';
import { Plus, Minus, Trash2 } from 'lucide-react';
import { FoodItem } from '../../types';
import { ImageWithFallback } from '../common/ImageWithFallback';

interface FoodCardProps {
  item: FoodItem;
  quantity: number;
  onAdd: () => void;
  onIncrement: () => void;
  onDecrement: () => void;
  onRemove: () => void;
}

export const FoodCard: React.FC<FoodCardProps> = ({
  item,
  quantity,
  onAdd,
  onIncrement,
  onDecrement,
  onRemove,
}) => {
  return (
    <div className="rounded-2xl bg-cinema-surface border border-cinema-border overflow-hidden flex flex-col">
      <div className="relative h-40 overflow-hidden bg-cinema-elevated">
        <ImageWithFallback
          src={item.imageUrl}
          alt={item.name}
          fallbackSrc="/images/food/popcorn-salted.svg"
          className="w-full h-full object-cover"
        />
        <span className="absolute top-2.5 left-2.5 px-2.5 py-0.5 rounded-full bg-black/70 text-[10px] font-bold text-slate-200 uppercase">
          {item.category}
        </span>
        <span
          className={`absolute top-2.5 right-2.5 w-4 h-4 rounded-sm border flex items-center justify-center bg-black/70 ${
            item.isVeg ? 'border-emerald-400' : 'border-red-500'
          }`}
          title={item.isVeg ? 'Vegetarian' : 'Non-Vegetarian'}
        >
          <span
            className={`w-2 h-2 rounded-full ${item.isVeg ? 'bg-emerald-400' : 'bg-red-500'}`}
          />
        </span>
      </div>

      <div className="p-4 flex-1 flex flex-col justify-between gap-3">
        <div>
          <h4 className="font-bold text-white text-sm">{item.name}</h4>
          <p className="text-xs text-slate-400 mt-1 line-clamp-2">{item.description}</p>
        </div>

        <div className="flex items-center justify-between pt-2">
          <span className="text-base font-extrabold text-white">Rs. {Number(item.price).toFixed(0)}</span>
          {quantity === 0 ? (
            <button
              type="button"
              onClick={onAdd}
              className="px-4 py-1.5 rounded-lg bg-cinema-red hover:bg-cinema-red-hover text-xs font-bold text-white transition"
            >
              + Add
            </button>
          ) : (
            <div className="flex items-center gap-1.5">
              <div className="flex items-center rounded-lg bg-cinema-elevated border border-cinema-border">
                <button
                  type="button"
                  onClick={onDecrement}
                  className="p-1.5 text-slate-300 hover:text-white"
                  aria-label="Decrease quantity"
                >
                  <Minus className="w-3.5 h-3.5" />
                </button>
                <span className="px-2.5 text-xs font-bold text-white">{quantity}</span>
                <button
                  type="button"
                  onClick={onIncrement}
                  className="p-1.5 text-slate-300 hover:text-white"
                  aria-label="Increase quantity"
                >
                  <Plus className="w-3.5 h-3.5" />
                </button>
              </div>
              <button
                type="button"
                onClick={onRemove}
                className="p-1.5 rounded-lg text-rose-400 hover:bg-rose-500/10"
                aria-label="Remove item"
              >
                <Trash2 className="w-4 h-4" />
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
