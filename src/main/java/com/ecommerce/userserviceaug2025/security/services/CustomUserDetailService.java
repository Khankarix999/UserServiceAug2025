    package com.ecommerce.userserviceaug2025.security.services;

    import com.ecommerce.userserviceaug2025.models.User;
    import com.ecommerce.userserviceaug2025.repositories.UserRepository;
    import com.ecommerce.userserviceaug2025.security.models.CustomUserDetails;
    import org.springframework.security.core.userdetails.UserDetails;
    import org.springframework.security.core.userdetails.UserDetailsService;
    import org.springframework.security.core.userdetails.UsernameNotFoundException;
    import org.springframework.stereotype.Service;

    import java.util.Optional;

    @Service
    public class CustomUserDetailService implements UserDetailsService {

        private UserRepository userRepository;
        public CustomUserDetailService(UserRepository userRepository) {
            this.userRepository = userRepository;
        }
        @Override
        public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
            Optional<User> optionalUser = userRepository.findByEmail(username);
            if(optionalUser.isEmpty()) {
                throw new UsernameNotFoundException("user with email: " +username + "doesnt exist");
            }

            //CustomUserDetails customUserDetails = new CustomUserDetails(optionalUser.get());
            return new CustomUserDetails(optionalUser.get());
        }
    }
