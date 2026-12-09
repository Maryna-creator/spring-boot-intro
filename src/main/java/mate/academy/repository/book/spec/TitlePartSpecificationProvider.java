package mate.academy.repository.book.spec;

import mate.academy.model.Book;
import mate.academy.repository.SpecificationProvider;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class TitlePartSpecificationProvider implements SpecificationProvider<Book> {
    private static final String TITLE_ENTITY = "title";

    @Override
    public String getKey() {
        return TITLE_ENTITY;
    }

    public Specification<Book> getSpecification(String param) {
        return ((root, query, criteriaBuilder) -> criteriaBuilder
                .like(criteriaBuilder.lower(root.get(TITLE_ENTITY)),
                "%" + param.toLowerCase() + "%"));
    }
}
