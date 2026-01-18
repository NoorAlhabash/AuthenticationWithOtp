package Authentication.Authentication.controller;

import Authentication.Authentication.dto.LoginRequest;
import Authentication.Authentication.dto.Response;
import Authentication.Authentication.dto.UserInfo;
import Authentication.Authentication.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/auth")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService){
        this.userService=userService;
    }

    @PostMapping("/login")
    public Response loginUser(@RequestBody LoginRequest loginRequest ){
        return userService.login(loginRequest);
    }

    @PostMapping("/verifyMail")
    public Response verifyEmail(@RequestBody UserInfo userInfo){return userService.verifyEmail(userInfo);}
}
