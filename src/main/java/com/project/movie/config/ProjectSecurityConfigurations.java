package com.project.movie.config;

import com.project.movie.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.springframework.security.config.Customizer.withDefaults;


@Configuration
@EnableWebSecurity
public class ProjectSecurityConfigurations {

    @Value("${app.cors.allowed-origins}")
    private String corsAllowedOrigins;

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
	
	public ProjectSecurityConfigurations(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.csrf(csrf -> csrf.disable()) // Disable CSRF for development
				.cors(withDefaults()) // Enable CORS
				.sessionManagement(session ->
						session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
				)
				.exceptionHandling(exceptionHandling ->
						exceptionHandling
								.authenticationEntryPoint(
										(request, response, authException) ->
												response.sendError(
														HttpServletResponse.SC_UNAUTHORIZED,
														"Unauthorized"
												)
								)
								.accessDeniedHandler(
										(request, response, accessDeniedException) ->
												response.sendError(
														HttpServletResponse.SC_FORBIDDEN,
														"Forbidden"
												)
								)
				)
				.authorizeHttpRequests(authorizeRequests ->
						authorizeRequests

								// =========================
								// PUBLIC
								// =========================

								.requestMatchers(
										HttpMethod.OPTIONS,
										"/**"
								).permitAll()

								.requestMatchers(
										"/api/auth/register",
										"/api/auth/login",
										"/api/auth/forgot-password",
										"/api/auth/reset-password"
								).permitAll()

								.requestMatchers(
										HttpMethod.GET,
										"/api/movies",
										"/api/movies/**"
								).permitAll()

								.requestMatchers(
										HttpMethod.GET,
										"/api/showtimes",
										"/api/showtimes/**"
								).permitAll()

								.requestMatchers(
										HttpMethod.GET,
										"/api/theaters",
										"/api/theaters/**"
								).permitAll()

								.requestMatchers(
										HttpMethod.GET,
										"/api/bookings/userbookings"
								).hasRole("USER")

								.requestMatchers(
										HttpMethod.GET,
										"/api/bookings"
								).hasRole("ADMIN")

								.requestMatchers(
										HttpMethod.GET,
										"/api/bookings/*"
								).hasAnyRole("USER", "ADMIN")

								.requestMatchers(
										HttpMethod.DELETE,
										"/api/bookings/*"
								).hasAnyRole("USER", "ADMIN")


								// =========================
								// ADMIN
								// =========================

								.requestMatchers(
										HttpMethod.POST,
										"/api/movies"
								).hasRole("ADMIN")

								.requestMatchers(
										HttpMethod.PUT,
										"/api/movies/**"
								).hasRole("ADMIN")

								.requestMatchers(
										HttpMethod.DELETE,
										"/api/movies/**"
								).hasRole("ADMIN")

								.requestMatchers(
										HttpMethod.POST,
										"/api/showtimes"
								).hasRole("ADMIN")

								.requestMatchers(
										HttpMethod.PUT,
										"/api/showtimes/**"
								).hasRole("ADMIN")

								.requestMatchers(
										HttpMethod.DELETE,
										"/api/showtimes/**"
								).hasRole("ADMIN")

								.requestMatchers(
										HttpMethod.POST,
										"/api/theaters"
								).hasRole("ADMIN")

								.requestMatchers(
										HttpMethod.PUT,
										"/api/theaters/**"
								).hasRole("ADMIN")

								.requestMatchers(
										HttpMethod.DELETE,
										"/api/theaters/**"
								).hasRole("ADMIN")

								.requestMatchers(
										"/api/auth/all",
										"/api/auth/id/**"
								).hasRole("ADMIN")

								.requestMatchers(
										HttpMethod.PUT,
										"/api/auth/*"
								).hasRole("ADMIN")

								.requestMatchers(HttpMethod.PATCH,"/api/auth/admin/users/*/password").hasRole("ADMIN")
								.requestMatchers(
										HttpMethod.DELETE,
										"/api/auth/*"
								).hasRole("ADMIN")


								// =========================
								// AUTHENTICATED BOOKING
								// =========================

								.requestMatchers(
										HttpMethod.POST,
										"/api/bookings"
								).hasRole("USER")

								// =========================
								// EVERYTHING ELSE
								// =========================

								.anyRequest().authenticated())
				.addFilterBefore(
						jwtAuthenticationFilter,
						UsernamePasswordAuthenticationFilter.class
				);
		return http.build();
	}

	@Bean
	public WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry) {
                String[] allowedOrigins = java.util.Arrays.stream(corsAllowedOrigins.split(","))
                        .map(String::trim)
                        .filter(origin -> !origin.isEmpty())
                        .toArray(String[]::new);
				registry.addMapping("/**")
						.allowedOrigins(allowedOrigins)
						.allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
			}
		};
	}

	@Bean
	public AuthenticationManager authenticationManager(
			AuthenticationConfiguration authenticationConfiguration) throws Exception {
		return authenticationConfiguration.getAuthenticationManager();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}
