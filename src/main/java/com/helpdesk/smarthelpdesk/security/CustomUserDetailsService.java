package com.helpdesk.smarthelpdesk.security;

import com.helpdesk.smarthelpdesk.entity.User;
import com.helpdesk.smarthelpdesk.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public CustomUserDetails loadUserByUsername(String email){
        if(email == null || email.isBlank()) throw new UsernameNotFoundException("Please enter valid email");
        Optional<User> userOptional = userRepository.findUserByEmail(email);
        if(userOptional.isPresent()){
            User user = userOptional.get();
            return new CustomUserDetails(user);
        }
        else throw new UsernameNotFoundException("User not found");
    }
}
