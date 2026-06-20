package org.example.userservice.services;

import org.apache.commons.lang3.RandomStringUtils;
import org.example.userservice.exceptions.PasswordMismatchException;
import org.example.userservice.exceptions.InvalidTokenException;
import org.example.userservice.models.Token;
import org.example.userservice.models.User;
import org.example.userservice.repositories.TokenRepository;
import org.example.userservice.repositories.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private BCryptPasswordEncoder bCryptPasswordEncoder;
    private UserRepository userRepository;
    private TokenRepository tokenRepository;

    public UserServiceImpl(UserRepository userRepository,
                           BCryptPasswordEncoder bCryptPasswordEncoder,
                           TokenRepository tokenRepository) {
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.tokenRepository = tokenRepository;
    }

    @Override
    public User signUp(String name, String email, String password) {

        //Check if user already exists or not
        Optional<User> optionalUser = userRepository.findByEmail(email);

        // If user already exists
        if(optionalUser.isPresent()) {
            // redirect to login page
            return null;
        }

        // If user doesn't exist
        User user = new User();
        user.setName(name);
        user.setEmail(email);

        // Use Bcrypt password encoder
        user.setPassword(bCryptPasswordEncoder.encode(password));

        return userRepository.save(user);
    }

    @Override
    public Token login(String email, String password) throws PasswordMismatchException {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if(optionalUser.isEmpty()) {
            //User not found with the provided email, redirect to the login page.
            return null;
        }

        User user = optionalUser.get();

        if(!bCryptPasswordEncoder.matches(password, user.getPassword())) {
            throw new PasswordMismatchException("Incorrect Password");
        }

        Token token = new Token();

        token.setUser(user);

        // Generate random string of 128 characters.
        token.setTokenValue(RandomStringUtils.randomAlphanumeric(128));

        // Set expiry date to 20 days from now.
        token.setExpiryAt(Date.valueOf(LocalDate.now().plusDays(20)));

        return tokenRepository.save(token);
    }

    @Override
    public User validateToken(String tokenValue) throws InvalidTokenException {

        Optional<Token> optionalToken = tokenRepository.findByTokenValueAndExpiryAtGreaterThan(tokenValue, new java.util.Date());

        if(optionalToken.isEmpty()) {
            // Token is expired or invalid.
            throw new InvalidTokenException("Token is not valid.");
        }

        Token token = optionalToken.get();

        return token.getUser();
    }
}
