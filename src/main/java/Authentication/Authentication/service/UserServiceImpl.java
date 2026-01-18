package Authentication.Authentication.service;

import Authentication.Authentication.dto.LoginRequest;
import Authentication.Authentication.dto.OtpRequest;
import Authentication.Authentication.dto.Response;
import Authentication.Authentication.dto.UserInfo;
import Authentication.Authentication.entity.User;
import Authentication.Authentication.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, OtpService otpService) {
            this.userRepository = userRepository;
            this.passwordEncoder = passwordEncoder;
            this.otpService = otpService;
        }

        @Override
        public Response login(LoginRequest request) {
            User user = userRepository.findByEmail(request.getEmail());

            if(user==null){
                return Response.builder()
                        .statusCode(HttpStatus.BAD_REQUEST.value())
                        .responseMessage("User not found in the database").build();
            }
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword()))
            {
                return Response.builder()
                        .statusCode(HttpStatus.BAD_REQUEST.value())
                        .responseMessage("Invalid password").build();
            }

            else {
                return otpService.sendOtp(OtpRequest.builder().userId(user.getId()).userEmail(user.getEmail()).build(),"Sign-in otp");
            }

        }

        @Override
        public Response verifyEmail(UserInfo userInfo) {
            User user= userRepository.findByEmail(userInfo.getEmail());
            if(user==null){
                return Response.builder()
                        .statusCode(HttpStatus.BAD_REQUEST.value())
                        .responseMessage("User not found in the database").build();
            }
            else {
                return otpService.sendOtp(OtpRequest.builder().userId(user.getId()).userEmail(user.getEmail()).build(),"FP otp");
            }
        }
}
