package com.wattron.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityContext(context -> context.securityContextRepository(securityContextRepository()))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/", "/sobre", "/contato", "/catalogo/**", "/css/**", "/js/**", "/images/**",
                                "/favicon.svg", "/favicon.ico", "/favicon-16x16.png", "/favicon-32x32.png",
                                "/apple-touch-icon.png", "/cadastro", "/login", "/error").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMINISTRADOR")
                        .requestMatchers("/cliente/**", "/orcamentos/**").hasRole("CLIENTE")
                        .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login")
                        .successHandler((request, response, authentication) -> {
                            boolean administrador = authentication.getAuthorities().stream()
                                    .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMINISTRADOR"));
                            String destino = administrador ? "/admin" : "/cliente";
                            var cache = new HttpSessionRequestCache();
                            var saved = cache.getRequest(request, response);
                            if (saved != null) {
                                var savedUri = java.net.URI.create(saved.getRedirectUrl());
                                String path = savedUri.getPath();
                                boolean autorizado = administrador ? path.startsWith("/admin/") || "/admin".equals(path)
                                        : path.startsWith("/cliente/") || "/cliente".equals(path)
                                          || path.startsWith("/orcamentos/") || "/orcamentos".equals(path);
                                if (autorizado) destino = path + (savedUri.getRawQuery() == null ? "" : "?" + savedUri.getRawQuery());
                                cache.removeRequest(request, response);
                            }
                            response.sendRedirect(request.getContextPath() + destino);
                        })
                        .permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/"))
                .build();
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
