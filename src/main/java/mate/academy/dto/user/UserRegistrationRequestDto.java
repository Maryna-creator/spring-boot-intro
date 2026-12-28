package mate.academy.dto.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;
import mate.academy.validation.FieldMatch;
import mate.academy.validation.email.Email;
import mate.academy.validation.password.Password;

@FieldMatch(
        field = "password",
        fieldMatch = "repeatPassword",
        message = "Passwords must match")
@Data
@Accessors(chain = true)
public class UserRegistrationRequestDto {
    @Email
    @NotBlank
    private String email;
    @Password
    @NotBlank
    private String password;
    @NotBlank
    private String repeatPassword;
    @NotBlank
    private String firstName;
    @NotBlank
    private String lastName;
    private String shippingAddress;
}
