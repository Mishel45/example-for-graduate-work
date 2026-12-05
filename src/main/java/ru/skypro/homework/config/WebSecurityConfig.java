package ru.skypro.homework.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import ru.skypro.homework.dto.Role;

import javax.sql.DataSource;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * Конфигурация Spring Security: правила доступа к эндпоинтам, CORS и шифрование паролей.
 */

@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class WebSecurityConfig {

    private static final String[] AUTH_WHITELIST = {
            "/swagger-resources/**",
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/webjars/**",
            "/login",
            "/register"
    };

    private final DataSource dataSource;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf()
                .disable()
                .authorizeHttpRequests(
                        authorization ->
                                authorization
                                        .mvcMatchers(AUTH_WHITELIST)
                                        .permitAll()
                                        .mvcMatchers(HttpMethod.GET, "/ads", "/ads/image/**", "/users/image/**")
                                        .permitAll()
                                        .mvcMatchers(HttpMethod.POST, "/ads/**", "/comments/**")
                                        .hasAnyRole(Role.USER.name(), Role.ADMIN.name())
                                        .mvcMatchers(HttpMethod.PUT, "/ads/**", "/comments/**")
                                        .hasAnyRole(Role.USER.name(), Role.ADMIN.name())
                                        .mvcMatchers(HttpMethod.PATCH, "/ads/**", "/comments/**")
                                        .hasAnyRole(Role.USER.name(), Role.ADMIN.name())
                                        .mvcMatchers(HttpMethod.DELETE, "/ads/**", "/comments/**")
                                        .hasAnyRole(Role.USER.name(), Role.ADMIN.name())
                                        .mvcMatchers("/ads/**", "/users/**")
                                        .hasAnyRole(Role.USER.name(), Role.ADMIN.name())
                                        .anyRequest()
                                        .authenticated())
                .exceptionHandling(exceptions -> exceptions
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                response.setStatus(HttpStatus.FORBIDDEN.value()))
                        .authenticationEntryPoint((request, response, authException) ->
                                response.setStatus(HttpStatus.UNAUTHORIZED.value())))
                .cors()
                .and()
                .httpBasic(withDefaults());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
