package com.ecommerce.sb_ecomm.Controllers;

import com.ecommerce.sb_ecomm.Models.AppRole;
import com.ecommerce.sb_ecomm.Models.Role;
import com.ecommerce.sb_ecomm.Models.User;
import com.ecommerce.sb_ecomm.Repository.RoleRepository;
import com.ecommerce.sb_ecomm.Repository.UserRepository;
import com.ecommerce.sb_ecomm.payload.LoginRequest;
import com.ecommerce.sb_ecomm.payload.MessageResponse;
import com.ecommerce.sb_ecomm.payload.SignUpRequest;
import com.ecommerce.sb_ecomm.payload.UserInfoResponse;
import com.ecommerce.sb_ecomm.security.jwt.JwtUtils;
import com.ecommerce.sb_ecomm.security.service.UserDetailServiceImpl;
import com.ecommerce.sb_ecomm.security.service.UserDetailsImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @PostMapping("/signin")
    ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );
        } catch (AuthenticationException exception) {
            Map<String, Object> map = new HashMap<>();
            map.put("message", "Bad credentials");
            map.put("status", false);
            return new ResponseEntity<Object>(map, HttpStatus.UNAUTHORIZED);
        }
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String jwtToken = jwtUtils.generateTokenFromUserName(userDetails);
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .toList();
        UserInfoResponse userInfoResponse = new UserInfoResponse(
                userDetails.getId(),
                jwtToken,
                roles.reversed(),
                userDetails.getUsername()
        );
        return ResponseEntity.ok(userInfoResponse);
    }

    @PostMapping("/signup")
    private ResponseEntity<?> registerUser(@Valid @RequestBody SignUpRequest signUpRequest) {
        System.out.println("SIGNUP CONTROLLER REACHED");
        if (userRepository.existsByUserName(signUpRequest.getUsername())) {
            return ResponseEntity.
                    badRequest().
                    body(new MessageResponse("Error: Username is already taken!"));
        }
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity.
                    badRequest().
                    body(new MessageResponse("Error: Email is already taken!"));
        }
        User user = new User(
                signUpRequest.getUsername(),
                signUpRequest.getEmail(),
                passwordEncoder.encode(signUpRequest.getPassword())
                );
        Set<String> strRole = signUpRequest.getRoles();
        Set<Role> roles = new HashSet<>();
        if (strRole == null) {
            // if user not send the role we assign a default role user ;
            Role userRole = roleRepository.findByRoleName(AppRole.ROLE_USER)
                    .orElseThrow(() -> new RuntimeException("Error: Role is not found"));
            roles.add(userRole);
        } else {
            strRole.forEach(
                    role -> {
                        switch (role) {
                            case "admin":
                                Role adminRole = roleRepository.findByRoleName(AppRole.ROLE_ADMIN)
                                        .orElseThrow(() -> new RuntimeException("Error: Role is not found"));
                                roles.add(adminRole);
                                break;
                            case "seller":
                                Role sellerRole = roleRepository.findByRoleName(AppRole.ROLE_SELLER)
                                        .orElseThrow(() -> new RuntimeException("Error: Role is not found"));
                                roles.add(sellerRole);
                                break;
                            default:
                                Role userRole = roleRepository.findByRoleName(AppRole.ROLE_USER)
                                        .orElseThrow(() -> new RuntimeException("Error: Role is not found"));
                                roles.add(userRole);

                        }
                    }
            );
        }
        user.setRoles(roles);
        userRepository.save(user);
        return ResponseEntity.ok().
                body(new MessageResponse("User registered successfully"));
    }

    @GetMapping("/username")
    private String currentUserName(Authentication authentication){
        if(authentication!=null){
            return authentication.getName();
        }
        return "Null";
    }

    @GetMapping("/user")
    private ResponseEntity<?>getUserDetail(Authentication authentication,
                                            @RequestHeader ("Authorization") String authHeader
    ){
        UserDetailsImpl userDetail=(UserDetailsImpl) authentication.getPrincipal();
        List<String>roles=userDetail.getAuthorities()
                .stream()
                .map(item->item.getAuthority())
                .toList();
        String jwt=authHeader.substring(7);
        UserInfoResponse response=new UserInfoResponse(
                userDetail.getId(),
                jwt,
                roles,
                userDetail.getUsername()
        );
        return ResponseEntity.ok().body(response);
    }

    @PostMapping("/signout")
    private ResponseEntity<?> signOutUser(){
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(new MessageResponse("User signed out successfully!"));
    }
}
