package Authentication.Authentication.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class AppUtils {
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AppUtils() {}

    private static final int OTP_MIN = 100000;
    private static final int OTP_BOUND = 900000;

    public  String generateOtp(){
        SecureRandom random = new SecureRandom();
        return String.valueOf(OTP_MIN + random.nextInt(OTP_BOUND));
    }

    public String hashOtp(String otp) {
        return
                passwordEncoder.encode(otp);
    }
}
