package cz.cvut.fel.ear.sadovolePadusenko.config;

import cz.cvut.fel.ear.sadovolePadusenko.service.DatabaseUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Базовая конфигурация Spring Security, которая берет пользователей из вашей таблицы EAR_USER.
 */
@Configuration
@EnableMethodSecurity(prePostEnabled = true) // чтобы работал @PreAuthorize
public class SecurityConfig {

    /**
     * Бин PasswordEncoder - BCrypt.
     * Нужно, чтобы мы могли сравнить введённый пароль с хэшом в базе.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * DaoAuthenticationProvider - связка между вашим DatabaseUserDetailsService и BCryptPasswordEncoder.
     */
    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider(DatabaseUserDetailsService userDetailsService,
                                                               PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        // Указываем, что при аутентификации надо использовать наш сервис
        authProvider.setUserDetailsService(userDetailsService);
        // и что пароли у нас хранятся в BCrypt
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    /**
     * Основной SecurityFilterChain. Здесь определяем правила:
     * - какие запросы публичные,
     * - какие требуют аутентификации,
     * - используем Basic Auth или Form Login,
     * - настраиваем H2 если нужно и т.д.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   DaoAuthenticationProvider authProvider) throws Exception {
        http.authenticationProvider(authProvider);

        http.csrf(csrf -> csrf.disable());
        http.headers(headers -> headers.frameOptions(frame -> frame.disable()));

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/users").permitAll() // если хотим открытую регистрацию
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/public/register").permitAll()// <-- публичные эндпоинты
                .anyRequest().authenticated()
        );

        http.httpBasic(Customizer.withDefaults());
        return http.build();
    }}