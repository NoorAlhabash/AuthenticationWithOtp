package Authentication.Authentication.controller;

import Authentication.Authentication.dto.NewPasswordValidation;
import Authentication.Authentication.dto.Response;
import Authentication.Authentication.service.ForgotPasswordService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1")
public class ForgotPasswordController {

    private final ForgotPasswordService forgotPasswordService;

    public ForgotPasswordController(ForgotPasswordService forgotPasswordService) {
        this.forgotPasswordService = forgotPasswordService;
    }

    @PostMapping("/forgotPassword")
    public Response passwordUpdate(@RequestBody NewPasswordValidation newPasswordValidation) {

        return forgotPasswordService.validateNewPassword(newPasswordValidation);
    }
}
