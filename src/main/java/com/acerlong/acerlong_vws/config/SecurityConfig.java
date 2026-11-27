package com.acerlong.acerlong_vws.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Seguridad: login por formulario, sesion en servidor, CSRF activo y acceso por rol (RF023, RNF004, RNF005).
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/img/**", "/favicon.ico", "/login", "/error",
                                "/actuator/health").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/maestros/**").hasAnyRole("ADMIN", "JEFE")
                        .requestMatchers("/recepciones/**").hasAnyRole("RECEPCIONISTA", "JEFE", "ADMIN")
                        .requestMatchers("/ubicaciones/**").hasAnyRole("OPERADOR", "RECEPCIONISTA", "JEFE", "ADMIN")
                        .requestMatchers("/pedidos/**", "/despachos/**").hasAnyRole("DESPACHO", "JEFE", "ADMIN")
                        .requestMatchers("/picking/**").hasAnyRole("OPERADOR", "DESPACHO", "JEFE", "ADMIN")
                        .requestMatchers("/conteos/**").hasAnyRole("CONTROLLER", "OPERADOR", "JEFE", "ADMIN")
                        .requestMatchers("/reportes/**").hasAnyRole("CONTROLLER", "JEFE", "ADMIN")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/panel", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                .exceptionHandling(ex -> ex.accessDeniedPage("/acceso-denegado"));
        return http.build();
    }
}
