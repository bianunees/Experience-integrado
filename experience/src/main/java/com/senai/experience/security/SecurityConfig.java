package com.senai.experience.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@EnableMethodSecurity
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    public SecurityConfig(
            UserDetailsService userDetailsService,
            JwtUtil jwtUtil
    ) {
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
    }

    @Bean
    public JwtAuthFilter jwtAuthFilter() {
        return new JwtAuthFilter(userDetailsService, jwtUtil);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .cors(cors ->
                    cors.configurationSource(corsConfigurationSource())
            )

            .headers(headers ->
                    headers.frameOptions(frame -> frame.disable())
            )

            .sessionManagement(session ->
                    session.sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    )
            )

            .authorizeHttpRequests(auth -> auth

                // OPTIONS
                .requestMatchers(HttpMethod.OPTIONS, "/**")
                .permitAll()

                // livres
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/error").permitAll()

                .requestMatchers(
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/swagger-ui.html"
                ).permitAll()

                // login/cadastro
                .requestMatchers(
                        HttpMethod.POST,
                        "/api/usuario/login"
                ).permitAll()

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/usuario"
                ).permitAll()

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/pessoaFisica"
                ).permitAll()

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/pessoaJuridica"
                ).permitAll()

                // IOT
                .requestMatchers(
                        HttpMethod.POST,
                        "/api/fabricacao/**"
                ).hasRole("IOT")

                // veículo
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/veiculo/*/status"
                ).authenticated()

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/veiculo/*/status"
                ).hasAnyRole("IOT", "ADMIN")

                // admin
                .requestMatchers("/api/admin/**")
                .hasRole("ADMIN")

                // pedidos
                .requestMatchers("/api/pedido/meus-pedidos/**")
                .hasAnyRole("CLIENTE", "VENDEDOR", "ADMIN")

                .requestMatchers("/api/pedido/**")
                .hasAnyRole("VENDEDOR", "ADMIN")

                // produtos
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/produto/**"
                ).authenticated()

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/produto/**"
                ).hasAnyRole("ADMIN", "VENDEDOR")

                .requestMatchers(
                        HttpMethod.PUT,
                        "/api/produto/**"
                ).hasAnyRole("ADMIN", "VENDEDOR")

                .requestMatchers(
                        HttpMethod.DELETE,
                        "/api/produto/**"
                ).hasRole("ADMIN")

                // resto
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                    jwtAuthFilter(),
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of(
                "http://localhost:3000",
                "http://localhost:5173"
        ));

        config.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "DELETE",
                "PATCH",
                "OPTIONS"
        ));

        config.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type"
        ));

        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config
    ) throws Exception {

        return config.getAuthenticationManager();
    }
}