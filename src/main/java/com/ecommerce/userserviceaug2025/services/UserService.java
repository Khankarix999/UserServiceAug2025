package com.ecommerce.userserviceaug2025.services;

import com.ecommerce.userserviceaug2025.exceptions.UserNotFoundException;
import com.ecommerce.userserviceaug2025.models.Token;
import com.ecommerce.userserviceaug2025.models.User;
import com.ecommerce.userserviceaug2025.repositories.TokenRepository;
import com.ecommerce.userserviceaug2025.repositories.UserRepository;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

@Service
public class UserService {
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    private UserRepository userRepository;
    private TokenRepository tokenRepository;

    UserService(BCryptPasswordEncoder bCryptPasswordEncoder,
                UserRepository userRepository,
                TokenRepository tokenRepository) {
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
    }

    public User signup(String email,
                       String name,
                       String password){

        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setHashedPassword(bCryptPasswordEncoder.encode(password));
        user.setEmailVerified(true);

        return userRepository.save(user);

    }

    public Token login(String email, String password){
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if(optionalUser.isEmpty()){
            throw new UserNotFoundException("User with email " + email + " not found");
        }

        User user = optionalUser.get();

        if(!bCryptPasswordEncoder.matches(password ,user.getHashedPassword())){
            // throw some exception ye baad me karege
            return null;
        }
        //Login successfull, generate token
        //Token token =
        Token token = generateToken(user);
        Token savedToken = tokenRepository.save(token);

        return savedToken;

    }

    private Token generateToken(User user){
        LocalDate currentDate = LocalDate.now();
        LocalDate thirtyDaysLater = currentDate.plusDays(30);

        Date expiryDate = Date.from(thirtyDaysLater.atStartOfDay(ZoneId.systemDefault()).toInstant());

        Token token = new Token();
        token.setExpiryAt(expiryDate);
        token.setValue(RandomStringUtils.randomAlphanumeric(128));
        token.setUser(user);
        return token;
    }

    public void  logout(String tokenValue){
        Optional<Token> optionalToken = tokenRepository.findByValueAndDeleted(tokenValue , false);
        if(optionalToken.isEmpty()){
            //throw new exception
            return;
        }
        Token token = optionalToken.get();
        token.setDeleted(true);
        tokenRepository.save(token);
    }

    public User validateToken(String token){
        Optional<Token> optionalToken = tokenRepository.findByValueAndDeletedAndExpiryAtGreaterThan(token , false,new Date());
        if(optionalToken.isEmpty()){
            //throw new exception
            return null;
        }

        return optionalToken.get().getUser();
    }
}
