import React from 'react';
import { Film } from 'lucide-react';

interface EmptyStateProps {
  title: string;
  description: string;
  action?: React.ReactNode;
}

export const EmptyState: React.FC<EmptyStateProps> = ({ title, description, action }) => {
  return (
    <div className="rounded-2xl bg-cinema-surface/80 border border-cinema-border p-10 text-center flex flex-col items-center justify-center">
      <div className="w-14 h-14 rounded-2xl bg-cinema-elevated border border-cinema-border flex items-center justify-center mb-4 text-cinema-red">
        <Film className="w-7 h-7" />
      </div>
      <h3 className="text-lg font-semibold text-white mb-1">{title}</h3>
      <p className="text-sm text-slate-400 max-w-md mb-5">{description}</p>
      {action}
    </div>
  );
};
