package com.cinebook.service;

import com.cinebook.dto.admin.AdminDashboardDto;
import com.cinebook.dto.booking.BookingDto;
import com.cinebook.entity.Booking;
import com.cinebook.entity.enums.BookingStatus;
import com.cinebook.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminAnalyticsService {

    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final ShowRepository showRepository;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;

    @Transactional(readOnly = true)
    public AdminDashboardDto getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalMovies = movieRepository.count();
        long totalTheatres = theatreRepository.count();
        long totalShows = showRepository.count();
        long totalBookings = bookingRepository.countRealBookings();
        long confirmedBookings = bookingRepository.countByStatus(BookingStatus.CONFIRMED);
        long cancelledBookings = bookingRepository.countByStatus(BookingStatus.CANCELLED);
        BigDecimal revenue = bookingRepository.sumConfirmedRevenue();

        List<AdminDashboardDto.PopularMovieStat> popularMovies = bookingRepository
                .findPopularMoviesByBookings(PageRequest.of(0, 5))
                .stream()
                .map(row -> AdminDashboardDto.PopularMovieStat.builder()
                        .movieId((Long) row[0])
                        .title((String) row[1])
                        .bookingsCount((Long) row[2])
                        .revenue((BigDecimal) row[3])
                        .build())
                .toList();

        List<Booking> latest = bookingRepository.searchBookings(null, null, PageRequest.of(0, 10)).getContent();
        List<BookingDto> recentBookings = latest.stream()
                .map(b -> bookingService.toDto(b, false))
                .toList();

        // Build 7-day booking trend from real database rows
        Map<LocalDate, long[]> countsByDate = new LinkedHashMap<>();
        Map<LocalDate, BigDecimal> revenueByDate = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            countsByDate.put(d, new long[]{0});
            revenueByDate.put(d, BigDecimal.ZERO);
        }

        List<Booking> allRecent = bookingRepository.searchBookings(null, BookingStatus.CONFIRMED, PageRequest.of(0, 500)).getContent();
        for (Booking b : allRecent) {
            LocalDate d = b.getCreatedAt().toLocalDate();
            if (countsByDate.containsKey(d)) {
                countsByDate.get(d)[0]++;
                revenueByDate.put(d, revenueByDate.get(d).add(b.getTotalAmount()));
            }
        }

        List<AdminDashboardDto.BookingTrendPoint> trends = countsByDate.entrySet().stream()
                .map(entry -> AdminDashboardDto.BookingTrendPoint.builder()
                        .date(entry.getKey().toString())
                        .bookingsCount(entry.getValue()[0])
                        .revenue(revenueByDate.get(entry.getKey()))
                        .build())
                .toList();

        return AdminDashboardDto.builder()
                .totalUsers(totalUsers)
                .totalMovies(totalMovies)
                .totalTheatres(totalTheatres)
                .totalShows(totalShows)
                .totalBookings(totalBookings)
                .confirmedBookings(confirmedBookings)
                .cancelledBookings(cancelledBookings)
                .totalRevenue(revenue != null ? revenue : BigDecimal.ZERO)
                .popularMovies(popularMovies)
                .recentBookings(recentBookings)
                .bookingTrends(trends)
                .build();
    }
}
