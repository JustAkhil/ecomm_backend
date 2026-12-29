package com.ecommerce.sb_ecomm.utils;

import com.ecommerce.sb_ecomm.Models.User;
import com.ecommerce.sb_ecomm.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class AuthUtil {

    private final UserRepository userRepository;

    public String loggedInEmail() {
        Authentication authentication = SecurityContextHolder.getContext().
                getAuthentication();
        User user = userRepository.findByUserName(authentication.getName())
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found with username: " + authentication.getName()));
        return user.getEmail();
    }

    public Long loggedInUserId() {
        Authentication authentication = SecurityContextHolder.getContext()
                .getAuthentication();
        User user = userRepository.findByUserName(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + authentication.getName()));
        return user.getUserId();
    }

    public User loggedInUser() {
        Authentication authentication = SecurityContextHolder.getContext()
                .getAuthentication();
        return userRepository.findByUserName(authentication.getName())
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found with username: " + authentication.getName()));
    }
}
