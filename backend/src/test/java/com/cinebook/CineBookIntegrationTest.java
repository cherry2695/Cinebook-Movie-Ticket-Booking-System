package com.cinebook;

import com.cinebook.dto.auth.AuthResponse;
import com.cinebook.dto.auth.LoginRequest;
import com.cinebook.dto.auth.RegisterRequest;
import com.cinebook.dto.booking.BookingDto;
import com.cinebook.dto.booking.CreateBookingRequest;
import com.cinebook.dto.coupon.CouponValidateRequest;
import com.cinebook.dto.coupon.CouponValidationResponse;
import com.cinebook.dto.movie.MovieDto;
import com.cinebook.dto.movie.MovieRequest;
import com.cinebook.dto.payment.PaymentDto;
import com.cinebook.dto.payment.ProcessPaymentRequest;
import com.cinebook.dto.review.ReviewRequest;
import com.cinebook.dto.seatlock.SeatLockRequest;
import com.cinebook.dto.seatlock.SeatLockResponse;
import com.cinebook.dto.show.ShowDto;
import com.cinebook.dto.show.ShowRequest;
import com.cinebook.dto.show.ShowSeatDto;
import com.cinebook.dto.show.ShowSeatLayoutResponse;
import com.cinebook.dto.theatre.TheatreDto;
import com.cinebook.dto.theatre.TheatreRequest;
import com.cinebook.entity.SeatLock;
import com.cinebook.entity.enums.*;
import com.cinebook.repository.SeatLockRepository;
import com.cinebook.service.SeatLockService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CineBookIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SeatLockRepository seatLockRepository;

    @Autowired
    private SeatLockService seatLockService;

    private AuthResponse registerUser(String name, String email) throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setFullName(name);
        req.setEmail(email);
        req.setMobileNumber("9876543210");
        req.setPassword("Password@123");
        req.setConfirmPassword("Password@123");

        MvcResult res = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Set-Cookie"))
                .andReturn();

        return objectMapper.readValue(res.getResponse().getContentAsString(), AuthResponse.class);
    }

    private AuthResponse loginUser(String email, String password) throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail(email);
        req.setPassword(password);

        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readValue(res.getResponse().getContentAsString(), AuthResponse.class);
    }

    @Test
    void fullBookingFlowWithPaymentRetryDuplicatePreventionAndQrPdf() throws Exception {
        AuthResponse userAuth = registerUser("Priya Nair", "priya.test@cinebook.com");
        String token = userAuth.getAccessToken();

        // 1. Auth me
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("priya.test@cinebook.com"));

        // 2. Customer forbidden from admin endpoints
        mockMvc.perform(get("/api/admin/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        // 3. Discovery: cities, movies, search, shows, seats, offers, theatres
        mockMvc.perform(get("/api/cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").exists());

        mockMvc.perform(get("/api/offers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").exists());

        mockMvc.perform(get("/api/search").param("q", "Vrushakarma"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movies[0].title").value("Vrushakarma"));

        MvcResult theatresRes = mockMvc.perform(get("/api/theatres").param("city", "Hyderabad"))
                .andExpect(status().isOk())
                .andReturn();
        TheatreDto[] theatres = objectMapper.readValue(theatresRes.getResponse().getContentAsString(), TheatreDto[].class);
        assertThat(theatres.length).isGreaterThanOrEqualTo(30);

        TheatreDto singleScreenTheatre = java.util.Arrays.stream(theatres)
                .filter(t -> t.getTheatreType() == TheatreType.SINGLE_SCREEN)
                .findFirst()
                .orElseThrow();
        TheatreDto multiplexTheatre = java.util.Arrays.stream(theatres)
                .filter(t -> t.getTheatreType() == TheatreType.MULTIPLEX)
                .findFirst()
                .orElseThrow();

        mockMvc.perform(get("/api/theatres/" + multiplexTheatre.getId() + "/screens"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].seatCapacity").isNumber());

        // Single-screen theatre has 1 allocated movie for today; multiplex has 3 distinct titles
        String todayStr = LocalDate.now().toString();
        MvcResult ssMoviesRes = mockMvc.perform(get("/api/theatres/" + singleScreenTheatre.getId() + "/movies").param("date", todayStr))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(objectMapper.readTree(ssMoviesRes.getResponse().getContentAsString()).get("movies")).hasSize(1);

        MvcResult mxMoviesRes = mockMvc.perform(get("/api/theatres/" + multiplexTheatre.getId() + "/movies").param("date", todayStr))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(objectMapper.readTree(mxMoviesRes.getResponse().getContentAsString()).get("movies")).hasSize(3);

        MvcResult movieRes = mockMvc.perform(get("/api/movies/now-showing"))
                .andExpect(status().isOk())
                .andReturn();
        MovieDto[] movies = objectMapper.readValue(movieRes.getResponse().getContentAsString(), MovieDto[].class);
        assertThat(movies.length).isGreaterThanOrEqualTo(10);

        mockMvc.perform(get("/api/movies/search").param("q", movies[0].getTitle().substring(0, 4)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        MvcResult showsRes = mockMvc.perform(get("/api/shows/movie/" + movies[0].getId()))
                .andExpect(status().isOk())
                .andReturn();
        ShowDto[] shows = objectMapper.readValue(showsRes.getResponse().getContentAsString(), ShowDto[].class);
        assertThat(shows).isNotEmpty();
        Long showId = shows[0].getId();

        MvcResult layoutRes = mockMvc.perform(get("/api/shows/" + showId + "/seats"))
                .andExpect(status().isOk())
                .andReturn();
        ShowSeatLayoutResponse layout = objectMapper.readValue(layoutRes.getResponse().getContentAsString(), ShowSeatLayoutResponse.class);
        long preBookedCount = layout.getSeats().stream().filter(s -> s.getStatus() == ShowSeatStatus.BOOKED).count();
        assertThat(preBookedCount).isGreaterThan(0);

        List<Long> twoSeatIds = layout.getSeats().stream()
                .filter(s -> s.getStatus() == ShowSeatStatus.AVAILABLE)
                .limit(2)
                .map(ShowSeatDto::getSeatId)
                .toList();
        assertThat(twoSeatIds).hasSize(2);

        // 4. Lock seats
        SeatLockRequest lockReq = new SeatLockRequest();
        lockReq.setShowId(showId);
        lockReq.setSeatIds(twoSeatIds);
        MvcResult lockRes = mockMvc.perform(post("/api/seat-locks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(lockReq)))
                .andExpect(status().isCreated())
                .andReturn();
        SeatLockResponse lock = objectMapper.readValue(lockRes.getResponse().getContentAsString(), SeatLockResponse.class);
        assertThat(lock.getSeats()).hasSize(2);
        assertThat(lock.getRemainingSeconds()).isGreaterThan(0);

        // 5. Coupon validation (CINE10)
        CouponValidateRequest couponReq = new CouponValidateRequest();
        couponReq.setCode("CINE10");
        couponReq.setSeatLockId(lock.getLockId());
        MvcResult couponRes = mockMvc.perform(post("/api/coupons/validate")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(couponReq)))
                .andExpect(status().isOk())
                .andReturn();
        CouponValidationResponse coupon = objectMapper.readValue(couponRes.getResponse().getContentAsString(), CouponValidationResponse.class);
        assertThat(coupon.isValid()).isTrue();
        assertThat(coupon.getDiscountAmount()).isGreaterThan(BigDecimal.ZERO);

        // 6. Create booking
        CreateBookingRequest bookingReq = new CreateBookingRequest();
        bookingReq.setSeatLockId(lock.getLockId());
        bookingReq.setCouponCode("CINE10");
        MvcResult bookingRes = mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookingReq)))
                .andExpect(status().isCreated())
                .andReturn();
        BookingDto booking = objectMapper.readValue(bookingRes.getResponse().getContentAsString(), BookingDto.class);
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PENDING);

        // 7. Simulated Payment Failure -> keeps booking PENDING & allows retry
        ProcessPaymentRequest failPay = new ProcessPaymentRequest();
        failPay.setBookingId(booking.getId());
        failPay.setPaymentMethod(PaymentMethod.UPI);
        failPay.setSimulateFailure(true);
        MvcResult failPayRes = mockMvc.perform(post("/api/payments/process")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(failPay)))
                .andExpect(status().isOk())
                .andReturn();
        PaymentDto failedDto = objectMapper.readValue(failPayRes.getResponse().getContentAsString(), PaymentDto.class);
        assertThat(failedDto.getStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(failedDto.getBookingStatus()).isEqualTo(BookingStatus.PENDING);

        // 8. Retry Payment with Success
        ProcessPaymentRequest okPay = new ProcessPaymentRequest();
        okPay.setBookingId(booking.getId());
        okPay.setPaymentMethod(PaymentMethod.CREDIT_CARD);
        okPay.setSimulateFailure(false);
        MvcResult okPayRes = mockMvc.perform(post("/api/payments/process")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(okPay)))
                .andExpect(status().isOk())
                .andReturn();
        PaymentDto okDto = objectMapper.readValue(okPayRes.getResponse().getContentAsString(), PaymentDto.class);
        assertThat(okDto.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(okDto.getBookingStatus()).isEqualTo(BookingStatus.CONFIRMED);

        // 9. Duplicate payment prevention
        mockMvc.perform(post("/api/payments/process")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(okPay)))
                .andExpect(status().isConflict());

        // 10. QR PNG & PDF Ticket generation + public verification
        mockMvc.perform(get("/api/bookings/" + booking.getId() + "/qr")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        MvcResult pdfRes = mockMvc.perform(get("/api/bookings/" + booking.getId() + "/ticket.pdf")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn();
        assertThat(pdfRes.getResponse().getContentAsByteArray().length).isGreaterThan(500);

        mockMvc.perform(get("/api/tickets/verify/" + booking.getQrToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingReference").value(booking.getBookingReference()));

        mockMvc.perform(get("/api/bookings/my-bookings")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].bookingReference").value(booking.getBookingReference()));

        // 10b. Module 7 show-scoped seat lock & release & confirm
        Long extraSeatId = layout.getSeats().stream()
                .filter(s -> s.getStatus() == ShowSeatStatus.AVAILABLE && !twoSeatIds.contains(s.getSeatId()))
                .findFirst()
                .orElseThrow()
                .getSeatId();
        mockMvc.perform(post("/api/shows/" + showId + "/seats/lock")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seatIds\":[" + extraSeatId + "]}"))
                .andExpect(status().isCreated());
        mockMvc.perform(delete("/api/shows/" + showId + "/seats/lock")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/shows/" + showId + "/seats/lock")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seatIds\":[" + extraSeatId + "]}"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/shows/" + showId + "/seats/confirm")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paymentMethod\":\"UPI\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // 11. Review submission (1 per user per movie)
        ReviewRequest reviewReq = new ReviewRequest();
        reviewReq.setMovieId(movies[0].getId());
        reviewReq.setRating(5);
        reviewReq.setComment("Mind-blowing cinema experience with Dolby Atmos!");
        mockMvc.perform(post("/api/reviews")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reviewReq)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/reviews")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reviewReq)))
                .andExpect(status().isConflict());
    }

    @Test
    void concurrentSeatLockPreventsDoubleBookingAndExpiryReleasesSeats() throws Exception {
        AuthResponse userA = registerUser("User Alpha", "alpha.lock@cinebook.com");
        AuthResponse userB = registerUser("User Beta", "beta.lock@cinebook.com");

        MvcResult movieRes = mockMvc.perform(get("/api/movies/now-showing")).andReturn();
        MovieDto[] movies = objectMapper.readValue(movieRes.getResponse().getContentAsString(), MovieDto[].class);
        MvcResult showsRes = mockMvc.perform(get("/api/shows/movie/" + movies[0].getId())).andReturn();
        ShowDto[] shows = objectMapper.readValue(showsRes.getResponse().getContentAsString(), ShowDto[].class);
        Long showId = shows[0].getId();

        MvcResult layoutRes = mockMvc.perform(get("/api/shows/" + showId + "/seats")).andReturn();
        ShowSeatLayoutResponse layout = objectMapper.readValue(layoutRes.getResponse().getContentAsString(), ShowSeatLayoutResponse.class);
        Long contestedSeatId = layout.getSeats().stream()
                .filter(s -> s.getStatus() == ShowSeatStatus.AVAILABLE)
                .skip(5)
                .findFirst()
                .orElseThrow()
                .getSeatId();

        SeatLockRequest req = new SeatLockRequest();
        req.setShowId(showId);
        req.setSeatIds(List.of(contestedSeatId));
        String body = objectMapper.writeValueAsString(req);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);

        Callable<Integer> taskA = () -> {
            ready.countDown();
            go.await(5, TimeUnit.SECONDS);
            return mockMvc.perform(post("/api/seat-locks")
                            .header("Authorization", "Bearer " + userA.getAccessToken())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andReturn().getResponse().getStatus();
        };
        Callable<Integer> taskB = () -> {
            ready.countDown();
            go.await(5, TimeUnit.SECONDS);
            return mockMvc.perform(post("/api/seat-locks")
                            .header("Authorization", "Bearer " + userB.getAccessToken())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andReturn().getResponse().getStatus();
        };

        Future<Integer> f1 = pool.submit(taskA);
        Future<Integer> f2 = pool.submit(taskB);
        ready.await(5, TimeUnit.SECONDS);
        go.countDown();

        int s1 = f1.get(10, TimeUnit.SECONDS);
        int s2 = f2.get(10, TimeUnit.SECONDS);
        pool.shutdown();

        // Exactly one succeeds (201), the other is blocked (409)
        assertThat(List.of(s1, s2)).containsExactlyInAnyOrder(201, 409);

        // Simulate expiry of the active lock and run cleanup
        SeatLock activeLock = seatLockRepository.findAll().stream()
                .filter(l -> l.getShow().getId().equals(showId) && l.getStatus() == SeatLockStatus.ACTIVE)
                .findFirst()
                .orElseThrow();
        activeLock.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        seatLockRepository.save(activeLock);

        int released = seatLockService.releaseExpiredLocks();
        assertThat(released).isGreaterThanOrEqualTo(1);

        // Now userB can lock the released seat
        mockMvc.perform(post("/api/seat-locks")
                        .header("Authorization", "Bearer " + userB.getAccessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }

    @Test
    void adminManagementEndpointsWorkAndEnforceShowOverlapProtection() throws Exception {
        AuthResponse adminAuth = loginUser("admin@cinebook.com", "Admin@123");
        String adminToken = adminAuth.getAccessToken();

        // Dashboard analytics
        mockMvc.perform(get("/api/admin/dashboard").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMovies").isNumber());

        // Create movie
        MovieRequest movieReq = new MovieRequest();
        movieReq.setTitle("Test Horizon X");
        movieReq.setDescription("A thrilling test cinema release.");
        movieReq.setPosterUrl("/images/posters/solaris-horizon.svg");
        movieReq.setBannerUrl("/images/banners/solaris-horizon.svg");
        movieReq.setGenre("Sci-Fi");
        movieReq.setLanguage("English");
        movieReq.setDurationMinutes(120);
        movieReq.setReleaseDate(LocalDate.now());
        movieReq.setCertification("UA");
        movieReq.setDirector("Test Director");
        movieReq.setCastMembers("Actor One, Actor Two");
        movieReq.setRating(new BigDecimal("8.5"));
        movieReq.setStatus(MovieStatus.NOW_SHOWING);

        MvcResult createdMovieRes = mockMvc.perform(post("/api/admin/movies")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movieReq)))
                .andExpect(status().isCreated())
                .andReturn();
        MovieDto createdMovie = objectMapper.readValue(createdMovieRes.getResponse().getContentAsString(), MovieDto.class);

        // Create theatre
        TheatreRequest theatreReq = new TheatreRequest();
        theatreReq.setCityId(1L);
        theatreReq.setName("CineBook Test Plex");
        theatreReq.setAddress("Hitech City, Hyderabad");
        theatreReq.setFacilities("4K Laser, Dolby Atmos");
        theatreReq.setContactInfo("+91-40-9999-0000");
        theatreReq.setTotalScreens(1);

        MvcResult createdTheatreRes = mockMvc.perform(post("/api/admin/theatres")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(theatreReq)))
                .andExpect(status().isCreated())
                .andReturn();
        TheatreDto createdTheatre = objectMapper.readValue(createdTheatreRes.getResponse().getContentAsString(), TheatreDto.class);

        // Add screen
        String screenBody = """
                {"name":"Test Audi 1","rowsCount":5,"seatsPerRow":8,"silverRows":2,"goldRows":2,"premiumRows":1,"aisleAfterColumn":4}
                """;
        MvcResult screenRes = mockMvc.perform(post("/api/admin/theatres/" + createdTheatre.getId() + "/screens")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(screenBody))
                .andExpect(status().isCreated())
                .andReturn();
        Long screenId = objectMapper.readTree(screenRes.getResponse().getContentAsString()).get("id").asLong();

        // Schedule show & test overlap rejection
        ShowRequest showReq = new ShowRequest();
        showReq.setMovieId(createdMovie.getId());
        showReq.setTheatreId(createdTheatre.getId());
        showReq.setScreenId(screenId);
        showReq.setShowDate(LocalDate.now().plusDays(10));
        showReq.setStartTime(LocalTime.of(14, 0));
        showReq.setLanguage("English");
        showReq.setFormat(ShowFormat.IMAX);
        showReq.setSilverPrice(new BigDecimal("200.00"));
        showReq.setGoldPrice(new BigDecimal("300.00"));
        showReq.setPremiumPrice(new BigDecimal("450.00"));

        mockMvc.perform(post("/api/admin/shows")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(showReq)))
                .andExpect(status().isCreated());

        // Overlapping slot at 15:00 should return 409 Conflict
        showReq.setStartTime(LocalTime.of(15, 0));
        mockMvc.perform(post("/api/admin/shows")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(showReq)))
                .andExpect(status().isConflict());
    }
}
