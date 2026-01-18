package Authentication.Authentication.service;

import Authentication.Authentication.dto.LoginRequest;
import Authentication.Authentication.dto.Response;
import Authentication.Authentication.dto.UserInfo;

public interface UserService {
    Response login(LoginRequest request);
    Response verifyEmail(UserInfo userInfo);
}
