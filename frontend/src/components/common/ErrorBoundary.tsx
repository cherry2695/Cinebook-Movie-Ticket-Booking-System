import React from 'react';

interface ErrorBoundaryState {
  hasError: boolean;
}

export class ErrorBoundary extends React.Component<{ children: React.ReactNode }, ErrorBoundaryState> {
  constructor(props: { children: React.ReactNode }) {
    super(props);
    this.state = { hasError: false };
  }

  static getDerivedStateFromError(): ErrorBoundaryState {
    return { hasError: true };
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="min-h-screen bg-[#0B0E14] text-white flex flex-col items-center justify-center p-6 text-center">
          <h1 className="text-2xl font-bold text-cinema-red mb-2">Something went wrong</h1>
          <p className="text-slate-400 mb-6">An unexpected UI error occurred. Reload to continue.</p>
          <button
            onClick={() => window.location.reload()}
            className="px-5 py-2.5 rounded-lg bg-cinema-red hover:bg-cinema-red-hover font-semibold transition"
          >
            Reload CineBook
          </button>
        </div>
      );
    }
    return this.props.children;
  }
}
