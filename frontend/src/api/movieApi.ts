import { apiClient } from './axiosClient';
import { Movie, MovieReviewSummary, MovieStatus, PageResponse, Review } from '../types';

export const movieApi = {
  getMovies: (params: {
    query?: string;
    status?: MovieStatus;
    genre?: string;
    language?: string;
    certification?: string;
    sortBy?: string;
    sortDir?: string;
    page?: number;
    size?: number;
  }) => apiClient.get<PageResponse<Movie>>('/movies', { params }).then((r) => r.data),

  searchMovies: (params: {
    q?: string;
    status?: MovieStatus;
    genre?: string;
    language?: string;
    certification?: string;
    sortBy?: string;
    sortDir?: string;
    page?: number;
    size?: number;
  }) => apiClient.get<PageResponse<Movie>>('/movies/search', { params }).then((r) => r.data),

  getNowShowing: () => apiClient.get<Movie[]>('/movies/now-showing').then((r) => r.data),

  getComingSoon: () => apiClient.get<Movie[]>('/movies/coming-soon').then((r) => r.data),

  getById: (id: number) => apiClient.get<Movie>(`/movies/${id}`).then((r) => r.data),

  getReviews: (movieId: number) =>
    apiClient.get<MovieReviewSummary>(`/reviews/movie/${movieId}`).then((r) => r.data),

  submitReview: (payload: { movieId: number; rating: number; comment: string }) =>
    apiClient.post<Review>('/reviews', payload).then((r) => r.data),
};
