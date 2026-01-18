package Authentication.Authentication.utils;

import Authentication.Authentication.dto.OtpResponse;
import Authentication.Authentication.dto.OtpValidationRequest;
import Authentication.Authentication.dto.Response;
import Authentication.Authentication.entity.Otp;
import Authentication.Authentication.repository.OtpRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class OtpUtil {
    public boolean verified=false;
    private final OtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;


    public OtpUtil(OtpRepository otpRepository, PasswordEncoder passwordEncoder) {
        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Response validateOtp(OtpValidationRequest otpValidationRequest) {
        Otp otp = otpRepository.findTopByUserIdOrderByIdDesc(otpValidationRequest.getUserId()).orElse(null);;

        if (otp == null) {
            return Response.builder()
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .responseMessage("You have not sent an otp")
                    .build();
        }

        if(otp.getFailedAttempt()==4 || Boolean.TRUE.equals(otp.getChangedFlag())){
            return Response.builder()
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .responseMessage("Request a new otp")
                    .build();
        }

        if(otp.getExpiresAt().isBefore((LocalDateTime.now()))){
            otp.setChangedFlag(true);
            otpRepository.save(otp);
            return  Response.builder()
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .responseMessage("Expired otp")
                    .build();
        }
        if (!passwordEncoder.matches(otpValidationRequest.getOtp(), otp.getTheOtp())){
            otp.setFailedAttempt(otp.getFailedAttempt()+1);
            if(otp.getFailedAttempt()>=4){
                otp.setChangedFlag(true);
            }
            otpRepository.save(otp);
            return  Response.builder()
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .responseMessage("Invalid otp")
                    .build();
        }

        else {
            verified=true;
            otp.setChangedFlag(true);
            return Response.builder()
                    .statusCode(HttpStatus.OK.value())
                    .responseMessage("SUCCESS")
                    .otpResponse(OtpResponse.builder().isOtpValid(true).build())
                    .build();
        }
    }
}
