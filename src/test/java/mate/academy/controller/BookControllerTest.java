package mate.academy.controller;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import mate.academy.config.CustomMySqlContainer;
import mate.academy.dto.book.BookDto;
import mate.academy.dto.book.CreateBookRequestDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class BookControllerTest {

    static {
        CustomMySqlContainer.getInstance();
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @DisplayName("Get all books with pagination")
    @Sql(
            scripts = "classpath:database/books/add-default-books.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/books/remove-all-books.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void getAll_validPageable_returnsBooksPage() throws Exception {
        MvcResult result = mockMvc.perform(get("/books")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        List<BookDto> actual = objectMapper.readValue(
                root.get("content").toString(),
                new TypeReference<List<BookDto>>() {}
        );

        assertEquals(3, actual.size());
        assertEquals("Clean Code", actual.get(0).getTitle());
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @DisplayName("Get book by id")
    @Sql(
            scripts = "classpath:database/books/add-default-books.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/books/remove-all-books.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void getBookById_existingId_returnsBookDto() throws Exception {
        Long bookId = 1L;

        MvcResult result = mockMvc.perform(get("/books/{id}", bookId))
                .andExpect(status().isOk())
                .andReturn();

        BookDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                BookDto.class
        );

        assertAll("actual",
                () -> assertEquals(bookId, actual.getId()),
                () -> assertEquals("Clean Code", actual.getTitle()),
                () -> assertEquals("Robert C. Martin", actual.getAuthor()),
                () -> assertEquals("9780132350894", actual.getIsbn()),
                () -> assertEquals(0, new BigDecimal("49.99").compareTo(actual.getPrice()))
        );
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @DisplayName("Return 404 when book is not found")
    void getBookById_nonExistingId_returnsNotFound() throws Exception {
        mockMvc.perform(get("/books/{id}", 999_999L))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Search books by titlePart case-insensitively")
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Sql(
            scripts = "classpath:database/books/add-default-books.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/books/remove-all-books.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void search_byTitle_returnsMatchingBooksPage() throws Exception {
        MvcResult result = mockMvc.perform(get("/books/search")
                        .param("titlePart", "effective")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        List<BookDto> actual = objectMapper.readValue(
                root.get("content").toString(),
                new TypeReference<List<BookDto>>() {}
        );

        assertEquals("Effective Java", actual.get(0).getTitle());
    }

    @Test
    @DisplayName("Search books by author case-insensitively")
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Sql(
            scripts = "classpath:database/books/add-default-books.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/books/remove-all-books.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void search_byAuthor_returnsMatchingBooksPage() throws Exception {
        MvcResult result = mockMvc.perform(get("/books/search")
                        .param("author", "bloch")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        List<BookDto> actual = objectMapper.readValue(
                root.get("content").toString(),
                new TypeReference<List<BookDto>>() {}
        );

        assertEquals("Joshua Bloch", actual.get(0).getAuthor());
    }

    @Test
    @DisplayName("Search books by exact isbn")
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Sql(
            scripts = "classpath:database/books/add-default-books.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/books/remove-all-books.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void search_byIsbn_returnsMatchingBooksPage() throws Exception {
        MvcResult result = mockMvc.perform(get("/books/search")
                        .param("isbn", "9780132350894")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        List<BookDto> actual = objectMapper.readValue(
                root.get("content").toString(),
                new TypeReference<List<BookDto>>() {}
        );

        assertEquals("9780132350894", actual.get(0).getIsbn());
    }

    @Test
    @DisplayName("Create a new book")
    @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
    @Sql(
            scripts = "classpath:database/books/categories/add-default-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = {
                    "classpath:database/books/delete-book.sql",
                    "classpath:database/books/remove-all-books.sql",
                    "classpath:database/books/categories/remove-all-categories.sql"
            },
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void createBook_ValidRequestDto_Success() throws Exception {
        CreateBookRequestDto requestDto = new CreateBookRequestDto()
                .setTitle("Clean Code")
                .setAuthor("Robert C. Martin")
                .setIsbn("9780132350884")
                .setPrice(BigDecimal.valueOf(49.99))
                .setDescription("A handbook of agile software craftsmanship")
                .setCoverImage("https://example.com/covers/clean-code.jpg")
                .setCategoryIds(Set.of(1L));

        String jsonRequest = objectMapper.writeValueAsString(requestDto);

        MvcResult result = mockMvc.perform(post("/books")
                .content(jsonRequest)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andReturn();

        BookDto actual = objectMapper.readValue(result.getResponse()
                .getContentAsString(), BookDto.class);

        assertAll("actual",
                () -> assertNotNull(actual.getId()),
                () -> assertEquals(requestDto.getTitle(), actual.getTitle()),
                () -> assertEquals(requestDto.getAuthor(), actual.getAuthor()),
                () -> assertEquals(requestDto.getIsbn(), actual.getIsbn()),
                () -> assertEquals(0, requestDto.getPrice().compareTo(actual.getPrice())),
                () -> assertEquals(requestDto.getDescription(), actual.getDescription()),
                () -> assertEquals(requestDto.getCoverImage(), actual.getCoverImage())
        );
    }

    @Test
    @DisplayName("Delete book by id")
    @WithMockUser(username = "admin@example.com", roles = {"ADMIN", "USER"})
    @Sql(
            scripts = "classpath:database/books/add-default-books.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/books/remove-all-books.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void delete_existingId_returnsNoContent() throws Exception {
        Long bookId = 1L;

        mockMvc.perform(delete("/books/{id}", bookId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/books/{id}", bookId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Update book by id")
    @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
    @Sql(
            scripts = {
                    "classpath:database/books/categories/add-default-categories.sql",
                    "classpath:database/books/add-default-books.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = {
                    "classpath:database/books/delete-updated-book.sql",
                    "classpath:database/books/remove-all-books.sql",
                    "classpath:database/books/categories/remove-all-categories.sql"
            },
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void updateBook_validRequestDto_returnsUpdatedBookDto() throws Exception {
        Long bookId = 1L;
        CreateBookRequestDto requestDto = createUpdateRequestDto();

        String jsonRequest = objectMapper.writeValueAsString(requestDto);

        MvcResult result = mockMvc.perform(put("/books/{id}", bookId)
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        BookDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                BookDto.class
        );

        assertAll("actual",
                () -> assertEquals(bookId, actual.getId()),
                () -> assertEquals(requestDto.getTitle(), actual.getTitle()),
                () -> assertEquals(requestDto.getAuthor(), actual.getAuthor()),
                () -> assertEquals(requestDto.getIsbn(), actual.getIsbn()),
                () -> assertEquals(0, requestDto.getPrice().compareTo(actual.getPrice())),
                () -> assertEquals(requestDto.getDescription(), actual.getDescription()),
                () -> assertEquals(requestDto.getCoverImage(), actual.getCoverImage())
        );
    }

    @Test
    @DisplayName("Return 403 when USER tries to update book")
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Sql(
            scripts = {
                    "classpath:database/books/categories/add-default-categories.sql",
                    "classpath:database/books/add-default-books.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = {
                    "classpath:database/books/remove-all-books.sql",
                    "classpath:database/books/categories/remove-all-categories.sql"
            },
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void updateBook_userRole_returnsForbidden() throws Exception {
        Long bookId = 1L;
        CreateBookRequestDto requestDto = createUpdateRequestDto();

        String jsonRequest = objectMapper.writeValueAsString(requestDto);

        mockMvc.perform(put("/books/{id}", bookId)
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    private CreateBookRequestDto createUpdateRequestDto() {
        return new CreateBookRequestDto()
                .setTitle("Clean Code (2nd Edition)")
                .setAuthor("Robert C. Martin")
                .setIsbn("9780132350895")
                .setPrice(new BigDecimal("54.99"))
                .setDescription("Updated edition description")
                .setCoverImage("https://example.com/1-updated.jpg")
                .setCategoryIds(Set.of(1L));
    }
}