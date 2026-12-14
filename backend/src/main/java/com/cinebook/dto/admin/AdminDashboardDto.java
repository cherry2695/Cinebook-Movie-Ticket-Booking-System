package com.cinebook.dto.admin;

import com.cinebook.dto.booking.BookingDto;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class AdminDashboardDto {
    private long totalUsers;
    private long totalMovies;
    private long totalTheatres;
    private long totalShows;
    private long totalBookings;
    private long confirmedBookings;
    private long cancelledBookings;
    private BigDecimal totalRevenue;
    private List<PopularMovieStat> popularMovies;
    private List<BookingDto> recentBookings;
    private List<BookingTrendPoint> bookingTrends;

    @Data
    @Builder
    public static class PopularMovieStat {
        private Long movieId;
        private String title;
        private long bookingsCount;
        private BigDecimal revenue;
    }

    @Data
    @Builder
    public static class BookingTrendPoint {
        private String date;
        private long bookingsCount;
        private BigDecimal revenue;
    }
}
