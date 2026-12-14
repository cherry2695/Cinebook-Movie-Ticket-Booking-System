package com.cinebook.config;

import com.cinebook.dto.theatre.ScreenRequest;
import com.cinebook.entity.*;
import com.cinebook.entity.enums.*;
import com.cinebook.repository.*;
import com.cinebook.service.ShowService;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
    private final ShowRepository showRepository;
    private final FoodItemRepository foodItemRepository;
    private final CouponRepository couponRepository;
    private final ReviewRepository reviewRepository;
    private final TheatreService theatreService;
    private final ShowService showService;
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
        List<Movie> movies = seedMoviesIfEmpty();
        List<Theatre> theatres = seedTheatresAndScreensIfEmpty();
        seedUpcomingShowsIfNeeded(movies, theatres);
        seedReviewsIfEmpty(movies);
        log.info("CineBook data seeding check completed.");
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
    }

    private void seedCitiesIfEmpty() {
        if (cityRepository.count() > 0) {
            return;
        }
        List<City> cities = List.of(
                City.builder().name("Hyderabad").state("Telangana").active(true).build(),
                City.builder().name("Bengaluru").state("Karnataka").active(true).build(),
                City.builder().name("Mumbai").state("Maharashtra").active(true).build(),
                City.builder().name("Delhi").state("Delhi NCR").active(true).build(),
                City.builder().name("Chennai").state("Tamil Nadu").active(true).build(),
                City.builder().name("Pune").state("Maharashtra").active(true).build()
        );
        cityRepository.saveAll(cities);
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

    private List<Movie> seedMoviesIfEmpty() {
        if (movieRepository.count() > 0) {
            return movieRepository.findAll();
        }
        LocalDate today = LocalDate.now();
        List<Movie> movies = List.of(
                Movie.builder()
                        .title("Devara: Rise of the Tide")
                        .description("An epic coastal action drama following a fearless guardian who stands between ruthless smugglers and the sacred sea.")
                        .posterUrl("/images/posters/devara-tide.svg")
                        .bannerUrl("/images/banners/devara-tide.svg")
                        .genre("Action / Drama")
                        .language("Telugu")
                        .durationMinutes(168)
                        .releaseDate(today.minusDays(12))
                        .certification("UA")
                        .director("Koratala Vamsi")
                        .castMembers("N. T. Ramarao, Janhvi Kapoor, Saif Ali Khan")
                        .rating(new BigDecimal("8.9"))
                        .trailerUrl("https://www.youtube.com/embed/5cx7rvMvAWo")
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Singham: Code Crimson")
                        .description("A relentless special-task officer uncovers a transcontinental cyber-syndicate threatening the nation's power grid.")
                        .posterUrl("/images/posters/code-crimson.svg")
                        .bannerUrl("/images/banners/code-crimson.svg")
                        .genre("Action / Thriller")
                        .language("Hindi")
                        .durationMinutes(152)
                        .releaseDate(today.minusDays(8))
                        .certification("UA")
                        .director("Rohit Mehra")
                        .castMembers("Ajay Devgn, Deepika Padukone, Arjun Kapoor")
                        .rating(new BigDecimal("8.5"))
                        .trailerUrl("https://www.youtube.com/embed/MD7v0-igVIM")
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Vikramaditya: Neon Fortress")
                        .description("In a near-future Chennai metropolis, a retired intelligence decoder races against time to disarm an AI black-site.")
                        .posterUrl("/images/posters/neon-fortress.svg")
                        .bannerUrl("/images/banners/neon-fortress.svg")
                        .genre("Sci-Fi / Thriller")
                        .language("Tamil")
                        .durationMinutes(158)
                        .releaseDate(today.minusDays(5))
                        .certification("UA")
                        .director("Lokesh Narayan")
                        .castMembers("Kamal Haasan, Vijay Sethupathi, Fahadh Faasil")
                        .rating(new BigDecimal("9.1"))
                        .trailerUrl("https://www.youtube.com/embed/OKBMCL-frPU")
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Monsoon Over Kochi")
                        .description("A poetic mystery-thriller set in the misty backwaters of Kerala where an old lighthouse holds a decades-old secret.")
                        .posterUrl("/images/posters/monsoon-kochi.svg")
                        .bannerUrl("/images/banners/monsoon-kochi.svg")
                        .genre("Mystery / Drama")
                        .language("Malayalam")
                        .durationMinutes(141)
                        .releaseDate(today.minusDays(15))
                        .certification("U")
                        .director("Jeethu Thomas")
                        .castMembers("Prithviraj Sukumaran, Parvathy Thiruvothu, Tovino Thomas")
                        .rating(new BigDecimal("8.8"))
                        .trailerUrl("https://www.youtube.com/embed/0q4b5wH2V0Y")
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Kantara: Spirit of the Grove")
                        .description("A visually breathtaking folklore saga celebrating ancestral traditions, forest guardianship, and mythic justice.")
                        .posterUrl("/images/posters/spirit-grove.svg")
                        .bannerUrl("/images/banners/spirit-grove.svg")
                        .genre("Folklore / Action")
                        .language("Kannada")
                        .durationMinutes(150)
                        .releaseDate(today.minusDays(10))
                        .certification("UA")
                        .director("Rishab Shetty")
                        .castMembers("Rishab Shetty, Sapthami Gowda, Kishore")
                        .rating(new BigDecimal("9.2"))
                        .trailerUrl("https://www.youtube.com/embed/8mrVmf239GU")
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Solaris Horizon")
                        .description("Astronauts aboard humanity's first deep-orbit observatory discover an anomalous signal rewriting cosmic history.")
                        .posterUrl("/images/posters/solaris-horizon.svg")
                        .bannerUrl("/images/banners/solaris-horizon.svg")
                        .genre("Sci-Fi / Adventure")
                        .language("English")
                        .durationMinutes(164)
                        .releaseDate(today.minusDays(4))
                        .certification("UA")
                        .director("Christopher Vance")
                        .castMembers("Cillian Murphy, Rebecca Ferguson, Oscar Isaac")
                        .rating(new BigDecimal("9.0"))
                        .trailerUrl("https://www.youtube.com/embed/zSWdZVtXT7E")
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Banjara Beats")
                        .description("Two rival street-music crews from Hyderabad and Mumbai unite for an unforgettable national championship tour.")
                        .posterUrl("/images/posters/banjara-beats.svg")
                        .bannerUrl("/images/banners/banjara-beats.svg")
                        .genre("Musical / Romance")
                        .language("Hindi")
                        .durationMinutes(136)
                        .releaseDate(today.minusDays(7))
                        .certification("U")
                        .director("Zoya Malhotra")
                        .castMembers("Ranveer Singh, Alia Bhatt, Siddhant Chaturvedi")
                        .rating(new BigDecimal("8.3"))
                        .trailerUrl("https://www.youtube.com/embed/JfbxcD6biOk")
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Golconda Heist")
                        .description("A slick ensemble caper centered on recovering a priceless Nizami emerald hidden beneath Hyderabad's historic vaults.")
                        .posterUrl("/images/posters/golconda-heist.svg")
                        .bannerUrl("/images/banners/golconda-heist.svg")
                        .genre("Comedy / Thriller")
                        .language("Telugu")
                        .durationMinutes(139)
                        .releaseDate(today.minusDays(6))
                        .certification("UA")
                        .director("Trivikram Rao")
                        .castMembers("Mahesh Babu, Rashmika Mandanna, Prakash Raj")
                        .rating(new BigDecimal("8.6"))
                        .trailerUrl("https://www.youtube.com/embed/2y_Z4vC4wU0")
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Crimson Courtroom")
                        .description("A fierce defense attorney takes on a high-stakes corporate cover-up that shakes the corridors of Mumbai power.")
                        .posterUrl("/images/posters/crimson-courtroom.svg")
                        .bannerUrl("/images/banners/crimson-courtroom.svg")
                        .genre("Drama / Thriller")
                        .language("Hindi")
                        .durationMinutes(145)
                        .releaseDate(today.minusDays(9))
                        .certification("A")
                        .director("Hansal Kapoor")
                        .castMembers("Manoj Bajpayee, Tabu, Pankaj Tripathi")
                        .rating(new BigDecimal("8.7"))
                        .trailerUrl("https://www.youtube.com/embed/L3oOldViIgY")
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Marina Midnight")
                        .description("Four strangers share an overnight train from Chennai to Madurai, each carrying a secret that connects their fates.")
                        .posterUrl("/images/posters/marina-midnight.svg")
                        .bannerUrl("/images/banners/marina-midnight.svg")
                        .genre("Romance / Drama")
                        .language("Tamil")
                        .durationMinutes(132)
                        .releaseDate(today.minusDays(3))
                        .certification("U")
                        .director("Mani Karthik")
                        .castMembers("Suriya, Sai Pallavi, Dulquer Salmaan")
                        .rating(new BigDecimal("8.4"))
                        .trailerUrl("https://www.youtube.com/embed/s4g5iP2M6M4")
                        .status(MovieStatus.NOW_SHOWING)
                        .build(),
                Movie.builder()
                        .title("Kalki: Astral Dawn")
                        .description("The next chapter in the futuristic mythological saga awakens ancient celestial forces across the desert wastes.")
                        .posterUrl("/images/posters/astral-dawn.svg")
                        .bannerUrl("/images/banners/astral-dawn.svg")
                        .genre("Mythology / Sci-Fi")
                        .language("Telugu")
                        .durationMinutes(175)
                        .releaseDate(today.plusDays(18))
                        .certification("UA")
                        .director("Nag Ashwin")
                        .castMembers("Prabhas, Amitabh Bachchan, Kamal Haasan")
                        .rating(new BigDecimal("9.3"))
                        .trailerUrl("https://www.youtube.com/embed/kQDd1AhGIHk")
                        .status(MovieStatus.COMING_SOON)
                        .build(),
                Movie.builder()
                        .title("Aether Protocol")
                        .description("An elite cyber-espionage unit must recover a rogue quantum key before global markets collapse.")
                        .posterUrl("/images/posters/aether-protocol.svg")
                        .bannerUrl("/images/banners/aether-protocol.svg")
                        .genre("Action / Espionage")
                        .language("English")
                        .durationMinutes(148)
                        .releaseDate(today.plusDays(25))
                        .certification("UA")
                        .director("Denis Mercer")
                        .castMembers("Tom Cruise, Hayley Atwell, Simon Pegg")
                        .rating(new BigDecimal("8.8"))
                        .trailerUrl("https://www.youtube.com/embed/avz06PDqDbM")
                        .status(MovieStatus.COMING_SOON)
                        .build(),
                Movie.builder()
                        .title("Sahyadri Legends")
                        .description("A sweeping historical war epic recounting unmatched valor across the rugged forts of the Western Ghats.")
                        .posterUrl("/images/posters/sahyadri-legends.svg")
                        .bannerUrl("/images/banners/sahyadri-legends.svg")
                        .genre("Historical / Action")
                        .language("Hindi")
                        .durationMinutes(162)
                        .releaseDate(today.plusDays(32))
                        .certification("UA")
                        .director("Ashutosh Deshmukh")
                        .castMembers("Vicky Kaushal, Rashmika Mandanna, Akshaye Khanna")
                        .rating(new BigDecimal("8.9"))
                        .trailerUrl("https://www.youtube.com/embed/77vRywnqQmc")
                        .status(MovieStatus.COMING_SOON)
                        .build(),
                Movie.builder()
                        .title("Malabar Odyssey")
                        .description("Two childhood friends set off on an unforgettable motorcycle journey along India's sunlit spice coast.")
                        .posterUrl("/images/posters/malabar-odyssey.svg")
                        .bannerUrl("/images/banners/malabar-odyssey.svg")
                        .genre("Adventure / Comedy")
                        .language("Malayalam")
                        .durationMinutes(138)
                        .releaseDate(today.plusDays(40))
                        .certification("U")
                        .director("Anjali Menon")
                        .castMembers("Dulquer Salmaan, Nazriya Nazim, Nivin Pauly")
                        .rating(new BigDecimal("8.6"))
                        .trailerUrl("https://www.youtube.com/embed/8pR1bH2L8vY")
                        .status(MovieStatus.COMING_SOON)
                        .build()
        );
        return movieRepository.saveAll(movies);
    }

    private List<Theatre> seedTheatresAndScreensIfEmpty() {
        if (theatreRepository.count() > 0) {
            return theatreRepository.findAll();
        }
        Map<String, City> cityMap = cityRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getName().toLowerCase(), Function.identity()));

        List<TheatreSpec> specs = List.of(
                new TheatreSpec("hyderabad", "CineBook Luxe IMAX - Banjara Hills", "Road No. 12, Banjara Hills, Hyderabad 500034",
                        "IMAX Laser, Dolby Atmos, Recliner Lounge, Valet Parking", "+91-40-2335-8800"),
                new TheatreSpec("hyderabad", "AMB Grand Cinemas - Gachibowli", " Kondapur Main Road, Gachibowli, Hyderabad 500084",
                        "4K Laser Projection, Dolby 7.1, Gourmet Food Court", "+91-40-2300-4455"),
                new TheatreSpec("bengaluru", "CineBook Orion Flagship - Rajajinagar", "Dr. Rajkumar Road, Malleswaram West, Bengaluru 560055",
                        "IMAX, 4DX Motion Seats, Wheelchair Access, EV Charging", "+91-80-2268-7700"),
                new TheatreSpec("mumbai", "CineBook Icon Phoenix - Lower Parel", "Senapati Bapat Marg, Lower Parel, Mumbai 400013",
                        "IMAX with Laser, VIP Gold Lounge, Gourmet Bar", "+91-22-4090-1122"),
                new TheatreSpec("delhi", "CineBook Select City - Saket", "District Centre, Saket, New Delhi 110017",
                        "Dolby Atmos, 4K RGB Laser, Luxury Recliners", "+91-11-4058-9900"),
                new TheatreSpec("chennai", "CineBook Sathyam Heritage - Royapettah", "Thiru Vi Ka Road, Royapettah, Chennai 600014",
                        "Dolby Atmos, Iconic Butter Popcorn Counter, 4K Projection", "+91-44-4224-4224"),
                new TheatreSpec("pune", "CineBook Pavilion Premiere - SB Road", "Senapati Bapat Road, Shivajinagar, Pune 411016",
                        "IMAX, Dolby Atmos, Lounge Seating, Free Wi-Fi", "+91-20-6682-3300")
        );

        List<Theatre> savedTheatres = new ArrayList<>();
        for (TheatreSpec spec : specs) {
            City city = cityMap.get(spec.cityKey());
            if (city == null) {
                continue;
            }
            Theatre theatre = theatreRepository.save(Theatre.builder()
                    .city(city)
                    .name(spec.name())
                    .address(spec.address().trim())
                    .facilities(spec.facilities())
                    .contactInfo(spec.contact())
                    .totalScreens(2)
                    .active(true)
                    .build());
            savedTheatres.add(theatre);

            createScreenWithSeats(theatre, "Audi 1 - Dolby Atmos", 8, 12, 3, 3, 2, 6);
            createScreenWithSeats(theatre, "Audi 2 - IMAX Laser", 9, 14, 3, 3, 3, 7);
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
            int premiumRows,
            int aisleAfter
    ) {
        ScreenRequest req = new ScreenRequest();
        req.setName(name);
        req.setRowsCount(rows);
        req.setSeatsPerRow(cols);
        req.setSilverRows(silverRows);
        req.setGoldRows(goldRows);
        req.setPremiumRows(premiumRows);
        req.setAisleAfterColumn(aisleAfter);
        theatreService.addScreen(theatre.getId(), req);
    }

    private void seedUpcomingShowsIfNeeded(List<Movie> movies, List<Theatre> theatres) {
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

        LocalTime[] slotStarts = {
                LocalTime.of(10, 15),
                LocalTime.of(13, 45),
                LocalTime.of(17, 15),
                LocalTime.of(20, 45)
        };

        int movieCursor = 0;
        for (Theatre theatre : theatres) {
            List<Screen> screens = screenRepository.findByTheatreIdOrderByNameAsc(theatre.getId());
            for (int dayOffset = 0; dayOffset < 4; dayOffset++) {
                LocalDate date = today.plusDays(dayOffset);
                for (int sIdx = 0; sIdx < screens.size(); sIdx++) {
                    Screen screen = screens.get(sIdx);
                    ShowFormat format = sIdx == 1 ? ShowFormat.IMAX : ShowFormat.TWO_D;
                    BigDecimal silver = sIdx == 1 ? new BigDecimal("260.00") : new BigDecimal("180.00");
                    BigDecimal gold = sIdx == 1 ? new BigDecimal("360.00") : new BigDecimal("260.00");
                    BigDecimal premium = sIdx == 1 ? new BigDecimal("520.00") : new BigDecimal("380.00");

                    for (int slotIdx = 0; slotIdx < slotStarts.length; slotIdx++) {
                        Movie movie = nowShowing.get((movieCursor + slotIdx + sIdx + dayOffset) % nowShowing.size());
                        LocalTime start = slotStarts[slotIdx];
                        LocalTime end = start.plusMinutes(movie.getDurationMinutes() + 15L);

                        if (end.isBefore(start)) {
                            end = LocalTime.of(23, 55);
                        }

                        Show show = Show.builder()
                                .movie(movie)
                                .theatre(theatre)
                                .screen(screen)
                                .showDate(date)
                                .startTime(start)
                                .endTime(end)
                                .language(movie.getLanguage())
                                .format(slotIdx == 2 && sIdx == 0 ? ShowFormat.THREE_D : format)
                                .silverPrice(silver)
                                .goldPrice(gold)
                                .premiumPrice(premium)
                                .status(ShowStatus.ACTIVE)
                                .build();
                        show = showRepository.save(show);
                        showService.initializeShowSeats(show);
                    }
                }
            }
            movieCursor += 2;
        }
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
            sampleReviews.add(Review.builder()
                    .user(customer)
                    .movie(movies.get(i))
                    .rating(5 - (i % 2))
                    .comment("Terrific theatrical experience! Incredible sound design, gripping pacing, and stunning visuals on the big screen.")
                    .build());
        }
        reviewRepository.saveAll(sampleReviews);
    }

    private record TheatreSpec(String cityKey, String name, String address, String facilities, String contact) {
    }
}
