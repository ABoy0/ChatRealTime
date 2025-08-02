package com.classchat.ChatRealTime.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> {}) // Cho phép CORS

            .authorizeHttpRequests(auth -> auth
                // ✅ Cho phép không xác thực cho đăng ký và đăng nhập
                .requestMatchers(HttpMethod.POST,
                    "/api/auth/register",
                    "/api/auth/login",
                    "/api/auth/register/teacher",
                    "/api/auth/register/admin",
                    "/api/auth/login/admin",
                    "/error"
                    
                ).permitAll()

                // ✅ Cho phép truy cập các file tĩnh và trang HTML
                .requestMatchers(HttpMethod.GET,
                "/", "/index", "/index.html", "/login", "/register",
                "/login.html", "/register.html", "/chat.html",
                "/favicon.ico", "/error",
                "/css/**", "/js/**", "/images/**", "/sounds/**", "/webjars/**", "/.well-known/**",
                "/chat", "/api/rooms", "/api/rooms/test", "/api/rooms/db-info",
                "/ws/**",
            
                // ✅ Trang giáo viên
                "/teacherregister", "/teacherlogin", "/teacherdashboard",
            
                // ✅ Trang admin
                "/adminregister", "/adminlogin","/admindashboard"
            ).permitAll()

            .requestMatchers(HttpMethod.POST, "/api/rooms/**").hasAnyAuthority("TEACHER", "ADMIN")
.requestMatchers(HttpMethod.PUT, "/api/rooms/**").hasAnyAuthority("TEACHER", "ADMIN")
.requestMatchers(HttpMethod.DELETE, "/api/rooms/**").hasAnyAuthority("TEACHER", "ADMIN")

                // ✅ Chặn API quản lý người dùng chỉ cho ADMIN
                .requestMatchers("/api/admin/**").hasAuthority("ADMIN")

                // ✅ Các API khác cần xác thực
                .anyRequest().authenticated()
            )

            .sessionManagement(sess -> sess
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}