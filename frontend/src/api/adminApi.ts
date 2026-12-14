import { apiClient } from './axiosClient';
import {
  AdminDashboardStats,
  Booking,
  BookingStatus,
  Movie,
  MovieStatus,
  PageResponse,
  Screen,
  Show,
  ShowFormat,
  ShowStatus,
  Theatre,
  User,
} from '../types';

export const adminApi = {
  getDashboard: () => apiClient.get<AdminDashboardStats>('/admin/dashboard').then((r) => r.data),

  createMovie: (payload: Omit<Movie, 'id'>) =>
    apiClient.post<Movie>('/admin/movies', payload).then((r) => r.data),

  updateMovie: (id: number, payload: Omit<Movie, 'id'>) =>
    apiClient.put<Movie>(`/admin/movies/${id}`, payload).then((r) => r.data),

  updateMovieStatus: (id: number, status: MovieStatus) =>
    apiClient.patch<Movie>(`/admin/movies/${id}/status`, null, { params: { status } }).then((r) => r.data),

  deleteMovie: (id: number) => apiClient.delete(`/admin/movies/${id}`).then((r) => r.data),

  getTheatres: () => apiClient.get<Theatre[]>('/admin/theatres').then((r) => r.data),

  createTheatre: (payload: {
    cityId: number;
    name: string;
    address: string;
    facilities: string;
    contactInfo: string;
    totalScreens: number;
    active?: boolean;
  }) => apiClient.post<Theatre>('/admin/theatres', payload).then((r) => r.data),

  updateTheatre: (
    id: number,
    payload: {
      cityId: number;
      name: string;
      address: string;
      facilities: string;
      contactInfo: string;
      totalScreens: number;
      active?: boolean;
    }
  ) => apiClient.put<Theatre>(`/admin/theatres/${id}`, payload).then((r) => r.data),

  deleteTheatre: (id: number) => apiClient.delete(`/admin/theatres/${id}`).then((r) => r.data),

  addScreen: (
    theatreId: number,
    payload: {
      name: string;
      rowsCount: number;
      seatsPerRow: number;
      silverRows: number;
      goldRows: number;
      premiumRows: number;
      aisleAfterColumn: number;
    }
  ) => apiClient.post<Screen>(`/admin/theatres/${theatreId}/screens`, payload).then((r) => r.data),

  updateScreen: (
    screenId: number,
    payload: {
      name: string;
      rowsCount: number;
      seatsPerRow: number;
      silverRows: number;
      goldRows: number;
      premiumRows: number;
      aisleAfterColumn: number;
    }
  ) => apiClient.put<Screen>(`/admin/screens/${screenId}`, payload).then((r) => r.data),

  getShows: () => apiClient.get<Show[]>('/admin/shows').then((r) => r.data),

  createShow: (payload: {
    movieId: number;
    theatreId: number;
    screenId: number;
    showDate: string;
    startTime: string;
    endTime?: string;
    language: string;
    format: ShowFormat;
    silverPrice: number;
    goldPrice: number;
    premiumPrice: number;
  }) => apiClient.post<Show>('/admin/shows', payload).then((r) => r.data),

  updateShow: (
    id: number,
    payload: {
      movieId: number;
      theatreId: number;
      screenId: number;
      showDate: string;
      startTime: string;
      endTime?: string;
      language: string;
      format: ShowFormat;
      silverPrice: number;
      goldPrice: number;
      premiumPrice: number;
      status?: ShowStatus;
    }
  ) => apiClient.put<Show>(`/admin/shows/${id}`, payload).then((r) => r.data),

  cancelShow: (id: number) => apiClient.delete(`/admin/shows/${id}`).then((r) => r.data),

  getBookings: (params: { search?: string; status?: BookingStatus | ''; page?: number; size?: number }) =>
    apiClient
      .get<PageResponse<Booking>>('/admin/bookings', {
        params: {
          search: params.search || undefined,
          status: params.status || undefined,
          page: params.page ?? 0,
          size: params.size ?? 15,
        },
      })
      .then((r) => r.data),

  getUsers: (params: { search?: string; page?: number; size?: number }) =>
    apiClient.get<PageResponse<User>>('/admin/users', { params }).then((r) => r.data),

  toggleUserActive: (id: number) =>
    apiClient.patch<User>(`/admin/users/${id}/toggle-active`).then((r) => r.data),
};
