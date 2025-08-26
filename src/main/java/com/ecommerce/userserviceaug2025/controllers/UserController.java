package com.ecommerce.userserviceaug2025.controllers;


import com.ecommerce.userserviceaug2025.dtos.LoginRequestDto;
import com.ecommerce.userserviceaug2025.dtos.LogoutRequestDto;
import com.ecommerce.userserviceaug2025.dtos.SignUpRequestDto;
import com.ecommerce.userserviceaug2025.dtos.UserDto;
import com.ecommerce.userserviceaug2025.models.Token;
import com.ecommerce.userserviceaug2025.models.User;
import com.ecommerce.userserviceaug2025.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private UserService userService;

    UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/signup")
    public UserDto signup(@RequestBody SignUpRequestDto requestDto) {
        User user = userService.signup(
                requestDto.getEmail(),
                requestDto.getName(),
                requestDto.getPassword()
        );
        return UserDto.from(user);
    }

    @PostMapping("/login")
    public Token login(@RequestBody LoginRequestDto requstDto){
        Token token = userService.login(
                requstDto.getEmail(),
                requstDto.getPassword()
        );
        return token;
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody LogoutRequestDto requstDto){
        userService.logout(requstDto.getToken());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/validate/{token}")
    public UserDto validateToken(@PathVariable String token){
        User user = userService.validateToken(token);
        return UserDto.from(user);
    }


    @GetMapping("/users/{id}")
    public UserDto getUserById(@PathVariable Long id){
        return null;
    }
}
