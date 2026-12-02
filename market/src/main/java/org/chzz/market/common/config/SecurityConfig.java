package org.chzz.market.common.config;

import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.HEAD;
import static org.springframework.http.HttpMethod.POST;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.DispatcherType;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.chzz.market.common.error.handler.CustomAccessDeniedHandler;
import org.chzz.market.common.error.handler.CustomAuthenticationEntryPoint;
import org.chzz.market.common.error.handler.ExceptionHandlingFilter;
import org.chzz.market.common.filter.HttpCookieOAuth2AuthorizationRequestRepository;
import org.chzz.market.common.filter.JWTFilter;
import org.chzz.market.common.filter.NotFoundFilter;
import org.chzz.market.common.util.JWTUtil;
import org.chzz.market.domain.oauth2.service.CustomFailureHandler;
import org.chzz.market.domain.oauth2.service.CustomOAuth2LoginAuthenticationProvider;
import org.chzz.market.domain.oauth2.service.CustomOAuth2UserService;
import org.chzz.market.domain.oauth2.service.CustomSuccessHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.HandlerMapping;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String ACTUATOR = "/actuator/**";
    private static final String[] DEMO_READ_PATHS = {
            "/api/v1/auctions", "/api/v1/auctions/search", "/api/v1/auctions/categories",
            "/api/v1/auctions/{auctionId:\\d+}", "/actuator/health", "/actuator/health/liveness",
            "/actuator/health/readiness"
    };

    @Value("${client.url}")
    private String clientUrl;
    @Value("${chzz.demo.read-only:false}")
    private boolean readOnlyDemo;
    @Value("${chzz.oauth2.enabled:true}")
    private boolean oauth2Enabled;
    private final CustomOAuth2UserService customOAuth2UserService;
    private final CustomOAuth2LoginAuthenticationProvider customOAuth2LoginAuthenticationProvider;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;
    private final CustomAuthenticationEntryPoint customAuthenticationEntryPoint;
    private final CustomSuccessHandler customSuccessHandler;
    private final CustomFailureHandler customFailureHandler;
    private final JWTUtil jwtUtil;
    private final ObjectMapper objectMapper;
    private final List<HandlerMapping> handlerMappings;
    private final HttpCookieOAuth2AuthorizationRequestRepository httpCookieOAuth2AuthorizationRequestRepository;

    @Bean
    public SecurityFilterChain filterChain(final HttpSecurity http) throws Exception {
        if (readOnlyDemo) {
            return demoFilterChain(http);
        }

        if (oauth2Enabled) {
            http.authenticationProvider(customOAuth2LoginAuthenticationProvider)
                    .oauth2Login(oauth2 -> oauth2
                            .userInfoEndpoint(endpoint -> endpoint.userService(customOAuth2UserService))
                            .authorizationEndpoint(endpoint -> endpoint
                                    .authorizationRequestRepository(httpCookieOAuth2AuthorizationRequestRepository))
                            .successHandler(customSuccessHandler)
                            .failureHandler(customFailureHandler));
        }
        return http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(ACTUATOR).permitAll()
                        .requestMatchers("/metrics").permitAll()
                        .requestMatchers("/api-docs", "/swagger-ui/**", "/api/v3/api-docs/**").permitAll()
                        .requestMatchers(GET,
                                "/api/v1/auctions",
                                "/api/v1/auctions/search",
                                "/api/v1/auctions/{auctionId:\\d+}",
                                "/api/v1/auctions/categories",
                                "/api/v1/notifications/subscribe",
                                "/api/v1/users/*",
                                "/api/v1/users/check/nickname/*").permitAll()
                        .requestMatchers(POST,
                                "/api/v1/users/tokens/reissue").permitAll()
                        .requestMatchers(POST, "/api/v1/users").hasRole("TEMP_USER")
                        .anyRequest().hasRole("USER")
                )
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .headers(header -> header.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable).disable())
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .exceptionHandling((auth) -> auth.authenticationEntryPoint(customAuthenticationEntryPoint)
                        .accessDeniedHandler(customAccessDeniedHandler))
                .addFilterBefore(new JWTFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(new NotFoundFilter(handlerMappings), JWTFilter.class)
                .addFilterBefore(new ExceptionHandlingFilter(objectMapper), NotFoundFilter.class)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .build();
    }

    private SecurityFilterChain demoFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(authorize -> authorize
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(GET, DEMO_READ_PATHS).permitAll()
                        .requestMatchers(HEAD, DEMO_READ_PATHS).permitAll()
                        .anyRequest().denyAll())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .exceptionHandling(handler ->
                        handler.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.FORBIDDEN)))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Collections.singletonList(clientUrl));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowCredentials(true);
        configuration.setAllowedHeaders(Collections.singletonList("*"));
        configuration.setExposedHeaders(Collections.singletonList("Authorization"));
        configuration.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
