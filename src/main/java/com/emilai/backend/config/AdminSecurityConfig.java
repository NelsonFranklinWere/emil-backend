package com.emilai.backend.config;

import com.emilai.backend.security.JwtFilter;
import com.emilai.backend.service.AuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class AdminSecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Autowired
    private AuditService auditService;

    @Value("${app.admin.allowed-ips:}")
    private String allowedIps;

    @Value("${app.admin.subdomain:admin.emilai.com}")
    private String adminSubdomain;

    @Bean
    public SecurityFilterChain adminFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/api/admin/**")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .cors(cors -> cors.configurationSource(adminCorsConfigurationSource()))
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().denyAll()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore((request, response, chain) -> {
                try {
                    ipWhitelistFilter((HttpServletRequest) request, (HttpServletResponse) response, chain);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }, UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(ex -> ex
                .accessDeniedHandler((request, response, exception) -> {
                    try {
                        handleAccessDenied((HttpServletRequest) request, (HttpServletResponse) response, exception);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
                .authenticationEntryPoint((request, response, exception) -> {
                    try {
                        handleUnauthorized((HttpServletRequest) request, (HttpServletResponse) response, exception);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource adminCorsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedOrigin("http://localhost:3000");
        config.addAllowedOrigin("https://emilai.com");
        config.addAllowedOrigin("https://admin.emilai.com");
        config.addAllowedOriginPattern("https://*.emilai.com");
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/admin/**", config);
        return source;
    }

    private void ipWhitelistFilter(HttpServletRequest request, HttpServletResponse response, 
                                  jakarta.servlet.FilterChain chain) throws Exception {
        if (isAllowedIp(request)) {
            chain.doFilter(request, response);
        } else {
            auditService.logFailedAccess(request, "IP not whitelisted: " + getClientIpAddress(request));
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"error\":\"Access denied: IP not whitelisted\"}");
        }
    }

    private void handleAccessDenied(HttpServletRequest request, HttpServletResponse response, 
                                   org.springframework.security.access.AccessDeniedException ex) throws Exception {
        auditService.logFailedAccess(request, "Access denied: " + ex.getMessage());
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"Access denied\",\"message\":\"Insufficient privileges\"}");
    }

    private void handleUnauthorized(HttpServletRequest request, HttpServletResponse response, 
                                   org.springframework.security.core.AuthenticationException ex) throws Exception {
        auditService.logFailedAccess(request, "Unauthorized: " + ex.getMessage());
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"Authentication required\"}");
    }

    private boolean isAllowedIp(HttpServletRequest request) {
        if (allowedIps == null || allowedIps.trim().isEmpty()) {
            return true; // No IP restriction configured
        }

        String clientIp = getClientIpAddress(request);
        List<String> allowedIpList = Arrays.asList(allowedIps.split(","));
        
        return allowedIpList.stream()
                .map(String::trim)
                .anyMatch(ip -> ip.equals(clientIp) || ip.equals("*"));
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}
