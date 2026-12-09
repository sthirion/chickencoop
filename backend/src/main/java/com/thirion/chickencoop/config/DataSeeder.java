package com.thirion.chickencoop.config;

import com.thirion.chickencoop.entity.Breed;
import com.thirion.chickencoop.entity.Chicken;
import com.thirion.chickencoop.entity.Coop;
import com.thirion.chickencoop.entity.EggRecord;
import com.thirion.chickencoop.entity.User;
import com.thirion.chickencoop.entity.UserRole;
import com.thirion.chickencoop.repository.BreedRepository;
import com.thirion.chickencoop.repository.ChickenRepository;
import com.thirion.chickencoop.repository.CoopRepository;
import com.thirion.chickencoop.repository.EggRecordRepository;
import com.thirion.chickencoop.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Random;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    @Value("${seed.data:false}")
    private boolean seedData;

    @Value("${admin.email}")
    private String adminEmail;

    @Value("${admin.password}")
    private String adminPassword;

    @Autowired
    private ChickenRepository chickenRepository;

    @Autowired
    private EggRecordRepository eggRecordRepository;

    @Autowired
    private BreedRepository breedRepository;

    @Autowired
    private CoopRepository coopRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Always seed reference data
        seedBreeds();
        Coop defaultCoop = seedDefaultCoop();
        seedAdminUser();

        // Check command line args for --seed-data flag
        boolean shouldSeed = seedData;
        for (String arg : args) {
            if ("--seed-data".equals(arg)) {
                shouldSeed = true;
                break;
            }
        }

        if (!shouldSeed) {
            logger.info("Skipping chicken/egg data seeding. Use --seed-data argument to enable.");
            return;
        }

        logger.info("Seeding database with sample data...");

        // Create chickens (scoped to default coop)
        Long coopId = defaultCoop.getId();
        Chicken betsy = new Chicken("Betsy", "Rhode Island Red", 2023);
        betsy.setCoopId(coopId);
        Chicken clucky = new Chicken("Clucky", "Leghorn", 2022);
        clucky.setCoopId(coopId);
        Chicken henrietta = new Chicken("Henrietta", "Plymouth Rock", 2024);
        henrietta.setCoopId(coopId);
        Chicken penny = new Chicken("Penny", "Sussex", 2023);
        penny.setCoopId(coopId);

        chickenRepository.save(betsy);
        chickenRepository.save(clucky);
        chickenRepository.save(henrietta);
        chickenRepository.save(penny);

        logger.info("Created 4 chickens");

        // Seed egg records for November and December
        Random random = new Random(42); // Fixed seed for consistent data

        // November data (full month)
        LocalDate novStart = LocalDate.of(2025, 11, 1);
        LocalDate novEnd = LocalDate.of(2025, 11, 30);

        // Betsy - consistent layer, started Nov 1
        for (LocalDate date = novStart; !date.isAfter(novEnd); date = date.plusDays(1)) {
            int count = random.nextInt(3) > 0 ? 1 : 0; // 66% chance of laying
            if (count > 0) {
                eggRecordRepository.save(new EggRecord(date, count, betsy));
            }
        }

        // Clucky - started laying Nov 9
        LocalDate cluckyStart = LocalDate.of(2025, 11, 9);
        for (LocalDate date = cluckyStart; !date.isAfter(novEnd); date = date.plusDays(1)) {
            int count = random.nextInt(2); // 50% chance of laying
            if (count > 0) {
                eggRecordRepository.save(new EggRecord(date, count, clucky));
            }
        }

        // Henrietta - very consistent, started Nov 1
        for (LocalDate date = novStart; !date.isAfter(novEnd); date = date.plusDays(1)) {
            eggRecordRepository.save(new EggRecord(date, 1, henrietta));
        }

        // Penny - sporadic layer
        for (LocalDate date = novStart; !date.isAfter(novEnd); date = date.plusDays(1)) {
            int count = random.nextInt(4) > 2 ? 1 : 0; // 25% chance of laying
            if (count > 0) {
                eggRecordRepository.save(new EggRecord(date, count, penny));
            }
        }

        logger.info("Created November egg records");

        // December data (up to today - Dec 10)
        LocalDate decStart = LocalDate.of(2025, 12, 1);
        LocalDate today = LocalDate.now();

        // Betsy - all days in December so far
        for (LocalDate date = decStart; !date.isAfter(today); date = date.plusDays(1)) {
            eggRecordRepository.save(new EggRecord(date, 1, betsy));
        }

        // Clucky - missed Dec 1, then consistent
        for (LocalDate date = LocalDate.of(2025, 12, 2); !date.isAfter(today); date = date.plusDays(1)) {
            eggRecordRepository.save(new EggRecord(date, 1, clucky));
        }

        // Henrietta - every day
        for (LocalDate date = decStart; !date.isAfter(today); date = date.plusDays(1)) {
            eggRecordRepository.save(new EggRecord(date, 1, henrietta));
        }

        // Penny - started Dec 5
        for (LocalDate date = LocalDate.of(2025, 12, 5); !date.isAfter(today); date = date.plusDays(1)) {
            int count = random.nextInt(3) > 0 ? 1 : 0; // 66% chance
            if (count > 0) {
                eggRecordRepository.save(new EggRecord(date, count, penny));
            }
        }

        logger.info("Created December egg records");
        logger.info("Data seeding completed successfully!");
    }

    private Coop seedDefaultCoop() {
        if (coopRepository.count() == 0) {
            Coop coop = coopRepository.save(new Coop("Thirion Coop"));
            logger.info("Created default coop: Thirion Coop (id={})", coop.getId());
            return coop;
        }
        return coopRepository.findAll().get(0);
    }

    private void seedAdminUser() {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setFullName("Admin");
            admin.setRole(UserRole.ADMIN);
            userRepository.save(admin);
            logger.info("Created admin user: {} (password set from ADMIN_PASSWORD env var)", adminEmail);
        }
    }

    private void seedBreeds() {
        // Only seed breeds if database is empty
        if (breedRepository.count() > 0) {
            logger.info("Breeds already exist, skipping breed seeding");
            return;
        }

        logger.info("Seeding chicken breeds...");

        breedRepository.save(new Breed("Rhode Island Red", "Excellent brown egg layer, dual-purpose breed"));
        breedRepository.save(new Breed("Leghorn", "Prolific white egg layer, small and active"));
        breedRepository.save(new Breed("Plymouth Rock", "Friendly dual-purpose breed, brown eggs"));
        breedRepository.save(new Breed("Sussex", "Calm and friendly, good brown egg layer"));
        breedRepository.save(new Breed("Orpington", "Large, docile breed, excellent for families"));
        breedRepository.save(new Breed("Wyandotte", "Cold-hardy, good brown egg layer"));
        breedRepository.save(new Breed("Australorp", "World record egg layer, black plumage"));
        breedRepository.save(new Breed("Marans", "Dark brown egg layer, French breed"));
        breedRepository.save(new Breed("Silkie", "Fluffy ornamental breed, broody"));
        breedRepository.save(new Breed("Brahma", "Large, gentle giant with feathered feet"));
        breedRepository.save(new Breed("Cochin", "Fluffy and friendly, cold-hardy"));
        breedRepository.save(new Breed("Ameraucana", "Blue/green egg layer, bearded"));
        breedRepository.save(new Breed("Easter Egger", "Colorful eggs, mixed heritage"));
        breedRepository.save(new Breed("Barnevelder", "Dark brown eggs, Dutch breed"));
        breedRepository.save(new Breed("Welsummer", "Speckled dark brown eggs"));
        breedRepository.save(new Breed("Red Star", "High-production brown egg layer, sex-link hybrid"));

        logger.info("Seeded 16 chicken breeds");
    }
}
