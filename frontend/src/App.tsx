import { BrowserRouter, Route, Routes, Navigate } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
import { AuthProvider } from './context/AuthContext';
import { CityProvider } from './context/CityContext';
import { ErrorBoundary } from './components/common/ErrorBoundary';
import { ProtectedRoute } from './components/common/ProtectedRoute';
import { Navbar } from './components/layout/Navbar';
import { Footer } from './components/layout/Footer';
import { CitySelectorModal } from './components/layout/CitySelectorModal';

import { HomePage } from './pages/public/HomePage';
import { MoviesPage } from './pages/public/MoviesPage';
import { MovieDetailsPage } from './pages/public/MovieDetailsPage';
import { TheatresPage } from './pages/public/TheatresPage';
import { TheatreDetailsPage } from './pages/public/TheatreDetailsPage';
import { SearchResultsPage } from './pages/public/SearchResultsPage';
import { OffersPage } from './pages/public/OffersPage';
import { LoginPage } from './pages/public/LoginPage';
import { RegisterPage } from './pages/public/RegisterPage';
import { VerifyTicketPage } from './pages/public/VerifyTicketPage';

import { TheatreSelectionPage } from './pages/booking/TheatreSelectionPage';
import { SeatSelectionPage } from './pages/booking/SeatSelectionPage';
import { FoodSelectionPage } from './pages/booking/FoodSelectionPage';
import { CheckoutPage } from './pages/booking/CheckoutPage';
import { PaymentPage } from './pages/booking/PaymentPage';
import { TicketConfirmationPage } from './pages/booking/TicketConfirmationPage';

import { UserProfilePage } from './pages/user/UserProfilePage';
import { MyBookingsPage } from './pages/user/MyBookingsPage';
import { BookingDetailsPage } from './pages/user/BookingDetailsPage';

import { AdminDashboardPage } from './pages/admin/AdminDashboardPage';
import { AdminMoviesPage } from './pages/admin/AdminMoviesPage';
import { AdminTheatresPage } from './pages/admin/AdminTheatresPage';
import { AdminShowsPage } from './pages/admin/AdminShowsPage';
import { AdminBookingsPage } from './pages/admin/AdminBookingsPage';
import { AdminUsersPage } from './pages/admin/AdminUsersPage';

export default function App() {
  return (
    <ErrorBoundary>
      <BrowserRouter>
        <AuthProvider>
          <CityProvider>
            <div className="min-h-screen flex flex-col bg-[#0B0E14] text-white">
              <Navbar />
              <CitySelectorModal />
              <main className="flex-1">
                <Routes>
                  {/* Public Routes */}
                  <Route path="/" element={<HomePage />} />
                  <Route path="/movies" element={<MoviesPage />} />
                  <Route path="/movies/:id" element={<MovieDetailsPage />} />
                  <Route path="/cinemas" element={<TheatresPage />} />
                  <Route path="/theatres/:theatreId" element={<TheatreDetailsPage />} />
                  <Route path="/search" element={<SearchResultsPage />} />
                  <Route path="/offers" element={<OffersPage />} />
                  <Route path="/login" element={<LoginPage />} />
                  <Route path="/register" element={<RegisterPage />} />
                  <Route path="/verify-ticket/:qrToken" element={<VerifyTicketPage />} />

                  {/* Booking Discovery & Interactive Seat Selection */}
                  <Route path="/book/movie/:movieId" element={<TheatreSelectionPage />} />
                  <Route path="/book/show/:showId/seats" element={<SeatSelectionPage />} />

                  {/* Protected Booking Checkout Flow */}
                  <Route
                    path="/book/lock/:lockId/food"
                    element={
                      <ProtectedRoute>
                        <FoodSelectionPage />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/book/lock/:lockId/checkout"
                    element={
                      <ProtectedRoute>
                        <CheckoutPage />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/book/payment/:bookingId"
                    element={
                      <ProtectedRoute>
                        <PaymentPage />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/book/confirmation/:bookingId"
                    element={
                      <ProtectedRoute>
                        <TicketConfirmationPage />
                      </ProtectedRoute>
                    }
                  />

                  {/* User Dashboard Routes */}
                  <Route
                    path="/profile"
                    element={
                      <ProtectedRoute>
                        <UserProfilePage />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/my-bookings"
                    element={
                      <ProtectedRoute>
                        <MyBookingsPage />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/bookings/:bookingId"
                    element={
                      <ProtectedRoute>
                        <BookingDetailsPage />
                      </ProtectedRoute>
                    }
                  />

                  {/* Admin Dashboard Routes */}
                  <Route
                    path="/admin"
                    element={
                      <ProtectedRoute requireAdmin>
                        <AdminDashboardPage />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/admin/movies"
                    element={
                      <ProtectedRoute requireAdmin>
                        <AdminMoviesPage />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/admin/theatres"
                    element={
                      <ProtectedRoute requireAdmin>
                        <AdminTheatresPage />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/admin/shows"
                    element={
                      <ProtectedRoute requireAdmin>
                        <AdminShowsPage />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/admin/bookings"
                    element={
                      <ProtectedRoute requireAdmin>
                        <AdminBookingsPage />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/admin/users"
                    element={
                      <ProtectedRoute requireAdmin>
                        <AdminUsersPage />
                      </ProtectedRoute>
                    }
                  />

                  <Route path="*" element={<Navigate to="/" replace />} />
                </Routes>
              </main>
              <Footer />
            </div>
            <Toaster
              position="top-right"
              toastOptions={{
                style: {
                  background: '#131824',
                  color: '#F8FAFC',
                  border: '1px solid #273147',
                },
              }}
            />
          </CityProvider>
        </AuthProvider>
      </BrowserRouter>
    </ErrorBoundary>
  );
}
