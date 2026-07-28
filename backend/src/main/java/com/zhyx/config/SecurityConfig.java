package com.zhyx.config;

import com.zhyx.common.Result;
import com.zhyx.security.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final ObjectMapper objectMapper;
    private final List<String> allowedOrigins;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter,
                          ObjectMapper objectMapper,
                          @Value("${cors.allowed-origins:http://localhost:5173,http://localhost:8080}") List<String> allowedOrigins) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.objectMapper = objectMapper;
        this.allowedOrigins = allowedOrigins;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(request -> {
                var corsConfiguration = new org.springframework.web.cors.CorsConfiguration();
                corsConfiguration.setAllowedOrigins(allowedOrigins);
                corsConfiguration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                corsConfiguration.setAllowedHeaders(List.of("*"));
                corsConfiguration.setAllowCredentials(true);
                return corsConfiguration;
            }))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(authenticationEntryPoint())
                .accessDeniedHandler(accessDeniedHandler())
            )
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers("/api/auth/login").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/trace/fish/**").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/trace/public/**").permitAll()
                // User management — admin only
                .requestMatchers("/api/admin/users/**").hasRole("管理员")
                // Finance — admin and farm manager
                .requestMatchers("/api/finance/**").hasAnyRole("管理员", "场长")
                // Trace management (excluding public fish lookup) — admin and farm manager
                .requestMatchers("/api/trace/batch/create").hasAnyRole("管理员", "场长")
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/trace/list").hasAnyRole("管理员", "场长")
                .requestMatchers("/api/trace/out").hasAnyRole("管理员", "场长")
                .requestMatchers("/api/trace/batch/out").hasAnyRole("管理员", "场长")
                .requestMatchers("/api/trace/sell").hasAnyRole("管理员", "场长")
                // Monitor — box management (create/update/delete) admin only
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/monitor/boxes").hasRole("管理员")
                .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/monitor/boxes/*").hasRole("管理员")
                .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/api/monitor/boxes/*").hasRole("管理员")
                .requestMatchers("/api/monitor/control/**").hasAnyRole("管理员", "场长")
                .requestMatchers("/api/monitor/boxes/*/online").hasAnyRole("管理员", "场长")
                // Feed — role checked in SecurityUtil.checkBoxAccess for box-level access
                .requestMatchers("/api/feed/**").authenticated()
                // All remaining endpoints require authentication
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            String json = objectMapper.writeValueAsString(Result.error("未登录或登录已过期，请重新登录"));
            response.getWriter().write(json);
        };
    }

    private AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            String json = objectMapper.writeValueAsString(Result.error("权限不足，无法访问该资源"));
            response.getWriter().write(json);
        };
    }
}
