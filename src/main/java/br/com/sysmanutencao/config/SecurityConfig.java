package br.com.sysmanutencao.config;

import br.com.sysmanutencao.security.JwtFilter;
import java.util.List;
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

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${app.cors.allowed-origins:http://localhost:8080}")
    private String allowedOrigins;

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
           .authorizeHttpRequests(auth -> auth

    // ✅ Rotas públicas de autenticação
    .requestMatchers("/api/auth/login").permitAll()
    .requestMatchers("/api/usuarios").permitAll()

    // ✅ Arquivos estáticos liberados
    .requestMatchers(
        "/",
        "/login.html",
        "/cadastro.html",
        "/dashboard.html",
        "/cliente-dashboard.html",
        "/cliente-meus-chamados.html",
        "/cliente-chat.html",
        "/cliente-abrir-chamado.html",
        "/profissional-dashboard.html",
        "/profissional-chamados.html",
        "/profissional-chat.html",
        "/abrir-chamado.html",
        "/listar-chamados.html",
        "/perfil.html",
        "/usuario-perfil.html",
        "/admin-login.html",
        "/admin.html",
        "/css/**",
        "/js/**"
    ).permitAll()

    // ✅ Rotas do painel administrativo exigem o papel ADMIN
    .requestMatchers("/api/admin/**").hasRole("ADMIN")

    // ✅ Apenas as rotas da API exigem token JWT
    .requestMatchers("/api/**").authenticated()

    // ✅ Todo o resto também liberado
    .anyRequest().permitAll()
)
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigins));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}