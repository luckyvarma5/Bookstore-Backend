package com.bookstore.config;

import com.bookstore.model.*;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Seeds a default admin account, a sample customer account, and a handful of
 * catalogue books on first run so the app is immediately usable end to end.
 * Passwords are hashed at runtime with the app's own PasswordEncoder, so the
 * demo credentials below are guaranteed to work without any manual SQL.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, BookRepository bookRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedBooks();
    }

    private void seedUsers() {
        if (!userRepository.existsByEmail("admin@bookstore.com")) {
            userRepository.save(User.builder()
                    .name("Store Admin")
                    .email("admin@bookstore.com")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(Role.ADMIN)
                    .build());
            System.out.println("Seeded admin account -> admin@bookstore.com / Admin@123");
        }

        if (!userRepository.existsByEmail("jane@bookstore.com")) {
            userRepository.save(User.builder()
                    .name("Jane Reader")
                    .email("jane@bookstore.com")
                    .password(passwordEncoder.encode("Customer@123"))
                    .role(Role.CUSTOMER)
                    .build());
            System.out.println("Seeded demo customer -> jane@bookstore.com / Customer@123");
        }
    }

    private void seedBooks() {
        if (bookRepository.count() > 0) return;

        bookRepository.save(Book.builder().title("The Silent Observatory").author("Amara Voss")
                .isbn("9781234560001").genre("Science Fiction")
                .description("A lone astronomer uncovers a signal that rewrites the rules of time.")
                .price(new BigDecimal("18.99")).stockQuantity(42).coverImageUrl("").build());

        bookRepository.save(Book.builder().title("Gilded Streets").author("Marcus Delaney")
                .isbn("9781234560002").genre("Historical Fiction")
                .description("A tale of ambition and secrets in a city built on gold.")
                .price(new BigDecimal("15.50")).stockQuantity(30).coverImageUrl("").build());

        bookRepository.save(Book.builder().title("The Violet Cipher").author("Elena Marchetti")
                .isbn("9781234560003").genre("Mystery")
                .description("A codebreaker races to stop a conspiracy hidden in plain sight.")
                .price(new BigDecimal("21.00")).stockQuantity(25).coverImageUrl("").build());

        bookRepository.save(Book.builder().title("Wildwood Hours").author("Corinne Ashby")
                .isbn("9781234560004").genre("Literary Fiction")
                .description("Three generations of women bound by one ancient forest.")
                .price(new BigDecimal("17.25")).stockQuantity(18).coverImageUrl("").build());

        bookRepository.save(Book.builder().title("Foundations of Algorithms").author("Rahul Nair")
                .isbn("9781234560005").genre("Technology")
                .description("A clear, practical guide to algorithmic thinking.")
                .price(new BigDecimal("39.99")).stockQuantity(60).coverImageUrl("").build());

        bookRepository.save(Book.builder().title("Midnight in Marrakesh").author("Sofia Idrissi")
                .isbn("9781234560006").genre("Romance")
                .description("A whirlwind love story set against golden desert skies.")
                .price(new BigDecimal("14.75")).stockQuantity(33).coverImageUrl("").build());

        bookRepository.save(Book.builder().title("The Last Cartographer").author("Owen Whitfield")
                .isbn("9781234560007").genre("Adventure")
                .description("The final mapmaker of a dying empire embarks on one last journey.")
                .price(new BigDecimal("19.99")).stockQuantity(27).coverImageUrl("").build());

        bookRepository.save(Book.builder().title("Quiet Revolutions").author("Priya Chandran")
                .isbn("9781234560008").genre("Non-Fiction")
                .description("How small daily choices reshape history.")
                .price(new BigDecimal("22.50")).stockQuantity(20).coverImageUrl("").build());

        System.out.println("Seeded 8 sample books into the catalogue.");
    }
}
