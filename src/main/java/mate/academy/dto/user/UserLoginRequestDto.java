package mate.academy.dto.user;

import jakarta.validation.constraints.NotBlank;
import mate.academy.validation.email.Email;
import mate.academy.validation.password.Password;

public record UserLoginRequestDto(
        @NotBlank
        @Email
        String email,
        @NotBlank
        @Password
        String password) {
}
