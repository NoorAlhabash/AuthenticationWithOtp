package Authentication.Authentication.service;

import Authentication.Authentication.dto.EmailDetails;
import Authentication.Authentication.dto.OtpRequest;
import Authentication.Authentication.dto.OtpValidationRequest;
import Authentication.Authentication.dto.Response;
import Authentication.Authentication.entity.Otp;
import Authentication.Authentication.entity.User;
import Authentication.Authentication.repository.OtpRepository;
import Authentication.Authentication.repository.UserRepository;
import Authentication.Authentication.utils.AppUtils;
import Authentication.Authentication.utils.OtpUtil;
import Authentication.Authentication.utils.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@AllArgsConstructor
@Slf4j
@Service
public class OtpServiceImpl implements OtpService{
        private final AppUtils appUtils;
        private final UserRepository userRepository;
        private final OtpRepository otpRepository;
        private final EmailServiceImpl emailServiceImpl;
        private final JwtUtil jwtUtil;
        private final OtpUtil otpUtil;


        @Transactional
        public Response sendOtp(OtpRequest otpRequest, String otpType) {
            //check if he has an otp on our system
            //generate the otp
            //save the otp
            //sent the otp
            if (otpRequest.getUserId() == null) {
                return Response.builder()
                        .statusCode(HttpStatus.BAD_REQUEST.value())
                        .responseMessage("User ID must not be null")
                        .build();
            }

            Otp existingOtp = otpRepository.findTopByUserIdOrderByIdDesc(otpRequest.getUserId())
                    .orElse(null);

            if (existingOtp != null &&!existingOtp.getExpiresAt().isBefore(LocalDateTime.now())) {
                return Response.builder()
                        .statusCode(HttpStatus.CONFLICT.value())
                        .responseMessage("You already have an active OTP. Please use it.")
                        .build();
            }

            String newOtp = appUtils.generateOtp();
            String otp = appUtils.hashOtp(newOtp);
            User user = userRepository.findById(otpRequest.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));


                otpRepository.save(Otp.builder()
                        .theOtp(otp)
                        .createdAt(LocalDateTime.now())
                        .expiresAt(LocalDateTime.now().plusMinutes(5))
                        .failedAttempt(0)
                        .changedFlag(false)
                        .otpType(otpType)
                        .user(user)
                        .build());

            emailServiceImpl.sendEmail(EmailDetails.builder()
                    .subject("DO NOT DISCLOSE!!")
                    .recipient(otpRequest.getUserEmail())
                    .messageBody("This organization has sent you an otp. this otp expires in 5 minutes. " + newOtp)
                    .build());

            return Response.builder()
                    .statusCode(HttpStatus.OK.value())
                    .responseMessage("SUCCESS")
                    .build();
        }

        /**
         * ascertain that the user actually sent an otp
         * ascertain the otp has not expired
         * ascertain the otp is correct
         */
        public Response validateOtp(OtpValidationRequest otpValidationRequest) {

            Response response = otpUtil.validateOtp(otpValidationRequest);

            if(otpUtil.verified){
                String token = jwtUtil.generateToken(otpValidationRequest.getUserId());
                return Response.builder().jwtToken(token).build();
            }

            return response;
        }

        @Override
        public Response validateOtpWithoutToken(OtpValidationRequest otpValidationRequest) {
            return otpUtil.validateOtp(otpValidationRequest);
        }
}
