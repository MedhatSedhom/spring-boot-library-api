package com.medhat.library.common;

import com.medhat.library.book.Book;
import com.medhat.library.book.BookRepository;
import java.time.Clock;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    /** Made-up demo catalogue so the API is useful the moment it starts. */
    @Bean
    CommandLineRunner seed(BookRepository books) {
        return args -> {
            if (books.count() > 0) return;
            books.save(new Book("9780000000011", "Tides of the Salish Coast", "Ada Northwood", 2019, 3));
            books.save(new Book("9780000000028", "Patterns for Patient Programmers", "Ravi Okafor", 2021, 2));
            books.save(new Book("9780000000035", "The Lantern Keeper's Atlas", "Mira Delacroix", 2016, 1));
            books.save(new Book("9780000000042", "Rain City Algorithms", "Jonah Whitfield", 2023, 4));
        };
    }
}
