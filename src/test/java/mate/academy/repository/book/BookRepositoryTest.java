package mate.academy.repository.book;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import mate.academy.config.CustomMySqlContainer;
import mate.academy.model.Book;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BookRepositoryTest {

    static {
        CustomMySqlContainer.getInstance();
    }

    @Autowired
    private BookRepository bookRepository;

    @Test
    @DisplayName("Find books by category id with pagination")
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
    void findAllByCategoryId_existingCategoryId_returnsBooksPage() {
        Page<Book> page = bookRepository.findAllByCategoryId(1L,
                PageRequest.of(0, 10));
        List<Long> bookIds = page.getContent().stream()
                .map(Book::getId)
                .sorted()
                .toList();

        assertAll("booksPage",
                () -> assertEquals(2, page.getTotalElements()),
                () -> assertEquals(List.of(1L, 2L), bookIds)
        );
    }

    @Test
    @DisplayName("Return empty page when category has no books")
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
    void findAllByCategoryId_categoryWithoutBooks_returnsEmptyPage() {
        Page<Book> page = bookRepository.findAllByCategoryId(3L, PageRequest.of(0, 10));

        assertTrue(page.isEmpty());
    }
}