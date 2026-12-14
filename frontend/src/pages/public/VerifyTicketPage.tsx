import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { CheckCircle2, XCircle } from 'lucide-react';
import { bookingApi } from '../../api/bookingApi';
import { Booking } from '../../types';

export const VerifyTicketPage: React.FC = () => {
  const { qrToken } = useParams<{ qrToken: string }>();
  const [ticket, setTicket] = useState<Booking | null>(null);
  const [error, setError] = useState(false);

  useEffect(() => {
    if (!qrToken) return;
    bookingApi
      .verifyTicketByQrToken(qrToken)
      .then(setTicket)
      .catch(() => setError(true));
  }, [qrToken]);

  return (
    <div className="max-w-lg mx-auto px-4 py-16">
      <div className="rounded-3xl bg-cinema-surface border border-cinema-border p-8 text-center space-y-4">
        {error ? (
          <>
            <XCircle className="w-12 h-12 text-rose-500 mx-auto" />
            <h1 className="text-xl font-bold text-white">Invalid Ticket Token</h1>
            <p className="text-sm text-slate-400">No matching CineBook e-ticket was found.</p>
          </>
        ) : !ticket ? (
          <p className="text-sm text-slate-400">Verifying ticket...</p>
        ) : (
          <>
            <CheckCircle2 className="w-12 h-12 text-emerald-400 mx-auto" />
            <h1 className="text-2xl font-extrabold text-white">{ticket.movieTitle}</h1>
            <p className="text-sm font-mono text-cinema-red font-bold">{ticket.bookingReference}</p>
            <div className="text-sm text-slate-300 space-y-1">
              <p>
                {ticket.theatreName} ({ticket.cityName}) • {ticket.screenName}
              </p>
              <p>
                {ticket.showDate} at {ticket.startTime?.slice(0, 5)}
              </p>
              <p>Seats: {ticket.seats.map((s) => s.seatCode).join(', ')}</p>
              <p className="font-bold text-emerald-400 pt-2">Status: {ticket.status}</p>
            </div>
          </>
        )}
      </div>
    </div>
  );
};
