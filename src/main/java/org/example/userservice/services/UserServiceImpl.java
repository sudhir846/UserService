package org.example.userservice.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;
import org.apache.commons.lang3.RandomStringUtils;
import org.example.userservice.exceptions.PasswordMismatchException;
import org.example.userservice.exceptions.InvalidTokenException;
import org.example.userservice.models.Token;
import org.example.userservice.models.User;
import org.example.userservice.repositories.TokenRepository;
import org.example.userservice.repositories.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private BCryptPasswordEncoder bCryptPasswordEncoder;
    private UserRepository userRepository;
    private TokenRepository tokenRepository;
    private SecretKey secretKey;

    public UserServiceImpl(UserRepository userRepository,
                           BCryptPasswordEncoder bCryptPasswordEncoder,
                           TokenRepository tokenRepository,
                           SecretKey secretKey) {
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.tokenRepository = tokenRepository;
        this.secretKey = secretKey;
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
    public String login(String email, String password) throws PasswordMismatchException {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if(optionalUser.isEmpty()) {
            //User isn't found with the provided email, redirect to the login page.
            return null;
        }

        User user = optionalUser.get();

        if(!bCryptPasswordEncoder.matches(password, user.getPassword())) {
            throw new PasswordMismatchException("Incorrect Password");
        }

        /* This is the manual way to generate the token
        Token token = new Token();
        token.setUser(user);
        // Generate random string of 128 characters.
        token.setTokenValue(RandomStringUtils.randomAlphanumeric(128));
        // Set expiry date to 20 days from now.
        token.setExpiryAt(Date.valueOf(LocalDate.now().plusDays(20)));
        return tokenRepository.save(token);
        */

        //// Generating JWT token using JJWT library.

        ////Let's not hardcode the payload, instead creating a payload from the userdetails.
         /*String payload = "{\n" +
                 "  \"userId\": 1,\n" +
                 "  \"email\": \"user@example.com\",\n" +
                 "  \"roles\": [STUDENT],\n" +
                 "  \"expiryAt\": \"2026-07-28T10:30:00Z\"\n" +
                 "}";
        */

        HashMap<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("email", user.getEmail());
        claims.put("roles", user.getRoles());

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, 20);
        Date expiryAt = calendar.getTime();

        claims.put("expiryAt", expiryAt);

          ////Payload is'nt there so we need to create the payload in other way.
//        byte[] bytePayload = payload.getBytes(StandardCharsets.UTF_8);
//        String token = Jwts.builder().content(bytePayload).compact();

        //// The secretKey bean ensures the same key is used for both login
        //// and verification (validateToken) of JWT tokens across the application.
//        MacAlgorithm macAlgorithm = Jwts.SIG.HS256;
//        SecretKey secretKey = macAlgorithm.key().build();

        String jwtToken = Jwts.builder().claims(claims).signWith(secretKey).compact();

        return jwtToken;
    }

    @Override
    public User validateToken(String tokenValue) throws InvalidTokenException {

//        Optional<Token> optionalToken = tokenRepository.findByTokenValueAndExpiryAtGreaterThan(tokenValue, new java.util.Date());
//        if(optionalToken.isEmpty()) {
//            // Token is expired or invalid.
//            throw new InvalidTokenException("Token is not valid.");
//        }
//        Token token = optionalToken.get();
//        return token.getUser();

        JwtParser jwtParser = Jwts.parser().verifyWith(secretKey).build();
        Claims claims = jwtParser.parseSignedClaims(tokenValue).getPayload();

        Long expiryAt = (Long) claims.get("expiryAt");
        Long currentTime = System.currentTimeMillis();

        if(expiryAt < currentTime) {
            // Token is Invalid
            throw new InvalidTokenException("Invalid Token.");
        }

        Long userId = claims.get("userId", Long.class);
        Optional<User> optionalUser = userRepository.findById(userId);

        return optionalUser.get();
    }
}
