import { apiClient } from './axiosClient';
import { AuthResponse, User } from '../types';

export const authApi = {
  register: (payload: {
    fullName: string;
    email: string;
    mobileNumber: string;
    password: string;
    confirmPassword: string;
  }) => apiClient.post<AuthResponse>('/auth/register', payload).then((r) => r.data),

  login: (payload: { email: string; password: string }) =>
    apiClient.post<AuthResponse>('/auth/login', payload).then((r) => r.data),

  refresh: () => apiClient.post<AuthResponse>('/auth/refresh').then((r) => r.data),

  logout: () => apiClient.post('/auth/logout').then((r) => r.data),

  me: () => apiClient.get<User>('/auth/me').then((r) => r.data),

  updateProfile: (payload: { fullName: string; mobileNumber: string }) =>
    apiClient.put<User>('/auth/profile', payload).then((r) => r.data),

  changePassword: (payload: {
    currentPassword: string;
    newPassword: string;
    confirmPassword: string;
  }) => apiClient.put<{ message: string }>('/auth/change-password', payload).then((r) => r.data),
};
