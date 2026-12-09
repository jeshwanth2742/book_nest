package com.booknest.config;

import com.booknest.entity.Book;
import com.booknest.entity.Role;
import com.booknest.entity.User;
import com.booknest.repository.BookRepository;
import com.booknest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Runs once at application startup and inserts:
 *  - two dev accounts (user@booknest.local / admin@booknest.local)
 *  - 100+ fictional books across 17 categories, each with a fictional author
 *
 * Fully idempotent: every step first checks whether data already exists, so
 * restarting the app never creates duplicates and never wipes real data.
 * This replaces a hand-written data.sql - see class-level generator methods
 * for how the catalogue is produced instead of hard-coding 100+ rows.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;

    private static final Random RANDOM = new Random(42); // fixed seed -> reproducible local data

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedUsers();
        seedBooks();
    }

    // ---------------------------------------------------------------------
    // Users
    // ---------------------------------------------------------------------
    private void seedUsers() {
        createIfMissing("Demo User", "user@booknest.local", "User@123", Role.USER);
        createIfMissing("BookNest Admin", "admin@booknest.local", "Admin@123", Role.ADMIN);
    }

    private void createIfMissing(String name, String email, String rawPassword, Role role) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User user = User.builder()
                .name(name)
                .email(email)
                .password(passwordEncoder.encode(rawPassword))
                .role(role)
                .build();
        userRepository.save(user);
        log.info("Seeded {} account: {}", role, email);
    }

    // ---------------------------------------------------------------------
    // Books - programmatic generator (author/title/tag pools combined by
    // category x difficulty x variant index) instead of hand-written rows.
    // ---------------------------------------------------------------------

    private static final String[] CATEGORIES = {
            "Programming", "Java", "Python", "Web Development", "Database", "AI",
            "Machine Learning", "Data Science", "Cloud", "Cybersecurity", "DevOps",
            "Software Engineering", "Fiction", "Mystery", "Fantasy", "Self Development", "Business"
    };

    private static final String[] DIFFICULTIES = {"Beginner", "Intermediate", "Advanced"};

    private static final String[] FIRST_NAMES = {
            "Aria", "Kavin", "Meera", "Rohan", "Elena", "Marcus", "Priya", "Devon",
            "Sofia", "Nikhil", "Grace", "Leo", "Ishaan", "Nora", "Tariq", "Yuki",
            "Camille", "Owen", "Zara", "Felix"
    };

    private static final String[] LAST_NAMES = {
            "Nakamura", "Iyer", "Bennett", "Okafor", "Rossi", "Kapoor", "Sinclair",
            "Andersson", "Mehta", "Fontaine", "Whitfield", "Rao", "Callahan", "Novak",
            "D'Souza", "Larsson", "Hartley", "Chowdhury", "Reyes", "Lindqvist"
    };

    private static final String[] TITLE_ADJECTIVES = {
            "Practical", "Essential", "Modern", "Complete", "The Art of", "Mastering",
            "Hands-On", "Pragmatic", "The Definitive Guide to", "Beyond", "Rethinking",
            "Foundations of", "Advanced", "Everyday", "The Craft of"
    };

    private static final String[][] CATEGORY_TAGS = {
            {"programming", "fundamentals", "clean-code"},
            {"java", "spring", "backend"},
            {"python", "scripting", "automation"},
            {"web", "frontend", "javascript"},
            {"database", "sql", "modeling"},
            {"ai", "neural-networks", "reasoning"},
            {"machine-learning", "models", "statistics"},
            {"data-science", "analytics", "visualization"},
            {"cloud", "scalability", "infrastructure"},
            {"cybersecurity", "network-security", "threats"},
            {"devops", "ci-cd", "automation"},
            {"software-engineering", "architecture", "design-patterns"},
            {"fiction", "storytelling", "character-driven"},
            {"mystery", "suspense", "detective"},
            {"fantasy", "world-building", "adventure"},
            {"self-development", "habits", "productivity"},
            {"business", "strategy", "leadership"}
    };

    // Fictional "series"/theme nouns per category so titles read naturally,
    // e.g. "Practical Java: The Quiet Compiler".
    private static final String[][] CATEGORY_SUBTITLES = {
            {"Code That Lasts", "The Readable System", "Loops and Ledgers"},
            {"The Quiet Compiler", "Beans and Beyond", "Threads of Logic"},
            {"Snakes in the Shell", "The Lazy Script", "Indentation Matters"},
            {"The Living Browser", "Component by Component", "The Async Frontier"},
            {"The Normalized Kingdom", "Query and Consequence", "Schemas of Truth"},
            {"The Reasoning Machine", "Signals and Silence", "The Inference Trail"},
            {"The Weighted Path", "Gradients and Ghosts", "The Overfit Garden"},
            {"Numbers That Speak", "The Clean Dataset", "Charts of Consequence"},
            {"The Elastic Server", "Beyond the Rack", "The Distributed Nest"},
            {"The Locked Gate", "Shadows in the Firewall", "The Patched Perimeter"},
            {"The Deploy Loop", "Pipelines and Patience", "The Automated Hand"},
            {"The Living Architecture", "Patterns Over Time", "The Maintainable Path"},
            {"The Unfinished Letter", "A House of Quiet Rooms", "The Long Way Home"},
            {"The Missing Hour", "A Case for Two", "The Silent Witness"},
            {"The Last Cartographer", "Embers of the Old Realm", "The Glass Kingdom"},
            {"The Small Daily Choice", "A Quieter Ambition", "The Habit Ledger"},
            {"The Honest Pitch", "Decisions Under Pressure", "The Long Game"}
    };

    private void seedBooks() {
        long existing = bookRepository.count();
        if (existing >= 100) {
            log.info("Book catalogue already seeded ({} books) - skipping.", existing);
            return;
        }

        List<Book> books = generateBooks();
        bookRepository.saveAll(books);
        log.info("Seeded {} fictional books across {} categories.", books.size(), CATEGORIES.length);
    }

    private List<Book> generateBooks() {
        List<Book> books = new ArrayList<>();
        int authorCursor = 0;

        for (int c = 0; c < CATEGORIES.length; c++) {
            String category = CATEGORIES[c];
            String[] tags = CATEGORY_TAGS[c];
            String[] subtitles = CATEGORY_SUBTITLES[c];

            // ~7 books per category x 17 categories = 119 books (comfortably over 100).
            for (int i = 0; i < 7; i++) {
                String author = authorName(authorCursor++);
                String adjective = TITLE_ADJECTIVES[RANDOM.nextInt(TITLE_ADJECTIVES.length)];
                String subtitle = subtitles[i % subtitles.length];
                String title = adjective + " " + category + ": " + subtitle;
                String difficulty = DIFFICULTIES[i % DIFFICULTIES.length];

                BigDecimal price = randomPrice();
                double rating = randomRating();
                String tagString = String.join(",", tags);
                String description = buildDescription(category, difficulty, subtitle);

                books.add(Book.builder()
                        .title(title)
                        .author(author)
                        .category(category)
                        .tags(tagString)
                        .description(description)
                        .price(price)
                        .rating(rating)
                        .difficultyLevel(difficulty)
                        .coverImage("generated:" + slug(title))
                        .build());
            }
        }
        return books;
    }

    private String authorName(int index) {
        String first = FIRST_NAMES[index % FIRST_NAMES.length];
        String last = LAST_NAMES[(index / FIRST_NAMES.length + index) % LAST_NAMES.length];
        return first + " " + last;
    }

    private BigDecimal randomPrice() {
        // ₹249 - ₹999, rounded to nearest 10 for realistic-looking price tags.
        int raw = 249 + RANDOM.nextInt(999 - 249 + 1);
        int rounded = Math.round(raw / 10f) * 10;
        return BigDecimal.valueOf(rounded).setScale(2, RoundingMode.HALF_UP);
    }

    private double randomRating() {
        // 3.0 - 5.0, one decimal place.
        double value = 3.0 + RANDOM.nextDouble() * 2.0;
        return Math.round(value * 10.0) / 10.0;
    }

    private String buildDescription(String category, String difficulty, String subtitle) {
        return String.format(
                "A %s-level guide in the %s space, exploring \"%s\" through practical, "
                        + "example-driven chapters designed for readers who want depth without unnecessary jargon.",
                difficulty.toLowerCase(), category, subtitle);
    }

    private String slug(String title) {
        return title.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
