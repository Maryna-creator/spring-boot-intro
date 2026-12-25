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

import mate.academy.config.CustomMySqlContainer;
import mate.academy.dto.book.BookDtoWithoutCategoryIds;
import mate.academy.dto.category.CategoryDto;
import mate.academy.dto.category.CreateCategoryRequestDto;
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
class CategoryControllerTest {

    static {
        CustomMySqlContainer.getInstance();
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Create a new category")
    @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
    @Sql(
            scripts = "classpath:database/books/categories/delete-category.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void createCategory_validRequestDto_returnsCreatedCategoryDto() throws Exception {
        CreateCategoryRequestDto requestDto = new CreateCategoryRequestDto()
                .setName("Programming")
                .setDescription("Books about software engineering");

        String jsonRequest = objectMapper.writeValueAsString(requestDto);

        MvcResult result = mockMvc.perform(post("/categories")
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andReturn();

        CategoryDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                CategoryDto.class
        );

        assertAll("actual",
                () -> assertNotNull(actual.getId()),
                () -> assertEquals(requestDto.getName(), actual.getName()),
                () -> assertEquals(requestDto.getDescription(), actual.getDescription())
        );
    }

    @Test
    @DisplayName("Return 403 when USER tries to create category")
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void createCategory_userRole_returnsForbidden() throws Exception {
        CreateCategoryRequestDto requestDto = new CreateCategoryRequestDto()
                .setName("Programming")
                .setDescription("Books about software engineering");

        String jsonRequest = objectMapper.writeValueAsString(requestDto);

        mockMvc.perform(post("/categories")
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Get all categories with pagination")
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Sql(
            scripts = "classpath:database/books/categories/add-default-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/books/categories/remove-all-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void getAll_validPageable_returnsCategoriesPage() throws Exception {
        MvcResult result = mockMvc.perform(get("/categories")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        List<CategoryDto> actual = objectMapper.readValue(
                root.get("content").toString(),
                new TypeReference<List<CategoryDto>>() {}
        );

        assertAll("actual",
                () -> assertEquals(3, actual.size()),
                () -> assertEquals("Programming", actual.get(0).getName()),
                () -> assertEquals("Books about software engineering", actual.get(0).getDescription())
        );
    }

    @Test
    @DisplayName("Get category by id")
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Sql(
            scripts = "classpath:database/books/categories/add-default-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/books/categories/remove-all-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void getCategoryById_existingId_returnsCategoryDto() throws Exception {
        Long categoryId = 1L;

        MvcResult result = mockMvc.perform(get("/categories/{id}", categoryId))
                .andExpect(status().isOk())
                .andReturn();

        CategoryDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                CategoryDto.class
        );

        assertAll("actual",
                () -> assertEquals(categoryId, actual.getId()),
                () -> assertEquals("Programming", actual.getName()),
                () -> assertEquals("Books about software engineering", actual.getDescription())
        );
    }

    @Test
    @DisplayName("Return 404 when category is not found")
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void getCategoryById_nonExistingId_returnsNotFound() throws Exception {
        mockMvc.perform(get("/categories/{id}", 999_999L))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Update category by id")
    @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
    @Sql(
            scripts = "classpath:database/books/categories/add-default-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/books/categories/remove-all-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void updateCategory_validRequestDto_returnsUpdatedCategoryDto() throws Exception {
        Long categoryId = 1L;
        CreateCategoryRequestDto requestDto = createUpdateCategoryRequestDto();
        String jsonRequest = objectMapper.writeValueAsString(requestDto);

        MvcResult result = mockMvc.perform(put("/categories/{id}", categoryId)
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        CategoryDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                CategoryDto.class
        );

        assertAll("actual",
                () -> assertEquals(categoryId, actual.getId()),
                () -> assertEquals(requestDto.getName(), actual.getName()),
                () -> assertEquals(requestDto.getDescription(), actual.getDescription())
        );
    }

    @Test
    @DisplayName("Return 403 when USER tries to update category")
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void updateCategory_userRole_returnsForbidden() throws Exception {
        Long categoryId = 1L;
        String jsonRequest = objectMapper.writeValueAsString(createUpdateCategoryRequestDto());

        mockMvc.perform(put("/categories/{id}", categoryId)
                        .content(jsonRequest)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Delete category by id")
    @WithMockUser(username = "admin@example.com", roles = {"ADMIN", "USER"})
    @Sql(
            scripts = "classpath:database/books/categories/add-default-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/books/categories/remove-all-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void deleteCategory_existingId_returnsNoContent() throws Exception {
        Long categoryId = 1L;

        mockMvc.perform(delete("/categories/{id}", categoryId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/categories/{id}", categoryId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Get books by category id with pagination")
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Sql(
            scripts = {
                    "classpath:database/books/categories/add-default-categories.sql",
                    "classpath:database/books/add-default-books.sql",
                    "classpath:database/books/categories/add-books-categories.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = {
                    "classpath:database/books/categories/remove-all-categories.sql",
                    "classpath:database/books/remove-all-books.sql"
            },
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void getBooksByCategoryId_existingCategoryId_returnsBooksPage() throws Exception {
        Long categoryId = 2L;

        MvcResult result = mockMvc.perform(get("/categories/{id}/books", categoryId)
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        List<BookDtoWithoutCategoryIds> actual = objectMapper.readValue(
                root.get("content").toString(),
                new TypeReference<List<BookDtoWithoutCategoryIds>>() {}
        );

        BookDtoWithoutCategoryIds book = actual.get(0);

        assertAll("book",
                () -> assertEquals(3L, book.id()),
                () -> assertEquals("Spring in Action", book.title()),
                () -> assertEquals("Craig Walls", book.author()),
                () -> assertEquals("9781617294945", book.isbn()),
                () -> assertEquals(0, new BigDecimal("44.99").compareTo(book.price()))
        );
    }

    private CreateCategoryRequestDto createUpdateCategoryRequestDto() {
        CreateCategoryRequestDto requestDto = new CreateCategoryRequestDto();
        requestDto.setName("Software Architecture");
        requestDto.setDescription("Updated category description");
        return requestDto;
    }
}