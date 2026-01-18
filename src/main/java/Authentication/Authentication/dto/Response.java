package Authentication.Authentication.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Response {
    private int statusCode;

    @NotBlank
    @Size(max = 200)
    private String responseMessage;

    @Valid
    private UserInfo userInfo;

    @Valid
    private OtpResponse otpResponse;

    private String jwtToken;
}
