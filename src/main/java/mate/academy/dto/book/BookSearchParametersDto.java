package mate.academy.dto.book;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookSearchParametersDto(
         @Size(max = 100) String titlePart,
         @Size(max = 100) String author,
         @Pattern(regexp = "^[0-9]{13}$") String isbn) {
}
