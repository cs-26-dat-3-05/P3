package com.place2book.internal.config;

import java.io.IOException;
import java.util.Arrays;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.util.StringUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.OncePerRequestFilter;

import com.azure.spring.cloud.autoconfigure.implementation.aad.security.AadResourceServerHttpSecurityConfigurer;
import com.azure.spring.cloud.autoconfigure.implementation.aad.security.AadWebApplicationHttpSecurityConfigurer;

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

    // overriding a method in the object to avoid the microsoft redirect after
    // logout //
    // now it returns a http response instead of the microsoft handler, redirecting
    // to microsoft url //
    AadWebApplicationHttpSecurityConfigurer SecurityConfigurer = new AadWebApplicationHttpSecurityConfigurer() {
        @Override
        protected HttpStatusReturningLogoutSuccessHandler oidcLogoutSuccessHandler() {
            return new HttpStatusReturningLogoutSuccessHandler();
        }
    };

    /**
     * The development security filter chain
     * No SSO: all endpoints are open, and every request is logged in as a fake
     * "Dev User". CSRF is disabled for API endpoints.
     * !! NOT TO BE USED IN PRODUCTION !!
     */
    @Bean
    @Profile("dev") // The profile is configured in the compose.yaml file in root.
    public SecurityFilterChain devSecurityFilterChain(HttpSecurity http) throws Exception {
        http.addFilterBefore(devUserFilter(), AnonymousAuthenticationFilter.class)
                .authorizeHttpRequests((requests) -> requests.anyRequest().permitAll())
                .csrf((csrf) -> csrf.ignoringRequestMatchers(API))
                .logout((logout) -> logout.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler()));
        return http.build();
    }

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

    @Bean
    UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("X-CSRF-TOKEN"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * The production security filter chain
     * Health and Swagger are open - not the API endpoints.
     * TODO: Add oauth2 login for API endpoints when SSO is configured
     */

    @Bean
    @Profile("prod")
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http.with(SecurityConfigurer, Customizer.withDefaults())
                .oauth2Login(oauth2 -> oauth2
                        .defaultSuccessUrl("http://localhost:5173/dashboard", true)
                        .failureUrl("http://localhost:5173"))
                .authorizeHttpRequests((requests) -> requests
                        .requestMatchers(HEALTH).permitAll()
                        .requestMatchers(SWAGGER).permitAll()
                        .requestMatchers("/auth/controller").permitAll()
                        .anyRequest().authenticated());
        return http.build();
    }
}
