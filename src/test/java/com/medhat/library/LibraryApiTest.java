package com.medhat.library;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:test-${random.uuid}")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class LibraryApiTest {
    @Autowired MockMvc mvc;

    @Test
    void listsSeededBooks() throws Exception {
        mvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    void searchesByAuthor() throws Exception {
        mvc.perform(get("/api/books").param("q", "okafor"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Patterns for Patient Programmers"));
    }

    @Test
    void createsBook() throws Exception {
        mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content("""
                {"isbn":"9780000000059","title":"Fog Over False Creek","author":"Lena Park","publishedYear":2024,"totalCopies":2}
                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/books/")))
                .andExpect(jsonPath("$.availableCopies").value(2));
    }

    @Test
    void rejectsInvalidBook() throws Exception {
        mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content("""
                {"isbn":"abc","title":"","author":"X","publishedYear":2024,"totalCopies":0}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("isbn")))
                .andExpect(jsonPath("$.detail", containsString("totalCopies")));
    }

    @Test
    void rejectsDuplicateIsbn() throws Exception {
        mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content("""
                {"isbn":"9780000000011","title":"Copy","author":"Someone","publishedYear":2020,"totalCopies":1}
                """))
                .andExpect(status().isConflict());
    }

    @Test
    void missingBookIs404() throws Exception {
        mvc.perform(get("/api/books/999")).andExpect(status().isNotFound());
    }

    @Test
    void borrowAndReturnUpdatesAvailability() throws Exception {
        // Book 3 has a single copy.
        mvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\":3,\"memberName\":\"Sam Rivera\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.book.availableCopies").value(0));

        mvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\":3,\"memberName\":\"Kai Chen\"}"))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/loans").param("active", "true")).andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(post("/api/loans/1/return"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnedOn", notNullValue()))
                .andExpect(jsonPath("$.book.availableCopies").value(1));

        mvc.perform(post("/api/loans/1/return")).andExpect(status().isConflict());
    }

    @Test
    void openApiDocsAreServed() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/loans']").exists());
    }
}
