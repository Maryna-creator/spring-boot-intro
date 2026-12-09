package mate.academy.repository.book.spec;

import mate.academy.model.Book;
import mate.academy.repository.SpecificationProvider;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class AuthorSpecificationProvider implements SpecificationProvider<Book> {
    private static final String AUTHOR_ENTITY = "author";

    @Override
    public String getKey() {
        return AUTHOR_ENTITY;
    }

    public Specification<Book> getSpecification(String param) {
        return ((root, query, criteriaBuilder) -> criteriaBuilder
                .like(criteriaBuilder.lower(root.get(AUTHOR_ENTITY)),
                "%" + param.toLowerCase() + "%"));
    }
}
