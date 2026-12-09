package mate.academy.repository.book.spec;

import mate.academy.model.Book;
import mate.academy.repository.SpecificationProvider;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class IsbnSpecificationProvider implements SpecificationProvider<Book> {
    private static final String ISBN_ENTITY = "isbn";

    @Override
    public String getKey() {
        return ISBN_ENTITY;
    }

    public Specification<Book> getSpecification(String param) {
        return ((root, query, criteriaBuilder) -> root
                .get(ISBN_ENTITY).in(param));
    }
}
