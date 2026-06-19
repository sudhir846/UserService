package org.example.userservice.services;

import org.example.userservice.models.Token;
import org.example.userservice.models.User;
import org.example.userservice.repositories.UserRepo;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private UserRepo userRepo;

    public UserServiceImpl(UserRepo userRepo, BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.userRepo = userRepo;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    @Override
    public User signUp(String name, String email, String password) {

        //Check if user already exists or not
        Optional<User> optionalUser = userRepo.findByEmail(email);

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

        return userRepo.save(user);
    }

    @Override
    public Token login(String email, String password) {
        return null;
    }

    @Override
    public User validateToken(String tokenValue) {
        return null;
    }
}
