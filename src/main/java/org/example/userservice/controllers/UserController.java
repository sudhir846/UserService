package org.example.userservice.controllers;

import org.example.userservice.dtos.LoginRequestDto;
import org.example.userservice.dtos.SignUpRequestDto;
import org.example.userservice.dtos.TokenDto;
import org.example.userservice.dtos.UserDto;
import org.example.userservice.exceptions.PasswordMismatchException;
import org.example.userservice.exceptions.InvalidTokenException;
import org.example.userservice.models.Token;
import org.example.userservice.models.User;
import org.example.userservice.services.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;

    }

    @PostMapping("/signup")
    public UserDto signUp(@RequestBody SignUpRequestDto requestDto) {
        User user = userService.signUp(requestDto.getName(),
                requestDto.getEmail(),
                requestDto.getPassword());

        return UserDto.from(user);
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequestDto requestDto) throws PasswordMismatchException {

        return userService.login(requestDto.getEmail(), requestDto.getPassword());
    }

    @GetMapping("/validate/{tokenValue}")
    public UserDto validateToken(@PathVariable("tokenValue") String tokenValue) throws InvalidTokenException {

        System.out.println("Validating token!");

        User user = userService.validateToken(tokenValue);

        return UserDto.from(user);
    }

//    public logOut() {
//
//    }

}
