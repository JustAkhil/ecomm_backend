package com.ecommerce.sb_ecomm.security.service;

import com.ecommerce.sb_ecomm.Models.User;
import com.ecommerce.sb_ecomm.Repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class UserDetailServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user=userRepository.findByUserName(username)
                .orElseThrow(()->
                        new UsernameNotFoundException("User Not Found with username: "+username));
        System.out.println("USERNAME: " + user.getUserName());
        System.out.println("DB PASSWORD: " + user.getPassword());
        System.out.println("PASSWORD LENGTH: " + user.getPassword().length());
        return UserDetailsImpl.build(user);
    }
}
