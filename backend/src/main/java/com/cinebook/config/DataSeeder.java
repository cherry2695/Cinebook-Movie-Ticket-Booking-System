package com.cinebook.config;

import com.cinebook.dto.theatre.ScreenRequest;
import com.cinebook.entity.*;
import com.cinebook.entity.enums.*;
import com.cinebook.repository.*;
import com.cinebook.service.MovieService;
import com.cinebook.service.TheatreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final CityRepository cityRepository;
    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final FoodItemRepository foodItemRepository;
    private final CouponRepository couponRepository;
    private final OfferRepository offerRepository;
    private final ListingSourceRepository listingSourceRepository;
    private final ReviewRepository reviewRepository;
    private final TheatreService theatreService;
    private final MovieService movieService;
    private final PasswordEncoder passwordEncoder;

    @Value("${cinebook.admin.email:admin@cinebook.com}")
    private String adminEmail;

    @Value("${cinebook.admin.password:Admin@123}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedUsers();
        seedCitiesIfEmpty();
        seedFoodAndCouponsIfEmpty();
        seedOffersAndSourcesIfEmpty();
        List<Movie> movies = seedVerifiedMoviesIfEmpty();
        List<Theatre> theatres = seedVerifiedTheatresAndScreensIfEmpty();
        seedTheatreWiseShowsAndDemoBookingsIfNeeded(movies, theatres);
        seedReviewsIfEmpty(movies);
        log.info("CineBook Hyderabad 30+ theatre directory, theatre-wise schedules, and demo bookings initialized.");
    }

    private void seedUsers() {
        String normalizedAdminEmail = adminEmail.trim().toLowerCase();
        if (!userRepository.existsByEmailIgnoreCase(normalizedAdminEmail)) {
            userRepository.save(User.builder()
                    .fullName("CineBook Admin")
                    .email(normalizedAdminEmail)
                    .mobileNumber("9876543210")
                    .passwordHash(passwordEncoder.encode(adminPassword))
                    .role(UserRole.ADMIN)
                    .active(true)
                    .build());
        }
        if (!userRepository.existsByEmailIgnoreCase("aarav@cinebook.com")) {
            userRepository.save(User.builder()
                    .fullName("Aarav Sharma")
                    .email("aarav@cinebook.com")
                    .mobileNumber("9123456780")
                    .passwordHash(passwordEncoder.encode("Customer@123"))
                    .role(UserRole.USER)
                    .active(true)
                    .build());
        }
        if (!userRepository.existsByEmailIgnoreCase("demo.bookings@cinebook.internal")) {
            userRepository.save(User.builder()
                    .fullName("CineBook Demo Seat Allocation")
                    .email("demo.bookings@cinebook.internal")
                    .mobileNumber("9000000000")
                    .passwordHash(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .role(UserRole.USER)
                    .active(false)
                    .build());
        }
    }

    private void seedCitiesIfEmpty() {
        if (cityRepository.count() > 0) {
            return;
        }
        cityRepository.saveAll(List.of(
                City.builder().name("Hyderabad").state("Telangana").regionGroup("Hyderabad").active(true).build(),
                City.builder().name("Chennai").state("Tamil Nadu").regionGroup("Chennai").active(true).build(),
                City.builder().name("Bengaluru").state("Karnataka").regionGroup("Bengaluru").active(true).build(),
                City.builder().name("Vijayawada").state("Andhra Pradesh").regionGroup("Andhra Pradesh").active(true).build(),
                City.builder().name("Visakhapatnam").state("Andhra Pradesh").regionGroup("Andhra Pradesh").active(true).build(),
                City.builder().name("Guntur").state("Andhra Pradesh").regionGroup("Andhra Pradesh").active(true).build(),
                City.builder().name("Tirupati").state("Andhra Pradesh").regionGroup("Andhra Pradesh").active(true).build(),
                City.builder().name("Mumbai").state("Maharashtra").regionGroup("Mumbai").active(true).build()
        ));
    }

    private void seedFoodAndCouponsIfEmpty() {
        if (couponRepository.count() == 0) {
            LocalDateTime now = LocalDateTime.now();
            couponRepository.saveAll(List.of(
                    Coupon.builder()
                            .code("CINE10")
                            .description("10% off on bookings above Rs. 300 (up to Rs. 150)")
                            .discountType(DiscountType.PERCENTAGE)
                            .discountValue(new BigDecimal("10.00"))
                            .minOrderAmount(new BigDecimal("300.00"))
                            .maxDiscountAmount(new BigDecimal("150.00"))
                            .validFrom(now.minusDays(1))
                            .validUntil(now.plusDays(365))
                            .usageLimit(5000)
                            .usedCount(0)
                            .active(true)
                            .build(),
                    Coupon.builder()
                            .code("FIRST50")
                            .description("Flat Rs. 50 off on orders above Rs. 200")
                            .discountType(DiscountType.FLAT)
                            .discountValue(new BigDecimal("50.00"))
                            .minOrderAmount(new BigDecimal("200.00"))
                            .maxDiscountAmount(new BigDecimal("50.00"))
                            .validFrom(now.minusDays(1))
                            .validUntil(now.plusDays(365))
                            .usageLimit(5000)
                            .usedCount(0)
                            .active(true)
                            .build(),
                    Coupon.builder()
                            .code("MOVIE20")
                            .description("20% off on bookings above Rs. 500 (up to Rs. 250)")
                            .discountType(DiscountType.PERCENTAGE)
                            .discountValue(new BigDecimal("20.00"))
                            .minOrderAmount(new BigDecimal("500.00"))
                            .maxDiscountAmount(new BigDecimal("250.00"))
                            .validFrom(now.minusDays(1))
                            .validUntil(now.plusDays(365))
                            .usageLimit(2000)
                            .usedCount(0)
                            .active(true)
                            .build()
            ));
        }

        if (foodItemRepository.count() == 0) {
            foodItemRepository.saveAll(List.of(
                    FoodItem.builder().name("Classic Salted Popcorn (Large)").category(FoodCategory.POPCORN)
                            .description("Freshly popped golden theatre corn tossed with gourmet sea salt.")
                            .imageUrl("/images/food/popcorn-salted.svg").price(new BigDecimal("240.00")).available(true).isVeg(true).build(),
                    FoodItem.builder().name("Caramel Cheese Mix Popcorn").category(FoodCategory.POPCORN)
                            .description("Sweet crunchy caramel glazed popcorn paired with rich cheddar dust.")
                            .imageUrl("/images/food/popcorn-caramel.svg").price(new BigDecimal("290.00")).available(true).isVeg(true).build(),
                    FoodItem.builder().name("Peri-Peri Butter Popcorn").category(FoodCategory.POPCORN)
                            .description("Zesty spicy peri-peri dusted theatre popcorn with warm melted butter.")
                            .imageUrl("/images/food/popcorn-peri.svg").price(new BigDecimal("270.00")).available(true).isVeg(true).build(),
                    FoodItem.builder().name("Chilled Cola Fizz (650ml)").category(FoodCategory.BEVERAGES)
                            .description("Ice-cold fountain cola served in a spill-proof cinema cup.")
                            .imageUrl("/images/food/cola.svg").price(new BigDecimal("160.00")).available(true).isVeg(true).build(),
                    FoodItem.builder().name("Belgian Cold Coffee").category(FoodCategory.BEVERAGES)
                            .description("Creamy slow-brewed iced coffee topped with dark cocoa swirl.")
                            .imageUrl("/images/food/cold-coffee.svg").price(new BigDecimal("210.00")).available(true).isVeg(true).build(),
                    FoodItem.builder().name("Loaded Jalapeno Nachos").category(FoodCategory.SNACKS)
                            .description("Crispy corn tortilla chips with warm nacho cheese dip and salsa.")
                            .imageUrl("/images/food/nachos.svg").price(new BigDecimal("260.00")).available(true).isVeg(true).build(),
                    FoodItem.builder().name("Crispy Veg Paneer Sliders (2 Pcs)").category(FoodCategory.SNACKS)
                            .description("Toasted brioche mini burgers with spiced paneer patty and mint mayo.")
                            .imageUrl("/images/food/sliders.svg").price(new BigDecimal("280.00")).available(true).isVeg(true).build(),
                    FoodItem.builder().name("Blockbuster Couple Combo").category(FoodCategory.COMBOS)
                            .description("1 Large Caramel Cheese Popcorn + 2 Chilled Cola Fizz (650ml) + Loaded Nachos.")
                            .imageUrl("/images/food/combo-couple.svg").price(new BigDecimal("620.00")).available(true).isVeg(true).build(),
                    FoodItem.builder().name("Solo Cinema Saver Combo").category(FoodCategory.COMBOS)
                            .description("1 Medium Salted Popcorn + 1 Chilled Cola Fizz (650ml).")
                            .imageUrl("/images/food/combo-solo.svg").price(new BigDecimal("340.00")).available(true).isVeg(true).build()
            ));
        }
    }

    private void seedOffersAndSourcesIfEmpty() {
        LocalDateTime now = LocalDateTime.now();
        if (offerRepository.count() == 0) {
            offerRepository.saveAll(List.of(
                    Offer.builder()
                            .title("10% Instant Savings on Tickets")
                            .subtitle("Verified CineBook promo code valid on orders above Rs. 300 (max Rs. 150).")
                            .couponCode("CINE10")
                            .badgeText("VERIFIED OFFER")
                            .verified(true)
                            .active(true)
                            .validUntil(now.plusDays(365))
                            .build(),
                    Offer.builder()
                            .title("Flat Rs. 50 Off First Booking")
                            .subtitle("Verified CineBook welcome discount on orders above Rs. 200.")
                            .couponCode("FIRST50")
                            .badgeText("VERIFIED OFFER")
                            .verified(true)
                            .active(true)
                            .validUntil(now.plusDays(365))
                            .build(),
                    Offer.builder()
                            .title("20% Weekend Combo Saver")
                            .subtitle("Verified CineBook promo code on ticket + snack orders above Rs. 500 (up to Rs. 250).")
                            .couponCode("MOVIE20")
                            .badgeText("VERIFIED OFFER")
                            .verified(true)
                            .active(true)
                            .validUntil(now.plusDays(365))
                            .build(),
                    Offer.builder()
                            .title("Partner Bank & Card Cashback Slot")
                            .subtitle("Promotional placeholder for upcoming bank card partnerships. No external bank offer is currently linked.")
                            .couponCode(null)
                            .badgeText("PROMOTIONAL PLACEHOLDER")
                            .verified(false)
                            .active(true)
                            .validUntil(now.plusDays(180))
                            .build()
            ));
        }
        if (listingSourceRepository.count() == 0) {
            listingSourceRepository.saveAll(List.of(
                    ListingSource.builder()
                            .sourceName("BookMyShow Hyderabad Snapshot (14 Dec 2026)")
                            .entityType("MOVIES")
                            .notes("Verified currently screening and upcoming Dec 2026 titles with user-provided posters.")
                            .lastSyncedAt(now)
                            .status("VERIFIED")
                            .build(),
                    ListingSource.builder()
                            .sourceName("Google Maps & BookMyShow Hyderabad Theatre Directory")
                            .entityType("THEATRES")
                            .notes("38 verified operational Hyderabad theatres (25 Multiplexes + 13 Single Screens) plus regional theatres.")
                            .lastSyncedAt(now)
                            .status("VERIFIED")
                            .build(),
                    ListingSource.builder()
                            .sourceName("Seeded Demo Schedule & Seat Availability")
                            .entityType("SHOWS_AND_DEMO_BOOKINGS")
                            .notes("Theatre-wise movie allocations (1 movie per single screen, 3 distinct titles per multiplex) and demo pre-booked seats.")
                            .lastSyncedAt(now)
                            .status("DEMO_SEEDED")
                            .build()
            ));
        }
    }

    private List<Movie> seedVerifiedMoviesIfEmpty() {
        if (movieRepository.count() > 0) {
            return movieRepository.findAll();
        }
        LocalDateTime now = LocalDateTime.now();
        List<Movie> movies = List.of(
                Movie.builder()
                        .title("Vrushakarma")
                        .description("A gripping supernatural mystical thriller following Arjun, a relentless treasure hunter who unlocks ancient occult mysteries in a race against dark forces.")
                        .posterUrl("/images/posters/vrushakarma.jpg")
                        .bannerUrl("/images/banners/vrushakarma.svg")
                        .genre("Adventure / Fantasy / Thriller")
                        .language("Telugu, Hindi, Tamil")
                        .durationMinutes(152)
                        .releaseDate(LocalDate.of(2026, 12, 4))
                        .certification("UA")
                        .director("Karthik Varma Dandu")
                        .castMembers("Naga Chaitanya, Meenakshi Chaudhary, Jayaram, Sparsh Shrivastava")
                        .rating(new BigDecimal("8.7"))
                        .ratingSource("BookMyShow")
                        .votesLabel("40.6K+ Votes")
                        .formatsSupported("2D, 4DX, Dolby Atmos")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .trailerUrl("https://www.youtube.com/embed/5cx7rvMvAWo")
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Idupu Kayitham")
                        .description("A heartwarming Telugu comedy-drama centered around family bonds, village traditions, and an unexpected journey across Telangana highways.")
                        .posterUrl("/images/posters/idupu-kayitham.jpg")
                        .bannerUrl("/images/banners/idupu-kayitham.svg")
                        .genre("Comedy / Drama / Family / Romantic")
                        .language("Telugu")
                        .durationMinutes(138)
                        .releaseDate(LocalDate.of(2026, 12, 4))
                        .certification("U")
                        .director("Vamsi Reddy Dondapati")
                        .castMembers("Priyadarshi Pulikonda, Naga Durga Gutha, Abhinav Gomatam, Sivajyothi")
                        .rating(new BigDecimal("9.4"))
                        .ratingSource("BookMyShow")
                        .votesLabel("8.4K+ Votes")
                        .formatsSupported("2D")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Alias Rukmini")
                        .description("A witty romantic comedy-drama tracing the chaotic misunderstandings of an earnest young writer caught between small-town nostalgia and modern ambition.")
                        .posterUrl("/images/posters/alias-rukmini.jpg")
                        .bannerUrl("/images/banners/alias-rukmini.svg")
                        .genre("Comedy / Drama / Romantic")
                        .language("Telugu")
                        .durationMinutes(142)
                        .releaseDate(LocalDate.of(2026, 12, 4))
                        .certification("UA")
                        .director("Muralikanth Devasoth")
                        .castMembers("Nithiin, Aafiya Sayed, Sai Kumar, Harsha Vardhan")
                        .rating(new BigDecimal("8.4"))
                        .ratingSource("BookMyShow")
                        .votesLabel("13.7K+ Votes")
                        .formatsSupported("2D")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("AOT: Aakasamlo Oka Tara")
                        .description("A soulful Telugu musical drama following a free-spirited traveler whose train journey across coastal towns sparks life-changing friendships.")
                        .posterUrl("/images/posters/aakasamlo-oka-tara.jpg")
                        .bannerUrl("/images/banners/aakasamlo-oka-tara.svg")
                        .genre("Drama / Musical")
                        .language("Telugu, Malayalam")
                        .durationMinutes(146)
                        .releaseDate(LocalDate.of(2026, 12, 4))
                        .certification("U")
                        .director("Pavan Sadineni")
                        .castMembers("Dulquer Salmaan, Satvika Veeravalli, Shruti Haasan, Ruhani Sharma")
                        .rating(new BigDecimal("8.6"))
                        .ratingSource("BookMyShow")
                        .votesLabel("Verified Screening")
                        .formatsSupported("2D, Dolby Atmos")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("ENE Repeat")
                        .description("The beloved Hyderabad buddy gang reunites for an uproarious new road trip packed with chaotic misadventures, nostalgia, and cinema dreams.")
                        .posterUrl("/images/posters/ene-repeat.jpg")
                        .bannerUrl("/images/banners/ene-repeat.svg")
                        .genre("Comedy / Drama")
                        .language("Telugu")
                        .durationMinutes(134)
                        .releaseDate(LocalDate.of(2026, 12, 4))
                        .certification("UA")
                        .director("Tharun Bhascker Dhaassyam")
                        .castMembers("Vishwak Sen, Abhinav Gomatam, Srinath Maganti, Venkatesh Kakumanu")
                        .rating(new BigDecimal("8.5"))
                        .ratingSource("BookMyShow")
                        .votesLabel("Verified Screening")
                        .formatsSupported("2D")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Dada")
                        .description("A high-voltage action entertainer showcasing fearless justice, larger-than-life confrontations, and pulsating big-screen mass elevation.")
                        .posterUrl("/images/posters/dada.jpg")
                        .bannerUrl("/images/banners/dada.svg")
                        .genre("Action / Drama")
                        .language("Telugu")
                        .durationMinutes(158)
                        .releaseDate(LocalDate.of(2026, 12, 4))
                        .certification("UA")
                        .director("Gopichand Malineni")
                        .castMembers("Nandamuri Balakrishna, Kajal Aggarwal, Manchu Manoj, Samuthirakani")
                        .rating(new BigDecimal("8.2"))
                        .ratingSource("BookMyShow")
                        .votesLabel("Verified Screening")
                        .formatsSupported("2D, Dolby Atmos")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Train")
                        .description("An intense, atmospheric Tamil-Telugu action thriller directed by Mysskin set aboard a high-stakes rail journey.")
                        .posterUrl("/images/posters/train.jpg")
                        .bannerUrl("/images/banners/train.svg")
                        .genre("Action / Thriller")
                        .language("Tamil, Telugu")
                        .durationMinutes(144)
                        .releaseDate(LocalDate.of(2026, 12, 4))
                        .certification("UA")
                        .director("Mysskin")
                        .castMembers("Vijay Sethupathi, Nassar, Shruti Haasan")
                        .rating(new BigDecimal("5.8"))
                        .ratingSource("BookMyShow")
                        .votesLabel("200+ Votes")
                        .formatsSupported("2D")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Eetha")
                        .description("A stirring biographical musical drama celebrating the extraordinary life and artistic resilience of legendary Lavani exponent Vithabai Narayangaonkar.")
                        .posterUrl("/images/posters/eetha.svg")
                        .bannerUrl("/images/banners/eetha.svg")
                        .genre("Drama / Musical")
                        .language("Hindi")
                        .durationMinutes(148)
                        .releaseDate(LocalDate.of(2026, 12, 4))
                        .certification("UA")
                        .director("Laxman Utekar")
                        .castMembers("Shraddha Kapoor, Randeep Hooda, Mohammed Zeeshan Ayyub, Siddharth Jadhav")
                        .rating(new BigDecimal("8.5"))
                        .ratingSource("BookMyShow")
                        .votesLabel("Verified Screening")
                        .formatsSupported("2D, Dolby Atmos")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Maatrubhumi: May War Rest in Peace")
                        .description("A gripping military drama honoring the courage and sacrifice of Indian Army soldiers standing resolute along high-altitude borders.")
                        .posterUrl("/images/posters/maatrubhumi.svg")
                        .bannerUrl("/images/banners/maatrubhumi.svg")
                        .genre("Action / War / Drama")
                        .language("Hindi")
                        .durationMinutes(156)
                        .releaseDate(LocalDate.of(2026, 12, 4))
                        .certification("UA")
                        .director("Apoorva Lakhia")
                        .castMembers("Salman Khan, Chitrangda Singh")
                        .rating(new BigDecimal("8.3"))
                        .ratingSource("BookMyShow")
                        .votesLabel("Verified Screening")
                        .formatsSupported("2D, IMAX")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Spider-Man: Brand New Day")
                        .description("Peter Parker begins a bold new chapter in New York City facing unprecedented multidimensional threats while forging unexpected alliances.")
                        .posterUrl("/images/posters/spiderman-brand-new-day.svg")
                        .bannerUrl("/images/banners/spiderman-brand-new-day.svg")
                        .genre("Action / Adventure / Sci-Fi")
                        .language("English, Hindi, Tamil, Telugu, Kannada, Malayalam")
                        .durationMinutes(150)
                        .releaseDate(LocalDate.of(2026, 7, 31))
                        .certification("UA")
                        .director("Destin Daniel Cretton")
                        .castMembers("Tom Holland, Zendaya, Sadie Sink, Mark Ruffalo")
                        .rating(new BigDecimal("8.9"))
                        .ratingSource("BookMyShow")
                        .votesLabel("363K+ Votes")
                        .formatsSupported("2D, 3D, IMAX")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("The Hunger Games: Sunrise on the Reaping")
                        .description("Twenty-four years before Katniss Everdeen, young Haymitch Abernathy fights to survive the brutal 50th Hunger Games Quarter Quell.")
                        .posterUrl("/images/posters/hunger-games-sunrise.svg")
                        .bannerUrl("/images/banners/hunger-games-sunrise.svg")
                        .genre("Action / Adventure / Sci-Fi")
                        .language("English, Hindi")
                        .durationMinutes(149)
                        .releaseDate(LocalDate.of(2026, 11, 20))
                        .certification("UA")
                        .director("Francis Lawrence")
                        .castMembers("Joseph Zada, Mckenna Grace, Jesse Plemons, Elle Fanning, Ralph Fiennes")
                        .rating(new BigDecimal("8.1"))
                        .ratingSource("BookMyShow")
                        .votesLabel("2.9K+ Votes")
                        .formatsSupported("2D, IMAX")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Wildwood")
                        .description("From LAIKA Studios comes a wondrous stop-motion fantasy adventure inside an enchanted, forbidden forest beyond Portland.")
                        .posterUrl("/images/posters/wildwood.svg")
                        .bannerUrl("/images/banners/wildwood.svg")
                        .genre("Animation / Adventure / Fantasy")
                        .language("English")
                        .durationMinutes(126)
                        .releaseDate(LocalDate.of(2026, 10, 23))
                        .certification("U")
                        .director("Travis Knight")
                        .castMembers("Peyton Elizabeth Lee, Carey Mulligan, Mahershala Ali, Angela Bassett")
                        .rating(new BigDecimal("9.3"))
                        .ratingSource("BookMyShow")
                        .votesLabel("3.3K+ Votes")
                        .formatsSupported("2D, 3D")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Ramayana")
                        .description("Nitesh Tiwari's monumental cinematic retelling of India's timeless epic, crafted for giant-screen IMAX and Dolby Atmos exhibition.")
                        .posterUrl("/images/posters/ramayana.svg")
                        .bannerUrl("/images/banners/ramayana.svg")
                        .genre("Mythology / Epic / Drama")
                        .language("Hindi, Telugu, Tamil, Kannada")
                        .durationMinutes(172)
                        .releaseDate(LocalDate.of(2026, 11, 5))
                        .certification("U")
                        .director("Nitesh Tiwari")
                        .castMembers("Ranbir Kapoor, Sai Pallavi, Yash, Sunny Deol, Ravi Dubey")
                        .rating(new BigDecimal("9.1"))
                        .ratingSource("BookMyShow")
                        .votesLabel("Verified Screening")
                        .formatsSupported("2D, 3D, IMAX")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Avengers: Doomsday")
                        .description("Three beloved heroes from distinct universes are pulled onto a collision course, and they must face an existential threat unlike anything they have met before.")
                        .posterUrl("/images/posters/avengers-doomsday.jpg")
                        .bannerUrl("/images/banners/avengers-doomsday.svg")
                        .genre("Action / Adventure / Fantasy / Sci-Fi")
                        .language("English, Hindi, Telugu, Tamil")
                        .durationMinutes(155)
                        .releaseDate(LocalDate.of(2026, 12, 17))
                        .certification("UA16+")
                        .director("Joe Russo, Anthony Russo")
                        .castMembers("Robert Downey Jr., Chris Evans, Chris Hemsworth, Anthony Mackie, Pedro Pascal, Sebastian Stan")
                        .rating(BigDecimal.ZERO)
                        .ratingSource("BookMyShow Interest")
                        .votesLabel("1.5M+ Interested")
                        .formatsSupported("2D, 3D, IMAX, Dolby Cinema")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .status(MovieStatus.COMING_SOON)
                        .build(),
                Movie.builder()
                        .title("Dune: Part Three")
                        .description("Denis Villeneuve concludes Paul Atreides' monumental desert saga in a sweeping vision of destiny, power, and sacrifice across Arrakis.")
                        .posterUrl("/images/posters/dune-part-three.jpg")
                        .bannerUrl("/images/banners/dune-part-three.svg")
                        .genre("Action / Adventure / Drama / Sci-Fi")
                        .language("English, Hindi")
                        .durationMinutes(166)
                        .releaseDate(LocalDate.of(2026, 12, 18))
                        .certification("UA")
                        .director("Denis Villeneuve")
                        .castMembers("Timothee Chalamet, Zendaya, Florence Pugh, Robert Pattinson")
                        .rating(BigDecimal.ZERO)
                        .ratingSource("BookMyShow Interest")
                        .votesLabel("165K+ Likes")
                        .formatsSupported("2D, IMAX")
                        .sourceName("BookMyShow Hyderabad (14 Dec 2026)")
                        .lastUpdatedAt(now)
                        .status(MovieStatus.COMING_SOON)
                        .build()
        );

        List<Movie> saved = movieRepository.saveAll(movies);
        for (Movie m : saved) {
            movieService.syncMovieMetadataTables(m);
        }
        return saved;
    }

    private List<Theatre> seedVerifiedTheatresAndScreensIfEmpty() {
        if (theatreRepository.count() > 0) {
            return theatreRepository.findAll();
        }
        Map<String, City> cityMap = cityRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getName().toLowerCase(), Function.identity()));

        List<TheatreSpec> specs = List.of(
                // === HYDERABAD MULTIPLEXES (25 Verified Operational Venues) ===
                new TheatreSpec("hyderabad", "Prasads Multiplex", "Necklace Road, NTR Gardens, Khairatabad, Hyderabad, Telangana 500004", "Khairatabad",
                        TheatreType.MULTIPLEX, 6, "PCX Large Format, Dolby Atmos, Food Court, Valet Parking", "+91-40-2345-1000", 17.4126, 78.4658, "/images/theatres/imax.svg"),
                new TheatreSpec("hyderabad", "AMB Cinemas", "Sarath City Capital Mall, 4th Floor, Gachibowli - Miyapur Rd, Kondapur, Hyderabad 500084", "Gachibowli / Kondapur",
                        TheatreType.MULTIPLEX, 4, "4K Laser, Dolby Atmos, M-Lounge VIP Recliners, Parking", "+91-40-2300-4455", 17.4573, 78.3636, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "AAA Cinemas", "Satyam Theatre Road, Kumar Basti, Ameerpet, Hyderabad, Telangana 500082", "Ameerpet",
                        TheatreType.MULTIPLEX, 4, "Barco 4K Laser, Dolby Atmos, LED Lobby Lounge", "+91-40-2374-5566", 17.4375, 78.4460, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "PVR Next Galleria (Irrum Manzil / Panjagutta)", "Level 4-5, Next Galleria Mall, Irram Manzil Colony, Punjagutta, Hyderabad 500082", "Panjagutta / Irrum Manzil",
                        TheatreType.MULTIPLEX, 4, "4K Projection, Dolby 7.1, Metro Connected Mall", "+91-40-4476-1100", 17.4202, 78.4526, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "PVR Superplex Inorbit Mall", "5th Floor, Inorbit Mall, Mindspace, Madhapur, Hitech City, Hyderabad 500081", "Madhapur / Hitech City",
                        TheatreType.MULTIPLEX, 4, "4DX, PVR LUXE Recliners, Dolby Atmos", "+91-40-4476-2200", 17.4344, 78.3867, "/images/theatres/imax.svg"),
                new TheatreSpec("hyderabad", "PVR Preston Prime", "Preston Prime Mall, No. 62, Hitech City Main Rd, Lumbini Avenue, Gachibowli, Hyderabad 500081", "Gachibowli",
                        TheatreType.MULTIPLEX, 3, "4K Laser, Dolby Atmos, Recliner Seating", "+91-40-4476-3300", 17.4418, 78.3665, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "PVR Musarambagh (Next Galleria)", "Level 5, Block-B, Next Galleria Mall, NH 65, Gaddiannaram, Moosarambagh, Hyderabad 500036", "Musarambagh",
                        TheatreType.MULTIPLEX, 3, "Dolby Atmos, Metro Direct Access, Mall Food Court", "+91-40-4476-4400", 17.3712, 78.5186, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "PVR RK Cineplex", "Plot No. 1, RK Complex, Road No. 2, Venkat Nagar, Banjara Hills, Hyderabad 500034", "Banjara Hills",
                        TheatreType.MULTIPLEX, 3, "Dolby 7.1, Plush Seating, Central Banjara Hills", "+91-40-4476-5500", 17.4239, 78.4310, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "INOX GVK One", "4th Floor, GVK One Mall, Road No. 1, Balapur Basthi, Banjara Hills, Hyderabad 500034", "Banjara Hills",
                        TheatreType.MULTIPLEX, 4, "Insignia Recliners, Dolby Atmos, Mall Parking", "+91-40-4476-8800", 17.4193, 78.4487, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "INOX GSM Mall", "4th Floor, GSM Mall, Miyapur Main Rd, ICRISAT Colony, Madinaguda, Hyderabad 500050", "Madinaguda",
                        TheatreType.MULTIPLEX, 4, "4K Laser, Dolby Atmos, Mall Parking", "+91-40-4850-1122", 17.4932, 78.3426, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "INOX Odeon Mall (RTC X Roads)", "5th Floor, Odeon Mall, 1-8-557, Chikkadpally, RTC X Roads, Hyderabad 500020", "RTC X Roads",
                        TheatreType.MULTIPLEX, 3, "Dolby Atmos, 4K Projection, Heritage Hub", "+91-40-2766-1122", 17.4055, 78.4968, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "INOX Sattva Necklace Mall", "4th Floor, Sattva Necklace Mall, Kavadiguda Main Rd, Secunderabad, Hyderabad 500080", "Kavadiguda / Secunderabad",
                        TheatreType.MULTIPLEX, 3, "Dolby Atmos, Lakefront Mall, Food Court", "+91-40-2753-9900", 17.4256, 78.4872, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "Cinepolis DSL Virtue Mall", "DSL Virtue Mall (Abacus), IDA Uppal, Near Uppal Metro Station, Hyderabad 500039", "Uppal",
                        TheatreType.MULTIPLEX, 4, "RealD 3D, Dolby Atmos, Metro Connectivity", "+91-40-6789-1100", 17.4018, 78.5597, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "Cinepolis Mantra Mall", "4th Floor, Mantra Mall, Pillar No. 184, Inner Ring Rd, Upparpally, Attapur, Hyderabad 500030", "Attapur",
                        TheatreType.MULTIPLEX, 4, "4K Projection, Dolby Atmos, VIP Lounge", "+91-40-6789-2200", 17.3672, 78.4321, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "Cinepolis Sudha Cinemas", "Sudha Theatre Rd, Rajpal Nagar, Lal Darwaza, Shalibanda, Hyderabad 500065", "Shalibanda",
                        TheatreType.MULTIPLEX, 3, "Dolby Atmos, 4K Digital, Old City Hub", "+91-40-2441-5500", 17.3489, 78.4728, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "Cinepolis TNR North City", "TNR North City Mall, Survey No. 85 & 89, NH-44, Suchitra Rd, Jeedimetla, Hyderabad 500067", "Suchitra",
                        TheatreType.MULTIPLEX, 3, "4K Projection, Dolby Atmos, Mall Parking", "+91-40-6789-3300", 17.5015, 78.4754, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "Asian Cineplanet Multiplex", "Medchal Road, Near Satyam Enclave, Kompally, Hyderabad, Telangana 500100", "Kompally",
                        TheatreType.MULTIPLEX, 3, "Dolby Atmos, 4K Projection, North Hyd Multiplex", "+91-40-2716-7788", 17.5378, 78.4856, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "Cineverse Multiplex (Uppal)", "#101, Hyderabad - Warangal Hwy, Gandinagar, Srinivasa Colony, Uppal, Hyderabad 500039", "Uppal",
                        TheatreType.MULTIPLEX, 3, "4K Laser, Dolby Atmos, Recliner Seats", "+91-40-2720-4455", 17.4051, 78.5590, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "Allu Cinemas (Kokapet)", "Plot #20, Adjacent to Allu Studios, Power Welfare Society, Kokapet, Hyderabad 500075", "Kokapet",
                        TheatreType.MULTIPLEX, 4, "Dolby Cinema Vision, Atmos, Luxury Recliners", "+91-40-2955-8800", 17.3920, 78.3482, "/images/theatres/imax.svg"),
                new TheatreSpec("hyderabad", "GPR Multiplex (Asian GPR)", "SBR Pride, Above More Mega Store, Nizampet X Roads, Kukatpally, Hyderabad 500072", "Nizampet / Kukatpally",
                        TheatreType.MULTIPLEX, 3, "4K Projection, Dolby Sound, Ample Parking", "+91-40-2305-6677", 17.4979, 78.3912, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "Asian Cinemart", "Patancheru - Chandanagar Rd, RC Reddy Colony, Ramachandrapuram, Hyderabad 502032", "RC Puram",
                        TheatreType.MULTIPLEX, 3, "Dolby Atmos, 2K/4K Digital, Food Court", "+91-40-2302-4433", 17.5105, 78.3016, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "Miraj Cinemas Cinetown", "Survey No. 71, Widia Colony, Prasanth Nagar, Miyapur, Hyderabad, Telangana 500049", "Miyapur",
                        TheatreType.MULTIPLEX, 3, "Dolby Atmos, 4K Projection, Family Lounge", "+91-40-2304-5566", 17.4969, 78.3547, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "Miraj Cinemas Raghavendra", "Near Bus Stand, Raghavendra Theatre Rd, Malkajgiri, Hyderabad, Telangana 500047", "Malkajgiri",
                        TheatreType.MULTIPLEX, 3, "Dolby 7.1, 4K Projection, Snack Bar", "+91-40-2705-3344", 17.4481, 78.5320, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "MovieMax AMR Planet", "AMR Planet Mall, ECIL Main Rd, Moula Ali, Secunderabad, Hyderabad 500040", "ECIL / Moula Ali",
                        TheatreType.MULTIPLEX, 3, "Dolby Atmos, 4K Laser, Mall Parking", "+91-40-2712-8899", 17.4697, 78.5628, "/images/theatres/multiplex.svg"),
                new TheatreSpec("hyderabad", "INOX Prism Mall", "Prism Mall, Financial District / Nanakramguda, Gachibowli, Hyderabad 500032", "Gachibowli / Financial District",
                        TheatreType.MULTIPLEX, 3, "Laser Projection, Dolby Atmos, Insignia Seating", "+91-40-4901-2200", 17.4198, 78.3422, "/images/theatres/multiplex.svg"),

                // === HYDERABAD SINGLE-SCREEN THEATRES (13 Verified Operational Venues, Screen 1 only) ===
                new TheatreSpec("hyderabad", "Devi 70MM", "RTC Cross Roads, Chikkadpally, Himayatnagar, Hyderabad, Telangana 500020", "RTC X Roads",
                        TheatreType.SINGLE_SCREEN, 1, "70MM Giant Screen, Dolby Atmos, Iconic Balcony", "+91-40-2761-3344", 17.4063, 78.4970, "/images/theatres/single-screen.svg"),
                new TheatreSpec("hyderabad", "Sudarshan 35MM", "Sudarshan Complex, RTC Cross Roads, Chikkadpally, Hyderabad, Telangana 500020", "RTC X Roads",
                        TheatreType.SINGLE_SCREEN, 1, "4K RGB Laser, Dolby Atmos, Classic Fan Hub", "+91-40-2761-2211", 17.4059, 78.4975, "/images/theatres/single-screen.svg"),
                new TheatreSpec("hyderabad", "Sandhya 35MM", "RTC X Roads, Near Bawarchi Restaurant, Zamistanpur, Himayatnagar, Hyderabad 500020", "RTC X Roads",
                        TheatreType.SINGLE_SCREEN, 1, "Dolby Atmos, 4K Projection, Mass Celebration Hub", "+91-40-2761-4455", 17.4066, 78.4980, "/images/theatres/single-screen.svg"),
                new TheatreSpec("hyderabad", "Sandhya 70MM", "RTC X Roads, Near Bawarchi Restaurant, Zamistanpur, Himayatnagar, Hyderabad 500020", "RTC X Roads",
                        TheatreType.SINGLE_SCREEN, 1, "70MM 4K Laser, Dolby Atmos, Grand Balcony", "+91-40-2761-4466", 17.4068, 78.4981, "/images/theatres/single-screen.svg"),
                new TheatreSpec("hyderabad", "Sree Ramulu 70MM 4K Laser", "Bhavani Nagar, Moosapet, Near Mumbai Highway, Hyderabad, Telangana 500018", "Moosapet",
                        TheatreType.SINGLE_SCREEN, 1, "70MM 4K Laser, Dolby Atmos, Large Parking", "+91-40-2370-8899", 17.4694, 78.4264, "/images/theatres/single-screen.svg"),
                new TheatreSpec("hyderabad", "Mythri Vimal 70MM", "No. 6-3-30, Opposite Police Station, Fatehnagar, Balanagar, Hyderabad 500042", "Balanagar",
                        TheatreType.SINGLE_SCREEN, 1, "70MM Screen, Dolby Digital Sound, AC Hall", "+91-40-2377-1122", 17.4622, 78.4480, "/images/theatres/single-screen.svg"),
                new TheatreSpec("hyderabad", "Sri Sai Ram 70MM", "Malkajgiri Rd, Yadav Nagar, Malkajgiri, Secunderabad, Telangana 500047", "Malkajgiri",
                        TheatreType.SINGLE_SCREEN, 1, "70MM 4K Projection, Dolby Atmos, Recliner Row", "+91-40-2705-9900", 17.4489, 78.5311, "/images/theatres/single-screen.svg"),
                new TheatreSpec("hyderabad", "Asian Tarakarama Cineplex", "Kachiguda Station Rd, Kachiguda X Roads, Badichowdi, Hyderabad 500027", "Kachiguda",
                        TheatreType.SINGLE_SCREEN, 1, "4K Laser, Dolby Atmos, Heritage Single Screen", "+91-40-2475-3344", 17.3886, 78.4945, "/images/theatres/single-screen.svg"),
                new TheatreSpec("hyderabad", "Asian Mukta A2 Sensation Cinemas", "Taj Enclave, Khairatabad / Lakdikapul, Hyderabad, Telangana 500004", "Khairatabad",
                        TheatreType.SINGLE_SCREEN, 1, "4K Digital, Dolby Sound, Central Location", "+91-40-2331-7788", 17.4052, 78.4601, "/images/theatres/single-screen.svg"),
                new TheatreSpec("hyderabad", "Arjun 70MM", "Kukatpally Housing Board / Hydernagar, NH 65, Hyderabad, Telangana 500072", "Kukatpally",
                        TheatreType.SINGLE_SCREEN, 1, "70MM Screen, Dolby Atmos, Fan Celebration Hub", "+91-40-2305-1100", 17.4931, 78.3995, "/images/theatres/single-screen.svg"),
                new TheatreSpec("hyderabad", "Sri Bhramaramba 70MM", "Hydernagar, Kukatpally, Mumbai Highway, Hyderabad, Telangana 500072", "Kukatpally / Hydernagar",
                        TheatreType.SINGLE_SCREEN, 1, "70MM 4K Laser, Dolby Atmos, Spacious Auditorium", "+91-40-2305-2211", 17.4945, 78.3910, "/images/theatres/single-screen.svg"),
                new TheatreSpec("hyderabad", "Mallikarjuna 70MM", "Hydernagar, Kukatpally, Mumbai Highway, Hyderabad, Telangana 500072", "Kukatpally / Hydernagar",
                        TheatreType.SINGLE_SCREEN, 1, "70MM 4K Laser, Dolby Atmos, Twin Complex", "+91-40-2305-2222", 17.4948, 78.3914, "/images/theatres/single-screen.svg"),
                new TheatreSpec("hyderabad", "Sai Ranga 70MM 4K Laser", "No. 1-138/1, Madhava Nagar Colony, Miyapur, Hyderabad, Telangana 500049", "Miyapur",
                        TheatreType.SINGLE_SCREEN, 1, "4K Laser, Dolby Atmos, Luxury Single Screen", "+91-40-2304-8877", 17.4974, 78.3568, "/images/theatres/single-screen.svg"),

                // === OTHER SUPPORTED REGIONS (Chennai, Bengaluru, AP, Mumbai) ===
                new TheatreSpec("chennai", "PVR Sathyam Cinemas", "8, Thiru Vi Ka Road, Peters Colony, Royapettah, Chennai, Tamil Nadu 600014", "Royapettah",
                        TheatreType.MULTIPLEX, 3, "Dolby Atmos, 4K Projection, Signature Butter Popcorn", "+91-44-4224-4224", 13.0548, 80.2584, "/images/theatres/multiplex.svg"),
                new TheatreSpec("chennai", "Vettri Theatres 4K", "511, Grand Southern Trunk (GST) Road, Chromepet, Chennai, Tamil Nadu 600044", "Chromepet",
                        TheatreType.SINGLE_SCREEN, 1, "4K RGB Laser, Dolby Atmos, Heritage Fan Cinema", "+91-44-2223-4455", 12.9516, 80.1415, "/images/theatres/single-screen.svg"),
                new TheatreSpec("chennai", "Rohini Silver Screens", "141/2, Poonamallee High Road, Koyambedu, Chennai, Tamil Nadu 600107", "Koyambedu",
                        TheatreType.MULTIPLEX, 3, "Dolby Atmos, 4K Laser, Multi-Screen Complex", "+91-44-2479-1234", 13.0732, 80.1948, "/images/theatres/multiplex.svg"),
                new TheatreSpec("chennai", "AGS Cinemas (Navalur OMR)", "5th Floor, Vivira Mall, Rajiv Gandhi Salai (OMR), Navalur, Chennai, Tamil Nadu 603103", "Navalur OMR",
                        TheatreType.MULTIPLEX, 3, "4K Projection, Dolby Atmos, Mall Dining", "+91-44-4012-7788", 12.8458, 80.2266, "/images/theatres/multiplex.svg"),

                new TheatreSpec("bengaluru", "PVR Phoenix Marketcity", "Phoenix Marketcity, Whitefield Main Road, Mahadevapura, Bengaluru, Karnataka 560048", "Whitefield",
                        TheatreType.MULTIPLEX, 3, "IMAX Laser, 4DX, Gold Class Lounge", "+91-80-6726-6000", 12.9968, 77.6969, "/images/theatres/imax.svg"),
                new TheatreSpec("bengaluru", "INOX Garuda Mall", "4th Floor, Garuda Mall, Magrath Road, Ashok Nagar, Bengaluru, Karnataka 560025", "Ashok Nagar",
                        TheatreType.MULTIPLEX, 3, "Insignia Recliners, Dolby Atmos, Central Location", "+91-80-4112-8800", 12.9702, 77.6098, "/images/theatres/multiplex.svg"),
                new TheatreSpec("bengaluru", "PVR Nexus Koramangala", "Nexus Mall, 21-22, Adugodi Main Road, Koramangala, Bengaluru, Karnataka 560095", "Koramangala",
                        TheatreType.MULTIPLEX, 3, "IMAX, Dolby Atmos, Gourmet Concessions", "+91-80-2206-7890", 12.9345, 77.6114, "/images/theatres/imax.svg"),

                new TheatreSpec("vijayawada", "PVR Ripples Mall", "3rd Floor, Ripples Mall, MG Road, Labbipet, Vijayawada, Andhra Pradesh 520010", "Labbipet",
                        TheatreType.MULTIPLEX, 3, "4K Projection, Dolby 7.1, Mall Parking", "+91-866-247-8899", 16.5015, 80.6425, "/images/theatres/multiplex.svg"),
                new TheatreSpec("vijayawada", "Cinepolis PVP Square", "PVP Square Mall, 1F 12/14, MG Road, Labbipet, Vijayawada, Andhra Pradesh 520010", "Labbipet",
                        TheatreType.MULTIPLEX, 3, "RealD 3D, Dolby Atmos, Plush Seating", "+91-866-249-7700", 16.5028, 80.6409, "/images/theatres/multiplex.svg"),
                new TheatreSpec("vijayawada", "Sailaja Theatre", "26-2-10, Gandhi Nagar, Vijayawada, Andhra Pradesh 520003", "Gandhi Nagar",
                        TheatreType.SINGLE_SCREEN, 1, "2K Digital Projection, Dolby Sound, Classic Theatre", "+91-866-257-3322", 16.5174, 80.6251, "/images/theatres/single-screen.svg"),

                new TheatreSpec("visakhapatnam", "INOX Varun Beach", "Varun Beach, 3rd Floor, R.K. Beach Road, Maharani Peta, Visakhapatnam, AP 530003", "R.K. Beach",
                        TheatreType.MULTIPLEX, 3, "Sea-View Mall, Dolby Atmos, 3D Projection", "+91-891-256-9900", 17.7107, 83.3168, "/images/theatres/multiplex.svg"),
                new TheatreSpec("visakhapatnam", "INOX CMR Central", "#52-1-35, 36, Resapuvanipalem Road, Maddilapalem, Visakhapatnam, AP 530013", "Maddilapalem",
                        TheatreType.MULTIPLEX, 3, "4K Projection, Dolby Atmos, Food Court", "+91-891-278-4455", 17.7347, 83.3189, "/images/theatres/multiplex.svg"),
                new TheatreSpec("visakhapatnam", "Sri Melody 4K Dolby Atmos", "Chitralaya Road, Suryabagh, Jagadamba Junction, Visakhapatnam, AP 530020", "Jagadamba Junction",
                        TheatreType.SINGLE_SCREEN, 1, "4K Projection, Dolby Atmos, Iconic Screen", "+91-891-256-1122", 17.7126, 83.3025, "/images/theatres/single-screen.svg"),

                new TheatreSpec("guntur", "Mythri Cinemas (Phoenix Mall)", "2nd Floor, Phoenix Mall, Grand Trunk Road, Nagarampalem, Guntur, AP 522004", "Nagarampalem",
                        TheatreType.MULTIPLEX, 3, "4K Laser, Dolby Atmos, Mall Dining", "+91-863-222-4455", 16.3067, 80.4365, "/images/theatres/multiplex.svg"),
                new TheatreSpec("guntur", "Harihar Cinemas", "Koritepadu Road, Opposite LVR Club, Lakshmipuram, Guntur, Andhra Pradesh 522007", "Lakshmipuram",
                        TheatreType.SINGLE_SCREEN, 1, "Dolby Digital, AC Auditorium, Parking", "+91-863-223-6677", 16.3102, 80.4220, "/images/theatres/single-screen.svg"),

                new TheatreSpec("tirupati", "SV Cineplex 4K Dolby Atmos", "Dr. Mahal Road, Ashok Nagar, Tirupati, Andhra Pradesh 517501", "Ashok Nagar",
                        TheatreType.MULTIPLEX, 3, "4K Laser, Dolby Atmos, Multi-Screen", "+91-877-224-5566", 13.6288, 79.4192, "/images/theatres/multiplex.svg"),

                new TheatreSpec("mumbai", "PVR Phoenix Marketcity (Kurla)", "Phoenix Marketcity, LBS Marg, Kurla West, Mumbai, Maharashtra 400070", "Kurla West",
                        TheatreType.MULTIPLEX, 3, "IMAX, 4DX, PVR Gold, Valet Parking", "+91-22-6180-1122", 19.0866, 72.8889, "/images/theatres/imax.svg"),
                new TheatreSpec("mumbai", "INOX Megaplex (Inorbit Malad)", "2nd/3rd Floor, Inorbit Mall, Link Road, Malad West, Mumbai, Maharashtra 400064", "Malad West",
                        TheatreType.MULTIPLEX, 3, "IMAX, INSIGNIA, MX4D, ScreenX", "+91-22-4068-7700", 19.1726, 72.8358, "/images/theatres/imax.svg"),
                new TheatreSpec("mumbai", "G7 Multiplex (Gaiety Galaxy)", "Swami Vivekanand Marg (S.V. Road), Bandra West, Mumbai, Maharashtra 400050", "Bandra West",
                        TheatreType.SINGLE_SCREEN, 1, "Historic Bandra Cinema, Dolby Sound, Balcony Seating", "+91-22-2642-2550", 19.0558, 72.8404, "/images/theatres/single-screen.svg")
        );

        List<Theatre> savedTheatres = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (TheatreSpec spec : specs) {
            City city = cityMap.get(spec.cityKey());
            if (city == null) {
                continue;
            }
            Theatre theatre = theatreRepository.save(Theatre.builder()
                    .city(city)
                    .state(city.getState())
                    .name(spec.name())
                    .address(spec.address())
                    .locality(spec.locality())
                    .theatreType(spec.type())
                    .facilities(spec.facilities())
                    .contactInfo(spec.contact())
                    .latitude(spec.lat())
                    .longitude(spec.lng())
                    .googleMapsUrl(TheatreService.buildGoogleMapsDirectionsUrl(spec.name(), spec.address(), city.getName()))
                    .imageUrl(spec.imageUrl())
                    .sourceName("Google Maps / BookMyShow Verified")
                    .lastVerifiedAt(now)
                    .totalScreens(spec.screenCount())
                    .active(true)
                    .operationalStatus("OPERATIONAL")
                    .build());
            savedTheatres.add(theatre);

            if (spec.type() == TheatreType.MULTIPLEX) {
                for (int sc = 1; sc <= spec.screenCount(); sc++) {
                    String screenName;
                    if (spec.name().equals("Prasads Multiplex") && sc == spec.screenCount()) {
                        screenName = "Screen " + sc + " - PCX Large Format";
                    } else if (sc == spec.screenCount()) {
                        screenName = "Screen " + sc + " - Premium Dolby Atmos";
                    } else {
                        screenName = "Screen " + sc;
                    }
                    int rows = (sc == spec.screenCount()) ? 8 : 7;
                    int cols = (sc == spec.screenCount()) ? 12 : 10;
                    createScreenWithSeats(theatre, screenName, rows, cols, 2, 3, rows - 6, 1, cols / 2);
                }
            } else {
                createScreenWithSeats(theatre, "Screen 1 - Main 70MM", 8, 12, 2, 3, 2, 1, 6);
            }
        }
        return savedTheatres;
    }

    private void createScreenWithSeats(
            Theatre theatre,
            String name,
            int rows,
            int cols,
            int silverRows,
            int goldRows,
            int platinumRows,
            int reclinerRows,
            int aisleAfter
    ) {
        ScreenRequest req = new ScreenRequest();
        req.setName(name);
        req.setRowsCount(rows);
        req.setSeatsPerRow(cols);
        req.setSilverRows(silverRows);
        req.setGoldRows(goldRows);
        req.setPlatinumRows(Math.max(1, platinumRows));
        req.setReclinerRows(reclinerRows);
        req.setAisleAfterColumn(aisleAfter);
        theatreService.addScreen(theatre.getId(), req);
    }

    private void seedTheatreWiseShowsAndDemoBookingsIfNeeded(List<Movie> movies, List<Theatre> theatres) {
        LocalDate today = LocalDate.now();
        if (showRepository.existsByShowDateGreaterThanEqualAndStatus(today, ShowStatus.ACTIVE)) {
            return;
        }
        List<Movie> nowShowing = movies.stream()
                .filter(m -> m.getStatus() == MovieStatus.NOW_SHOWING)
                .toList();
        if (nowShowing.isEmpty() || theatres.isEmpty()) {
            return;
        }

        User demoUser = userRepository.findByEmailIgnoreCase("demo.bookings@cinebook.internal")
                .orElseGet(() -> userRepository.findByEmailIgnoreCase("aarav@cinebook.com").orElseThrow());

        LocalTime[] singleScreenSlots = {
                LocalTime.of(10, 30),
                LocalTime.of(14, 0),
                LocalTime.of(18, 0),
                LocalTime.of(21, 30)
        };
        LocalTime[][] multiplexScreenSlots = {
                { LocalTime.of(10, 30), LocalTime.of(14, 15), LocalTime.of(18, 15), LocalTime.of(21, 45) },
                { LocalTime.of(11, 0), LocalTime.of(14, 45), LocalTime.of(18, 45), LocalTime.of(22, 15) },
                { LocalTime.of(11, 30), LocalTime.of(15, 30), LocalTime.of(19, 15) }
        };

        List<Booking> demoBookingsBatch = new ArrayList<>(300);
        int theatreIdx = 0;

        for (Theatre theatre : theatres) {
            List<Screen> screens = screenRepository.findByTheatreIdOrderByNameAsc(theatre.getId());
            if (screens.isEmpty()) {
                continue;
            }
            Map<Long, List<Seat>> seatsByScreen = new HashMap<>();
            for (Screen sc : screens) {
                seatsByScreen.put(sc.getId(), seatRepository.findByScreenIdAndActiveTrueOrderByRowIndexAscColIndexAsc(sc.getId()));
            }

            // Seed 2 operating days (Today & Tomorrow) cleanly per theatre
            for (int dayOffset = 0; dayOffset < 2; dayOffset++) {
                LocalDate date = today.plusDays(dayOffset);

                if (theatre.getTheatreType() == TheatreType.SINGLE_SCREEN) {
                    // MODULE 2: Single-screen theatre gets ONE distinct movie title for this operating date
                    Screen screen = screens.get(0);
                    Movie singleMovie = nowShowing.get((theatreIdx + dayOffset) % nowShowing.size());
                    List<Seat> seats = seatsByScreen.get(screen.getId());

                    for (int slotIdx = 0; slotIdx < singleScreenSlots.length; slotIdx++) {
                        LocalTime start = singleScreenSlots[slotIdx];
                        LocalTime end = start.plusMinutes(singleMovie.getDurationMinutes() + 15L);
                        Show show = createShowEntity(singleMovie, theatre, screen, date, start, end, false);
                        List<ShowSeat> createdShowSeats = buildShowSeatsForShow(show, seats);
                        applyDemoBookings(show, createdShowSeats, demoUser, demoBookingsBatch, theatreIdx + slotIdx);
                    }
                } else {
                    // MODULE 2: Multiplex gets THREE DISTINCT movie titles across its screens for this date
                    int totalNow = nowShowing.size();
                    Movie m1 = nowShowing.get((theatreIdx * 3) % totalNow);
                    Movie m2 = nowShowing.get((theatreIdx * 3 + 1) % totalNow);
                    Movie m3 = nowShowing.get((theatreIdx * 3 + 2) % totalNow);
                    Movie[] trio = { m1, m2, m3 };

                    for (int sIdx = 0; sIdx < screens.size(); sIdx++) {
                        Screen screen = screens.get(sIdx);
                        Movie allocatedMovie = trio[sIdx % 3];
                        boolean isPremiumScreen = screen.getName().contains("PCX") || screen.getName().contains("Premium");
                        List<Seat> seats = seatsByScreen.get(screen.getId());
                        LocalTime[] slots = multiplexScreenSlots[sIdx % multiplexScreenSlots.length];

                        for (int slotIdx = 0; slotIdx < slots.length; slotIdx++) {
                            LocalTime start = slots[slotIdx];
                            LocalTime end = start.plusMinutes(allocatedMovie.getDurationMinutes() + 15L);
                            Show show = createShowEntity(allocatedMovie, theatre, screen, date, start, end, isPremiumScreen);
                            List<ShowSeat> createdShowSeats = buildShowSeatsForShow(show, seats);
                            applyDemoBookings(show, createdShowSeats, demoUser, demoBookingsBatch, theatreIdx + sIdx + slotIdx);
                        }
                    }
                }

                if (demoBookingsBatch.size() >= 150) {
                    persistDemoBookingsBatch(demoBookingsBatch, demoUser);
                    demoBookingsBatch.clear();
                }
            }
            theatreIdx++;
        }

        if (!demoBookingsBatch.isEmpty()) {
            persistDemoBookingsBatch(demoBookingsBatch, demoUser);
        }
    }

    private Show createShowEntity(
            Movie movie,
            Theatre theatre,
            Screen screen,
            LocalDate date,
            LocalTime start,
            LocalTime end,
            boolean isPremiumScreen
    ) {
        if (end.isBefore(start)) {
            end = LocalTime.of(23, 55);
        }
        ShowFormat fmt = isPremiumScreen && movie.getFormatsSupported().contains("IMAX")
                ? ShowFormat.IMAX
                : (movie.getFormatsSupported().contains("3D") && start.getHour() >= 17 ? ShowFormat.THREE_D : ShowFormat.TWO_D);

        BigDecimal silver = isPremiumScreen ? new BigDecimal("220.00") : new BigDecimal("160.00");
        BigDecimal gold = isPremiumScreen ? new BigDecimal("310.00") : new BigDecimal("240.00");
        BigDecimal platinum = isPremiumScreen ? new BigDecimal("420.00") : new BigDecimal("340.00");
        BigDecimal recliner = isPremiumScreen ? new BigDecimal("620.00") : new BigDecimal("490.00");

        return showRepository.save(Show.builder()
                .movie(movie)
                .theatre(theatre)
                .screen(screen)
                .showDate(date)
                .startTime(start)
                .endTime(end)
                .language(movie.getLanguage().split(",")[0].trim())
                .format(fmt)
                .silverPrice(silver)
                .goldPrice(gold)
                .platinumPrice(platinum)
                .reclinerPrice(recliner)
                .premiumPrice(platinum)
                .status(ShowStatus.ACTIVE)
                .verified(true)
                .sourceName("Seeded Demo Schedule — Theatre-Wise Allocation")
                .build());
    }

    private List<ShowSeat> buildShowSeatsForShow(Show show, List<Seat> seats) {
        List<ShowSeat> list = new ArrayList<>(seats.size());
        for (Seat seat : seats) {
            BigDecimal price = switch (seat.getCategory()) {
                case SILVER -> show.getSilverPrice();
                case GOLD -> show.getGoldPrice();
                case PLATINUM -> show.getPlatinumPrice();
                case RECLINER -> show.getReclinerPrice();
            };
            list.add(ShowSeat.builder()
                    .show(show)
                    .seat(seat)
                    .status(ShowSeatStatus.AVAILABLE)
                    .price(price)
                    .build());
        }
        return list;
    }

    private void applyDemoBookings(
            Show show,
            List<ShowSeat> showSeats,
            User demoUser,
            List<Booking> demoBookingsBatch,
            int seedOffset
    ) {
        // Select a realistic mix of ~12-16% pre-booked seats (e.g. A1, A3, B2, center pairs in C/D/E)
        Set<String> targetCodes = new HashSet<>(List.of("A1", "A3", "B2", "C4", "C5", "D5", "D6"));
        if (seedOffset % 2 == 0) {
            targetCodes.add("E4");
            targetCodes.add("E5");
        } else {
            targetCodes.add("F3");
            targetCodes.add("F4");
        }

        List<ShowSeat> bookedSeats = showSeats.stream()
                .filter(ss -> targetCodes.contains(ss.getSeat().getSeatCode()))
                .toList();
        if (bookedSeats.isEmpty()) {
            showSeatRepository.saveAll(showSeats);
            return;
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (ShowSeat ss : bookedSeats) {
            ss.setStatus(ShowSeatStatus.BOOKED);
            subtotal = subtotal.add(ss.getPrice());
        }
        List<ShowSeat> savedShowSeats = showSeatRepository.saveAll(showSeats);
        List<ShowSeat> persistedBooked = savedShowSeats.stream()
                .filter(ss -> targetCodes.contains(ss.getSeat().getSeatCode()))
                .toList();

        Booking booking = Booking.builder()
                .bookingReference("DEMO-" + show.getId() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                .user(demoUser)
                .show(show)
                .ticketSubtotal(subtotal)
                .foodSubtotal(BigDecimal.ZERO)
                .convenienceFee(BigDecimal.ZERO)
                .taxAmount(BigDecimal.ZERO)
                .discountAmount(BigDecimal.ZERO)
                .totalAmount(subtotal)
                .isDemoSeeded(true)
                .bookingSource("SEEDED_DEMO_BOOKING")
                .status(BookingStatus.CONFIRMED)
                .qrToken("DEMO-" + UUID.randomUUID())
                .build();

        for (ShowSeat ss : persistedBooked) {
            booking.getSeats().add(BookingSeat.builder()
                    .booking(booking)
                    .showSeat(ss)
                    .seatCode(ss.getSeat().getSeatCode())
                    .category(ss.getSeat().getCategory())
                    .price(ss.getPrice())
                    .activeSeatKey("SHOW_" + show.getId() + "_SEAT_" + ss.getSeat().getId())
                    .build());
        }
        demoBookingsBatch.add(booking);
    }

    private void persistDemoBookingsBatch(List<Booking> bookings, User demoUser) {
        List<Booking> saved = bookingRepository.saveAll(bookings);
        List<Payment> payments = new ArrayList<>(saved.size());
        LocalDateTime now = LocalDateTime.now();
        for (Booking b : saved) {
            payments.add(Payment.builder()
                    .paymentReference("PAY-DEMO-" + b.getId() + "-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase())
                    .booking(b)
                    .user(demoUser)
                    .paymentMethod(PaymentMethod.UPI)
                    .amount(b.getTotalAmount())
                    .status(PaymentStatus.SUCCESS)
                    .transactionId("DEMO-TXN-" + b.getId())
                    .paidAt(now)
                    .build());
        }
        paymentRepository.saveAll(payments);
    }

    private void seedReviewsIfEmpty(List<Movie> movies) {
        if (reviewRepository.count() > 0 || movies.isEmpty()) {
            return;
        }
        User customer = userRepository.findByEmailIgnoreCase("aarav@cinebook.com").orElse(null);
        if (customer == null) {
            return;
        }
        List<Review> sampleReviews = new ArrayList<>();
        int count = Math.min(4, movies.size());
        for (int i = 0; i < count; i++) {
            Movie m = movies.get(i);
            if (m.getStatus() == MovieStatus.NOW_SHOWING) {
                sampleReviews.add(Review.builder()
                        .user(customer)
                        .movie(m)
                        .rating(5 - (i % 2))
                        .comment("Awesome theatrical watch! Crisp 4K projection and thumping Dolby Atmos audio.")
                        .build());
            }
        }
        reviewRepository.saveAll(sampleReviews);
    }

    private record TheatreSpec(
            String cityKey,
            String name,
            String address,
            String locality,
            TheatreType type,
            int screenCount,
            String facilities,
            String contact,
            double lat,
            double lng,
            String imageUrl
    ) {
    }
}
