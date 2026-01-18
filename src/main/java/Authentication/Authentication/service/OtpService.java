package Authentication.Authentication.service;

import Authentication.Authentication.dto.OtpRequest;
import Authentication.Authentication.dto.OtpValidationRequest;
import Authentication.Authentication.dto.Response;

public interface OtpService {
    Response sendOtp(OtpRequest otpRequest, String otpType);
    Response validateOtp(OtpValidationRequest otpValidationRequest);
    Response validateOtpWithoutToken(OtpValidationRequest otpValidationRequest);
}
