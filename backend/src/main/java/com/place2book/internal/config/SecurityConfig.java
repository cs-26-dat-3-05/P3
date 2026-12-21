package com.place2book.internal.config;

import java.io.IOException;
import java.util.Arrays;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.OncePerRequestFilter;

import com.azure.spring.cloud.autoconfigure.implementation.aad.security.AadWebApplicationHttpSecurityConfigurer;

/**
 * Access rules for the backend
 * Currently we have profiles for dev and prod
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String[] HEALTH = {
            "/actuator/health",
            "/actuator/health/**"
    };

    private static final String[] SWAGGER = {
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html"
    };

    private static final String[] API = {
            "/api/**"
    };

    private final String frontendUrl;

    public SecurityConfig(@Value("${app.frontend-url}") String frontendUrl) {
        this.frontendUrl = frontendUrl;
    }

    // Returns a plain HTTP response after logout instead of redirecting to Microsoft
    AadWebApplicationHttpSecurityConfigurer SecurityConfigurer = new AadWebApplicationHttpSecurityConfigurer() {
        @Override
        protected HttpStatusReturningLogoutSuccessHandler oidcLogoutSuccessHandler() {
            return new HttpStatusReturningLogoutSuccessHandler();
        }
    };

    /**
     * Development has no SSO, all endpoints are open and CSRF is disabled for the API
     */
    @Bean
    @Profile("dev")
    public SecurityFilterChain devSecurityFilterChain(HttpSecurity http) throws Exception {
        http.addFilterBefore(devUserFilter(), AnonymousAuthenticationFilter.class)
                .authorizeHttpRequests((requests) -> requests.anyRequest().permitAll())
                .csrf((csrf) -> csrf.ignoringRequestMatchers(API))
                .logout((logout) -> logout.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler()));
        return http.build();
    }

    /**
     * Logs every request in as a fake "Dev User" if nobody is logged in
     * which is only used in the dev environment
     */
    private static OncePerRequestFilter devUserFilter() {
        OidcIdToken token = OidcIdToken.withTokenValue("dev")
                .subject("dev-user")
                .claim("name", "Dev User")
                .build();
        var authorities = AuthorityUtils.createAuthorityList("ROLE_USER");
        var devUser = new OAuth2AuthenticationToken(new DefaultOidcUser(authorities, token), authorities, "dev");

        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                    FilterChain chain) throws ServletException, IOException {
                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    SecurityContextHolder.getContext().setAuthentication(devUser);
                }
                chain.doFilter(request, response);
            }
        };
    }

    /**
     * Allows the frontend to call the backend from its own origin
     */
    @Bean
    UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(frontendUrl));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("X-CSRF-TOKEN"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Production requires Microsoft login (SSO) for everything except health, swagger and login
     */
    @Bean
    @Profile("prod")
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http.with(SecurityConfigurer, Customizer.withDefaults())
                .oauth2Login(oauth2 -> oauth2
                        .defaultSuccessUrl(frontendUrl + "/dashboard", true)
                        .failureUrl(frontendUrl))
                .authorizeHttpRequests((requests) -> requests
                        .requestMatchers(HEALTH).permitAll()
                        .requestMatchers(SWAGGER).permitAll()
                        .requestMatchers("/auth/controller").permitAll()
                        .anyRequest().authenticated());
        return http.build();
    }
}
