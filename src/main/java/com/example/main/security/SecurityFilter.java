	package com.example.main.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.main.entity.Permissions;
import com.example.main.filter.JwtAuthFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityFilter {
	
	@Autowired
	private JwtAuthFilter jwtAuthFilter;

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) {

		http.csrf(csrf -> csrf.disable())
				.authorizeHttpRequests(
						auth -> auth.requestMatchers("/authenticate").permitAll()
						//role based authentication
					//	.requestMatchers("/user/**").hasRole("ADMIN")
//						.requestMatchers(HttpMethod.GET,"/user/**").hasAnyAuthority(Permissions.WEATHER_READ.name())
//						.requestMatchers(HttpMethod.POST, "/user/**").hasAnyAuthority(Permissions.WEATHER_WRITE.name())
//						.requestMatchers(HttpMethod.DELETE, "/user/**").hasAnyAuthority(Permissions.WEATHER_DELETE.name())
						.anyRequest().authenticated());
				//.httpBasic(Customizer.withDefaults());
		http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	@Bean
	PasswordEncoder encoder() {
		return new BCryptPasswordEncoder();
	}

//	@Bean
//	UserDetailsService getDetailsService() {
//		return new CustomUserDetailsService();
//	}

	@Bean
	AuthenticationManager getAuthenticationManager(UserDetailsService userDetailsService, PasswordEncoder encoder) {
		DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider(userDetailsService);
		daoAuthenticationProvider.setPasswordEncoder(encoder);
		return new ProviderManager(daoAuthenticationProvider);
	}

}
