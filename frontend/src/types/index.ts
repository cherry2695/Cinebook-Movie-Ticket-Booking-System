export type UserRole = 'USER' | 'ADMIN';
export type MovieStatus = 'NOW_SHOWING' | 'COMING_SOON' | 'NO_LONGER_SCREENING';
export type ShowFormat = '2D' | '3D' | 'IMAX';
export type ShowStatus = 'ACTIVE' | 'CANCELLED';
export type TheatreType = 'MULTIPLEX' | 'SINGLE_SCREEN';
export type SeatCategory = 'SILVER' | 'GOLD' | 'PLATINUM' | 'RECLINER';
export type ShowSeatStatus = 'AVAILABLE' | 'LOCKED' | 'BOOKED';
export type SeatLockStatus = 'ACTIVE' | 'RELEASED' | 'EXPIRED' | 'CONFIRMED';
export type FoodCategory = 'POPCORN' | 'BEVERAGES' | 'SNACKS' | 'COMBOS';
export type DiscountType = 'PERCENTAGE' | 'FLAT';
export type BookingStatus = 'PENDING' | 'CONFIRMED' | 'CANCELLED' | 'FAILED' | 'EXPIRED';
export type PaymentMethod = 'UPI' | 'CREDIT_CARD' | 'DEBIT_CARD' | 'NET_BANKING';
export type PaymentStatus = 'PENDING' | 'SUCCESS' | 'FAILED' | 'REFUNDED';

export interface User {
  id: number;
  fullName: string;
  email: string;
  mobileNumber: string;
  role: UserRole;
  active: boolean;
  createdAt: string;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  user: User;
}

export interface City {
  id: number;
  name: string;
  state: string;
  regionGroup: string;
  active: boolean;
}

export interface CastMember {
  actorName: string;
  roleName?: string | null;
  avatarUrl?: string | null;
}

export interface CrewMember {
  memberName: string;
  roleTitle: string;
  avatarUrl?: string | null;
}

export interface Movie {
  id: number;
  title: string;
  description: string;
  posterUrl: string;
  bannerUrl: string;
  genre: string;
  language: string;
  durationMinutes: number;
  releaseDate: string;
  certification: string;
  director: string;
  castMembers: string;
  rating: number;
  ratingSource?: string | null;
  votesLabel?: string | null;
  formatsSupported?: string;
  tmdbId?: number | null;
  sourceName?: string;
  lastUpdatedAt?: string;
  trailerUrl?: string | null;
  status: MovieStatus;
  languages?: string[] | null;
  genres?: string[] | null;
  cast?: CastMember[] | null;
  crew?: CrewMember[] | null;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface Screen {
  id: number;
  theatreId: number;
  theatreName: string;
  name: string;
  seatCapacity: number;
  layoutConfig: string;
}

export interface Theatre {
  id: number;
  cityId: number;
  cityName: string;
  state: string;
  name: string;
  address: string;
  locality?: string;
  theatreType: TheatreType;
  facilities: string;
  contactInfo: string;
  latitude?: number | null;
  longitude?: number | null;
  googleMapsUrl?: string | null;
  imageUrl?: string | null;
  sourceName?: string;
  lastVerifiedAt?: string;
  totalScreens: number;
  active: boolean;
  operationalStatus?: string;
  availableMoviesCount?: number;
  screens?: Screen[] | null;
}

export interface Show {
  id: number;
  movieId: number;
  movieTitle: string;
  moviePosterUrl: string;
  theatreId: number;
  theatreName: string;
  theatreAddress: string;
  cityId: number;
  cityName: string;
  screenId: number;
  screenName: string;
  showDate: string;
  startTime: string;
  endTime: string;
  language: string;
  format: ShowFormat;
  silverPrice: number;
  goldPrice: number;
  platinumPrice?: number;
  reclinerPrice?: number;
  premiumPrice: number;
  startingPrice: number;
  availableSeats: number;
  totalSeats: number;
  status: ShowStatus;
  verified?: boolean;
  sourceName?: string;
}

export interface TheatreMoviesResponse {
  theatre: Theatre;
  movies: {
    movie: Movie;
    shows: Show[];
  }[];
}

export interface GlobalSearchResponse {
  movies: Movie[];
  theatres: Theatre[];
  matchedLanguages: string[];
  matchedActors: string[];
}

export interface Offer {
  id: number;
  title: string;
  subtitle: string;
  couponCode?: string | null;
  badgeText: string;
  verified: boolean;
  active: boolean;
  validUntil?: string | null;
}

export interface ShowSeat {
  showSeatId: number;
  seatId: number;
  rowLabel: string;
  seatNumber: number;
  seatCode: string;
  category: SeatCategory;
  rowIndex: number;
  colIndex: number;
  aisleAfter: boolean;
  status: ShowSeatStatus;
  price: number;
  lockedByCurrentUser: boolean;
  lockExpiresAt?: string | null;
}

export interface ShowSeatLayoutResponse {
  show: Show;
  seats: ShowSeat[];
}

export interface SeatLockResponse {
  lockId: number;
  lockToken: string;
  showId: number;
  show: Show;
  status: SeatLockStatus;
  expiresAt: string;
  remainingSeconds: number;
  ticketSubtotal: number;
  seats: ShowSeat[];
}

export interface FoodItem {
  id: number;
  name: string;
  category: FoodCategory;
  description: string;
  imageUrl: string;
  price: number;
  available: boolean;
  isVeg: boolean;
}

export interface FoodCartItem {
  foodItem: FoodItem;
  quantity: number;
}

export interface Coupon {
  id: number;
  code: string;
  description: string;
  discountType: DiscountType;
  discountValue: number;
  minOrderAmount: number;
  maxDiscountAmount?: number | null;
  validUntil: string;
}

export interface CouponValidationResponse {
  valid: boolean;
  code: string;
  description?: string;
  discountAmount: number;
  message: string;
}

export interface Payment {
  id: number;
  paymentReference: string;
  bookingId: number;
  bookingReference: string;
  bookingStatus: BookingStatus;
  paymentMethod: PaymentMethod;
  amount: number;
  status: PaymentStatus;
  transactionId?: string | null;
  failureReason?: string | null;
  paidAt?: string | null;
  createdAt: string;
}

export interface BookingSeat {
  id: number;
  seatCode: string;
  category: SeatCategory;
  price: number;
}

export interface BookingFoodItem {
  id: number;
  foodItemId: number;
  itemName: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
}

export interface Booking {
  id: number;
  bookingReference: string;
  qrToken: string;
  qrCodeBase64?: string | null;
  status: BookingStatus;
  userId: number;
  userName: string;
  userEmail: string;
  showId: number;
  movieId: number;
  movieTitle: string;
  moviePosterUrl: string;
  movieCertification: string;
  movieLanguage: string;
  showFormat: ShowFormat;
  theatreId: number;
  theatreName: string;
  theatreAddress: string;
  cityName: string;
  screenName: string;
  showDate: string;
  startTime: string;
  endTime: string;
  seatLockId?: number | null;
  lockExpiresAt?: string | null;
  ticketSubtotal: number;
  foodSubtotal: number;
  convenienceFee: number;
  taxAmount: number;
  discountAmount: number;
  totalAmount: number;
  couponCode?: string | null;
  cancellable: boolean;
  cancelledAt?: string | null;
  cancellationReason?: string | null;
  createdAt: string;
  seats: BookingSeat[];
  foodItems: BookingFoodItem[];
  payments: Payment[];
}

export interface Review {
  id: number;
  movieId: number;
  userId: number;
  userName: string;
  rating: number;
  comment: string;
  createdAt: string;
}

export interface MovieReviewSummary {
  movieId: number;
  averageRating: number;
  totalReviews: number;
  reviews: Review[];
}

export interface AdminDashboardStats {
  totalUsers: number;
  totalMovies: number;
  totalTheatres: number;
  totalShows: number;
  totalBookings: number;
  confirmedBookings: number;
  cancelledBookings: number;
  totalRevenue: number;
  popularMovies: {
    movieId: number;
    title: string;
    bookingsCount: number;
    revenue: number;
  }[];
  recentBookings: Booking[];
  bookingTrends: {
    date: string;
    bookingsCount: number;
    revenue: number;
  }[];
}
