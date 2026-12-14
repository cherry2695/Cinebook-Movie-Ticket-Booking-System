import { apiClient } from './axiosClient';
import { SeatLockResponse, Show, ShowSeatLayoutResponse } from '../types';

export const showSeatApi = {
  getShowsByMovie: (movieId: number, params?: { cityId?: number; date?: string }) =>
    apiClient.get<Show[]>(`/shows/movie/${movieId}`, { params }).then((r) => r.data),

  getShowsByTheatre: (theatreId: number, date?: string) =>
    apiClient.get<Show[]>(`/shows/theatre/${theatreId}`, { params: date ? { date } : {} }).then((r) => r.data),

  getShowById: (showId: number) => apiClient.get<Show>(`/shows/${showId}`).then((r) => r.data),

  getShowSeats: (showId: number) =>
    apiClient.get<ShowSeatLayoutResponse>(`/shows/${showId}/seats`).then((r) => r.data),

  createSeatLock: (payload: { showId: number; seatIds: number[] }) =>
    apiClient.post<SeatLockResponse>('/seat-locks', payload).then((r) => r.data),

  getSeatLock: (lockId: number) =>
    apiClient.get<SeatLockResponse>(`/seat-locks/${lockId}`).then((r) => r.data),

  releaseSeatLock: (lockId: number) =>
    apiClient.delete<{ message: string }>(`/seat-locks/${lockId}`).then((r) => r.data),
};
