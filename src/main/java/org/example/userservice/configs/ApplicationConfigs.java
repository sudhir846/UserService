package org.example.userservice.configs;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;

@Configuration
public class ApplicationConfigs {
//    @Bean
//    public BCryptPasswordEncoder getPasswordEncoder() {
//        return new BCryptPasswordEncoder();
//    }

//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
//
//        httpSecurity.csrf(csrf -> csrf.disable());
//        httpSecurity.cors(cors -> cors.disable());
//
//         ///This will permit only the api whose endpoints
//         ///are prefixed with /signup and /login and all others
//         ///will be protected by the authentication mechanism.
//
////        httpSecurity.authorizeHttpRequests(authorize -> authorize
////                        .requestMatchers("/signup").permitAll()
////                        .requestMatchers("/login").permitAll()
////                        .anyRequest().authenticated()
////
////                );
//
//        httpSecurity.authorizeHttpRequests(authorize -> authorize
//                .anyRequest()
//                .permitAll());
//
//        return httpSecurity.build();
//    }

//    @Bean
//    public SecretKey generateSecretKey() {
//        MacAlgorithm macAlgorithm = Jwts.SIG.HS256;
//        SecretKey secretKey = macAlgorithm.key().build();
//        return secretKey;
//    }

}
