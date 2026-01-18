package Authentication.Authentication.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailDetails {

    @NotBlank
    @Email
    private String recipient;

    @Size(max = 2000)
    private String messageBody;

    @NotBlank
    @Size(max = 150)
    private String subject;
}
