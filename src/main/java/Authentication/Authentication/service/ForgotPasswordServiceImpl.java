package Authentication.Authentication.service;

import Authentication.Authentication.dto.NewPasswordValidation;
import Authentication.Authentication.dto.Response;
import Authentication.Authentication.entity.User;
import Authentication.Authentication.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class ForgotPasswordServiceImpl implements ForgotPasswordService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public ForgotPasswordServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Response validateNewPassword(NewPasswordValidation newPasswordValidation) {

        User user = userRepository.findByEmail(newPasswordValidation.getEmail());

        if(passwordEncoder.matches(newPasswordValidation.getNewPassword(),user.getPassword())){
            return Response.builder()
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .responseMessage("Invalid password")
                    .build();
        }

        if(!Objects.equals(newPasswordValidation.getNewPassword(), newPasswordValidation.getNewPasswordConformation())){
            return Response.builder()
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .responseMessage("Invalid password. Both fields must be the same.")
                    .build();
        }
        else {
            user.setPassword(passwordEncoder.encode(newPasswordValidation.getNewPassword()));
            userRepository.save(user);
            return Response.builder()
                    .statusCode(HttpStatus.OK.value())
                    .responseMessage("Password updated successfully.")
                    .build();
        }
    }
}
