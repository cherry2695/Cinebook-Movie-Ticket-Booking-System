import React from 'react';

export const LoadingSkeleton: React.FC<{ count?: number; variant?: 'card' | 'list' }> = ({
  count = 4,
  variant = 'card',
}) => {
  if (variant === 'list') {
    return (
      <div className="space-y-3">
        {Array.from({ length: count }).map((_, i) => (
          <div key={i} className="h-24 rounded-xl bg-cinema-surface border border-cinema-border animate-pulse" />
        ))}
      </div>
    );
  }

  return (
    <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-5">
      {Array.from({ length: count }).map((_, i) => (
        <div key={i} className="rounded-xl bg-cinema-surface border border-cinema-border overflow-hidden animate-pulse">
          <div className="aspect-[2/3] bg-cinema-elevated" />
          <div className="p-3.5 space-y-2">
            <div className="h-4 bg-cinema-elevated rounded w-3/4" />
            <div className="h-3 bg-cinema-elevated rounded w-1/2" />
          </div>
        </div>
      ))}
    </div>
  );
};
