import { apiClient } from './axiosClient';
import { City, Theatre, TheatreMoviesResponse } from '../types';

export const cityTheatreApi = {
  getCities: (search?: string) =>
    apiClient.get<City[]>('/cities', { params: search ? { search } : {} }).then((r) => r.data),

  getCityById: (cityId: number) =>
    apiClient.get<City>(`/cities/${cityId}`).then((r) => r.data),

  getTheatres: (cityId?: number) =>
    apiClient.get<Theatre[]>('/theatres', { params: cityId ? { cityId } : {} }).then((r) => r.data),

  getTheatresByCity: (cityId: number) =>
    apiClient.get<Theatre[]>(`/theatres/city/${cityId}`).then((r) => r.data),

  getTheatreById: (id: number) => apiClient.get<Theatre>(`/theatres/${id}`).then((r) => r.data),

  getTheatreMovies: (theatreId: number, date?: string) =>
    apiClient
      .get<TheatreMoviesResponse>(`/theatres/${theatreId}/movies`, { params: date ? { date } : {} })
      .then((r) => r.data),
};
