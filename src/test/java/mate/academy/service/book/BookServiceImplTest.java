package mate.academy.service.book;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import mate.academy.dto.book.BookDto;
import mate.academy.dto.book.BookDtoWithoutCategoryIds;
import mate.academy.dto.book.BookSearchParametersDto;
import mate.academy.dto.book.CreateBookRequestDto;
import mate.academy.exception.EntityNotFoundException;
import mate.academy.mapper.BookMapper;
import mate.academy.model.Book;
import mate.academy.repository.book.BookRepository;
import mate.academy.repository.book.BookSpecificationBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookSpecificationBuilder bookSpecificationBuilder;

    @Mock
    private BookMapper bookMapper;

    @InjectMocks
    private BookServiceImpl bookService;

    @Test
    @DisplayName("Save book with valid request dto returns BookDto")
    void save_validRequestDto_returnsBookDto() {
        CreateBookRequestDto requestDto = new CreateBookRequestDto()
                .setTitle("Clean Code")
                .setAuthor("Robert C. Martin")
                .setIsbn("9780132350894")
                .setPrice(new BigDecimal("49.99"))
                .setDescription("Agile software craftsmanship")
                .setCoverImage("https://example.com/1.jpg")
                .setCategoryIds(Set.of(1L));

        Book bookEntity = new Book();
        bookEntity.setTitle(requestDto.getTitle());

        Book savedBook = new Book();
        savedBook.setId(1L);
        savedBook.setTitle(requestDto.getTitle());

        BookDto expected = new BookDto();
        expected.setId(1L);
        expected.setTitle("Clean Code");

        when(bookMapper.toModel(requestDto)).thenReturn(bookEntity);
        when(bookRepository.save(bookEntity)).thenReturn(savedBook);
        when(bookMapper.toDto(savedBook)).thenReturn(expected);

        BookDto actual = bookService.save(requestDto);

        assertAll("bookDto",
                () -> assertEquals(expected.getId(), actual.getId()),
                () -> assertEquals(expected.getTitle(), actual.getTitle())
        );
        verify(bookMapper).toModel(requestDto);
        verify(bookRepository).save(bookEntity);
        verify(bookMapper).toDto(savedBook);
        verifyNoMoreInteractions(bookRepository, bookMapper);
    }

    @Test
    @DisplayName("Find book by existing id returns BookDto")
    void findById_existingId_returnsBookDto() {
        Long id = 1L;
        Book book = new Book();
        book.setId(id);
        book.setTitle("Clean Code");

        BookDto expected = new BookDto();
        expected.setId(id);
        expected.setTitle("Clean Code");

        when(bookRepository.findById(id)).thenReturn(Optional.of(book));
        when(bookMapper.toDto(book)).thenReturn(expected);

        BookDto actual = bookService.findById(id);

        assertAll("bookDto",
                () -> assertEquals(expected.getId(), actual.getId()),
                () -> assertEquals(expected.getTitle(), actual.getTitle())
        );
        verify(bookRepository).findById(id);
        verify(bookMapper).toDto(book);
        verifyNoMoreInteractions(bookRepository, bookMapper, bookSpecificationBuilder);
    }

    @Test
    @DisplayName("Find book by non-existing id throws EntityNotFoundException")
    void findById_nonExistingId_throwsEntityNotFoundException() {
        Long id = 99L;
        when(bookRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> bookService.findById(id));

        verify(bookRepository).findById(id);
        verifyNoMoreInteractions(bookRepository, bookMapper);
    }

    @Test
    @DisplayName("Get books by category id returns mapped page")
    void getBooksByCategoryId_existingCategoryId_returnsPage() {
        Long categoryId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        Book book = new Book();
        book.setId(1L);
        Page<Book> bookPage = new PageImpl<>(List.of(book), pageable, 1);

        BookDtoWithoutCategoryIds dto = new BookDtoWithoutCategoryIds(
                1L,
                "Clean Code",
                "Robert C. Martin",
                "9780132350894",
                new BigDecimal("49.99"),
                "Agile software craftsmanship",
                "https://example.com/1.jpg"
        );

        when(bookRepository.findAllByCategoryId(categoryId, pageable)).thenReturn(bookPage);
        when(bookMapper.toDtoWithoutCategories(book)).thenReturn(dto);

        Page<BookDtoWithoutCategoryIds> actual = bookService.getBooksByCategoryId(categoryId, pageable);

        assertAll("page",
                () -> assertEquals(1, actual.getTotalElements()),
                () -> assertEquals(1L, actual.getContent().get(0).id())
        );
        verify(bookRepository).findAllByCategoryId(categoryId, pageable);
        verify(bookMapper).toDtoWithoutCategories(book);
        verifyNoMoreInteractions(bookRepository, bookMapper);
    }

    @Test
    @DisplayName("Delete book by id delegates to repository")
    void deleteById_existingId_deletesBook() {
        Long id = 1L;

        bookService.deleteById(id);

        verify(bookRepository).deleteById(id);
        verifyNoMoreInteractions(bookRepository, bookMapper, bookSpecificationBuilder);
    }

    @Test
    @DisplayName("Delete book by non-existing id propagates repository exception")
    void deleteById_nonExistingId_throwsException() {
        Long id = 99L;
        doThrow(new EntityNotFoundException("Can not find book by id: " + id))
                .when(bookRepository)
                .deleteById(id);

        assertThrows(EntityNotFoundException.class, () -> bookService.deleteById(id));

        verify(bookRepository).deleteById(id);
        verifyNoMoreInteractions(bookRepository, bookMapper, bookSpecificationBuilder);
    }

    @Test
    @DisplayName("Update existing book returns updated BookDto")
    void update_existingId_returnsUpdatedBookDto() {
        Long id = 1L;
        CreateBookRequestDto requestDto = new CreateBookRequestDto()
                .setTitle("Clean Architecture")
                .setAuthor("Robert C. Martin")
                .setIsbn("9780134494166")
                .setPrice(new BigDecimal("54.99"))
                .setDescription("Software structure and design")
                .setCoverImage("https://example.com/2.jpg")
                .setCategoryIds(Set.of(1L));

        Book existingBook = new Book();
        existingBook.setId(id);
        existingBook.setTitle("Clean Code");

        Book savedBook = new Book();
        savedBook.setId(id);
        savedBook.setTitle(requestDto.getTitle());

        BookDto expected = new BookDto();
        expected.setId(id);
        expected.setTitle(requestDto.getTitle());

        when(bookRepository.findById(id)).thenReturn(Optional.of(existingBook));
        when(bookRepository.save(existingBook)).thenReturn(savedBook);
        when(bookMapper.toDto(savedBook)).thenReturn(expected);

        BookDto actual = bookService.update(id, requestDto);

        assertAll("updatedBookDto",
                () -> assertEquals(expected.getId(), actual.getId()),
                () -> assertEquals(expected.getTitle(), actual.getTitle())
        );
        verify(bookRepository).findById(id);
        verify(bookMapper).updateBookFromDto(requestDto, existingBook);
        verify(bookRepository).save(existingBook);
        verify(bookMapper).toDto(savedBook);
        verifyNoMoreInteractions(bookRepository, bookMapper, bookSpecificationBuilder);
    }

    @Test
    @DisplayName("Update non-existing book throws EntityNotFoundException")
    void update_nonExistingId_throwsEntityNotFoundException() {
        Long id = 99L;
        CreateBookRequestDto requestDto = new CreateBookRequestDto()
                .setTitle("Clean Architecture");

        when(bookRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> bookService.update(id, requestDto));

        verify(bookRepository).findById(id);
        verifyNoMoreInteractions(bookRepository, bookMapper, bookSpecificationBuilder);
    }

    @Test
    @DisplayName("Search books with parameters returns mapped page")
    void search_validParameters_returnsPage() {
        BookSearchParametersDto params = new BookSearchParametersDto(
                "Effective",
                "Bloch",
                "9780134685991"
        );
        Pageable pageable = PageRequest.of(0, 10);
        Specification<Book> specification = (root, query, criteriaBuilder) -> null;

        Book book = new Book();
        book.setId(2L);
        Page<Book> bookPage = new PageImpl<>(List.of(book), pageable, 1);

        BookDto expectedDto = new BookDto();
        expectedDto.setId(2L);
        expectedDto.setTitle("Effective Java");

        when(bookSpecificationBuilder.build(params)).thenReturn(specification);
        when(bookRepository.findAll(specification, pageable)).thenReturn(bookPage);
        when(bookMapper.toDto(book)).thenReturn(expectedDto);

        Page<BookDto> actual = bookService.search(params, pageable);

        assertAll("searchPage",
                () -> assertEquals(1, actual.getTotalElements()),
                () -> assertEquals(2L, actual.getContent().get(0).getId())
        );
        verify(bookSpecificationBuilder).build(params);
        verify(bookRepository).findAll(specification, pageable);
        verify(bookMapper).toDto(book);
        verifyNoMoreInteractions(bookRepository, bookMapper, bookSpecificationBuilder);
    }
}