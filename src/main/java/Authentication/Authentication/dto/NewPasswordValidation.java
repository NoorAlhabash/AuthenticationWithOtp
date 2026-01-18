package Authentication.Authentication.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewPasswordValidation {
    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 6, max = 16)
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^A-Za-z0-9\\u0600-\\u06FF])[^\\u0600-\\u06FF]{6,16}$\n",
            message = "Password must contain uppercase, lowercase, number, special character, and no Arabic letters"
    )
    private String newPassword;

    private String newPasswordConformation;
}
