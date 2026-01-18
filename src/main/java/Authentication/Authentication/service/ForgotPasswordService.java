package Authentication.Authentication.service;

import Authentication.Authentication.dto.NewPasswordValidation;
import Authentication.Authentication.dto.Response;

public interface ForgotPasswordService {
    Response validateNewPassword(NewPasswordValidation newPasswordValidation);

}
