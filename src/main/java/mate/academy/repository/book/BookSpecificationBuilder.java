package mate.academy.repository.book;

import lombok.RequiredArgsConstructor;
import mate.academy.dto.book.BookSearchParametersDto;
import mate.academy.model.Book;
import mate.academy.repository.SpecificationBuilder;
import mate.academy.repository.SpecificationProviderManager;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class BookSpecificationBuilder implements SpecificationBuilder<Book> {
    private static final String AUTHOR_ENTITY = "author";
    private static final String ISBN_ENTITY = "isbn";
    private static final String TITLE_ENTITY = "title";
    private final SpecificationProviderManager<Book> bookSpecificationProviderManager;

    @Override
    public Specification<Book> build(BookSearchParametersDto searchParameters) {
        Specification<Book> spec = Specification.where(null);
        if (searchParameters.author() != null && !searchParameters.author().isBlank()) {
            spec = spec.and(bookSpecificationProviderManager.getSpecificationProvider(AUTHOR_ENTITY)
                    .getSpecification(searchParameters.author()));
        }
        if (searchParameters.isbn() != null && !searchParameters.isbn().isBlank()) {
            spec = spec.and(bookSpecificationProviderManager.getSpecificationProvider(ISBN_ENTITY)
                    .getSpecification(searchParameters.isbn()));
        }
        if (searchParameters.titlePart() != null && !searchParameters.titlePart().isBlank()) {
            spec = spec.and(bookSpecificationProviderManager.getSpecificationProvider(TITLE_ENTITY)
                    .getSpecification(searchParameters.titlePart()));
        }
        return spec;
    }
}
