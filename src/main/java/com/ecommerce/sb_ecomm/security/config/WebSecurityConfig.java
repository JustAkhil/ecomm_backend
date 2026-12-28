package com.ecommerce.sb_ecomm.security.config;

import com.ecommerce.sb_ecomm.Models.AppRole;
import com.ecommerce.sb_ecomm.Models.Role;
import com.ecommerce.sb_ecomm.Repository.RoleRepository;
import com.ecommerce.sb_ecomm.security.jwt.AuthEntryPoint;
import com.ecommerce.sb_ecomm.security.jwt.AuthTokenFilter;
import com.ecommerce.sb_ecomm.security.service.UserDetailServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
//@EnableMethodSecurity
public class WebSecurityConfig {


    private final UserDetailServiceImpl userDetailService;
    private final AuthEntryPoint authEntryPoint;
    private final RoleRepository roleRepository;

    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter(){
        return new AuthTokenFilter();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider authenticationProvider=new
                DaoAuthenticationProvider(userDetailService);
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig){
        return authConfig.getAuthenticationManager();
    }
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http)throws Exception{
        http.csrf(csrf->csrf.disable())
                .exceptionHandling(exception->
                        exception.authenticationEntryPoint(authEntryPoint))
                .sessionManagement(
                        session->
                                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorizeRequest->
                authorizeRequest.requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/v3/api-docs/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/swagger-ui/**").permitAll()
                        .requestMatchers("/api/public/**").permitAll()
                        .requestMatchers("/api/admin/**").permitAll()
                        .requestMatchers("/api/test/**").permitAll()
                        .requestMatchers("/images/**").permitAll()
                        .anyRequest().authenticated()
        );
        http.authenticationProvider(authenticationProvider());
        http.addFilterBefore(authenticationJwtTokenFilter(),
                UsernamePasswordAuthenticationFilter.class);
        http.headers(header->
                header.frameOptions(frameOption->
                        frameOption.sameOrigin()));
        return http.build();
    }
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer(){
        return (web -> web.ignoring()
                .requestMatchers("/v2/api-docs",
                        "/webjar/**",
                        "/configuration/ui",
                        "/swagger-resources/**",
                        "/configuration/security",
                        "/swagger-ui.html"
                        ));
    }
    @Bean
    public CommandLineRunner initRoles() {
        return args -> {

            if (!roleRepository.findByRoleName(AppRole.ROLE_USER).isPresent()) {
                Role userRole = new Role();
                userRole.setRoleName(AppRole.ROLE_USER);
                roleRepository.save(userRole);
            }

            if (!roleRepository.findByRoleName(AppRole.ROLE_SELLER).isPresent()) {
                Role sellerRole = new Role();
                sellerRole.setRoleName(AppRole.ROLE_SELLER);
                roleRepository.save(sellerRole);
            }

            if (!roleRepository.findByRoleName(AppRole.ROLE_ADMIN).isPresent()) {
                Role adminRole = new Role();
                adminRole.setRoleName(AppRole.ROLE_ADMIN);
                roleRepository.save(adminRole);
            }
        };
    }
}
