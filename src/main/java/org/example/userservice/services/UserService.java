package org.example.userservice.services;

import org.example.userservice.exceptions.PasswordMismatchException;
import org.example.userservice.exceptions.InvalidTokenException;
import org.example.userservice.models.Token;
import org.example.userservice.models.User;

public interface UserService {
    User signUp(String name, String email, String password);

    String login(String email, String password) throws PasswordMismatchException;

    User validateToken(String tokenValue) throws InvalidTokenException;
}
