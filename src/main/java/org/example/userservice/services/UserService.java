package org.example.userservice.services;

import org.example.userservice.models.Token;
import org.example.userservice.models.User;

public interface UserService {
    User signUp(String name, String email, String password);

    Token login(String email, String password);

    User validateToken(String tokenValue);
}
