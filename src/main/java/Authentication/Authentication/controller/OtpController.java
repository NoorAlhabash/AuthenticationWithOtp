package Authentication.Authentication.controller;

import Authentication.Authentication.dto.OtpValidationRequest;
import Authentication.Authentication.dto.Response;
import Authentication.Authentication.service.OtpService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/otp")
public class OtpController {
    private final OtpService otpService;

    public OtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    @PostMapping("/validateOtp")
    public Response validateOtp(@RequestBody OtpValidationRequest otpValidationRequest){
        return otpService.validateOtp(otpValidationRequest);
    }

    @PostMapping("/validateOtpWithoutToken")
    public Response validateOtpWithoutToken(@RequestBody OtpValidationRequest otpValidationRequest){
        return otpService.validateOtpWithoutToken(otpValidationRequest);
    }
}
