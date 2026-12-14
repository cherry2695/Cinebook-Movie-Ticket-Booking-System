import { apiClient } from './axiosClient';
import {
  Booking,
  Coupon,
  CouponValidationResponse,
  FoodCategory,
  FoodItem,
  Offer,
  Payment,
  PaymentMethod,
} from '../types';

export const bookingApi = {
  getFoodItems: (category?: FoodCategory) =>
    apiClient.get<FoodItem[]>('/food-items', { params: category ? { category } : {} }).then((r) => r.data),

  getActiveCoupons: () => apiClient.get<Coupon[]>('/coupons/active').then((r) => r.data),

  getOffers: () => apiClient.get<Offer[]>('/offers').then((r) => r.data),

  validateCoupon: (payload: {
    code: string;
    seatLockId?: number;
    foodItems?: { foodItemId: number; quantity: number }[];
    orderAmount?: number;
  }) => apiClient.post<CouponValidationResponse>('/coupons/validate', payload).then((r) => r.data),

  createBooking: (payload: {
    seatLockId: number;
    foodItems?: { foodItemId: number; quantity: number }[];
    couponCode?: string;
  }) => apiClient.post<Booking>('/bookings', payload).then((r) => r.data),

  getMyBookings: () => apiClient.get<Booking[]>('/bookings/my').then((r) => r.data),

  getBookingById: (bookingId: number) =>
    apiClient.get<Booking>(`/bookings/${bookingId}`).then((r) => r.data),

  cancelBooking: (bookingId: number, reason?: string) =>
    apiClient.post<Booking>(`/bookings/${bookingId}/cancel`, { reason }).then((r) => r.data),

  downloadTicketPdf: async (bookingId: number, bookingReference: string) => {
    const response = await apiClient.get(`/bookings/${bookingId}/ticket.pdf`, {
      responseType: 'blob',
    });
    const url = window.URL.createObjectURL(new Blob([response.data], { type: 'application/pdf' }));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', `CineBook-Ticket-${bookingReference}.pdf`);
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  },

  processPayment: (payload: {
    bookingId: number;
    paymentMethod: PaymentMethod;
    simulateFailure?: boolean;
    paymentDetailLabel?: string;
  }) => apiClient.post<Payment>('/payments/process', payload).then((r) => r.data),

  verifyTicketByQrToken: (qrToken: string) =>
    apiClient.get<Booking>(`/tickets/verify/${qrToken}`).then((r) => r.data),
};
