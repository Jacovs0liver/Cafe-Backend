package cl.cafe.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import java.io.IOException;
import java.util.List;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    FilterRegistrationBean<JwtFilter> registroFiltro(JwtFilter filtro) {
        FilterRegistrationBean<JwtFilter> registro = new FilterRegistrationBean<>(filtro);
        registro.setEnabled(false);
        return registro;
    }
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtFilter filtro,
            @Value("${cafe.frontend}") String origen) throws Exception {
        return http.cors(cors -> cors.configurationSource(req -> {
                    var config = new CorsConfiguration();
                    config.setAllowedOrigins(List.of(origen));
                    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                    config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
                    return config;
                }))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> responder(res, 401, "Inicia sesión."))
                        .accessDeniedHandler((req, res, ex) -> responder(res, 403, "No tienes permiso para esta acción.")))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/registro", "/api/v1/auth/renovar").permitAll()
                        .requestMatchers("/api/v1/auth/yo", "/api/v1/auth/salir").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/productos/criticos").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.GET, "/api/v1/productos", "/api/v1/productos/*", "/api/v1/categorias").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/articulos", "/api/v1/articulos/*")
                            .hasAnyAuthority("ROLE_ANONYMOUS", "ROLE_CLIENTE", "ROLE_ADMINISTRADOR")
                        .requestMatchers(HttpMethod.GET, "/api/v1/ordenes", "/api/v1/ordenes/*").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
                        .requestMatchers("/api/v1/perfil", "/api/v1/perfil/**").hasAnyRole("ADMINISTRADOR", "CLIENTE")
                        .requestMatchers("/api/v1/productos/**", "/api/v1/categorias/**", "/api/v1/usuarios/**", "/api/v1/reportes/**").hasRole("ADMINISTRADOR")
                        .anyRequest().denyAll())
                .addFilterBefore(filtro, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
    static void responder(HttpServletResponse res, int codigo, String mensaje) throws IOException {
        res.setStatus(codigo);
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write("{\"mensaje\":\"" + mensaje + "\"}");
    }
}
