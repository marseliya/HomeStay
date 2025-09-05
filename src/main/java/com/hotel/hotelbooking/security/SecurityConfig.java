package com.hotel.hotelbooking.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationManager authenticationManager) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/auth/**").permitAll()
            .requestMatchers("/swagger-ui.html",
                            "/swagger-ui/**",
                            "/api/test/**",
                            "/v3/api-docs/**",
                            "/swagger-resources/**",
                            "/webjars/**").permitAll()

            .requestMatchers("/reset-pass.html").hasRole("USER")
            .requestMatchers("/forgot-password.html").hasRole("USER")

            .requestMatchers("/api/user/me/**").hasAnyRole("USER", "ADMIN")
            
            .requestMatchers("/api/admin/users/findAll").hasRole("ADMIN")
            .requestMatchers("/api/admin/users/deleteBy/{id}").hasRole("ADMIN")
            .requestMatchers("/api/admin/users/findBy/{id}").hasRole("ADMIN")

            .requestMatchers("/api/pemesanan/create",
                                        "/api/pemesanan/cancel/{id}",
                                        "/api/pemesanan/{id}/pay")
                                        .hasRole("USER")
            .requestMatchers("/api/pemesanan/admin/findAll").permitAll()               
            .requestMatchers("/api/pemesanan/admin/findBy/{id}").permitAll()  
            .requestMatchers("/api/laporan").hasRole("ADMIN")  


            .requestMatchers("/api/hotel/findByNamaHotel/{namaHotel}").permitAll()
            .requestMatchers("/api/hotel/findAll").permitAll()
            .requestMatchers("/api/hotel/findById/{id}").permitAll()

            .requestMatchers("/api/hotel/create").hasRole("ADMIN")
            .requestMatchers("/api/hotel/update/{id}").hasRole("ADMIN")
            .requestMatchers("/api/hotel/delete/{id}").hasRole("ADMIN")

            .requestMatchers("/api/laporan/download",
                                        "/api/laporan")
                                        .hasRole("ADMIN")


            .anyRequest().authenticated()
            )
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Configuration
    public class CorsConfig implements WebMvcConfigurer {
        @Override
        public void addCorsMappings(CorsRegistry registry) {
            registry.addMapping("/**")
                    .allowedOrigins("http://localhost:8080", "http://127.0.0.1")
                    .allowedMethods("GET", "POST", "PUT", "DELETE")
                    .allowedHeaders("*")
                    .allowCredentials(true);
        }
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(
            "http://127.0.0.1:5500", 
            "http://localhost:5500",
            "http://localhost:8080", 
            "http://localhost:3000"
        ));
        
        configuration.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        
        configuration.setAllowedHeaders(List.of("Authorization","Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

