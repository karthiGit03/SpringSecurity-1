package com.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.service.MyUserDetailService;


@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
		@Autowired
		private JwtFilter jwtFilter;
		
		@Bean
		public SecurityFilterChain filterChain(HttpSecurity http) {
			
			http.csrf(customizer -> customizer.disable());
			http.authorizeHttpRequests(request -> request
			        .requestMatchers("/register", "/login").permitAll()
			        .anyRequest().authenticated()
			);
//			http.formLogin(Customizer.withDefaults());
			http.httpBasic(Customizer.withDefaults());
			http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
			http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
			return http.build();
		}
		
//		@Bean
//		public UserDetailsService detailService() {
//			
//			UserDetails user1=User
//					.withDefaultPasswordEncoder()
//					.username("mike")
//					.password("1234")
//					.roles("USER")
//					.build();
//			
//			UserDetails user2=User
//					.withDefaultPasswordEncoder()
//					.username("james")
//					.password("1234")
//					.roles("USER")
//					.build();
//			return new InMemoryUserDetailsManager(user1, user2);
//		}
		
		@Autowired
		private MyUserDetailService userdetailsservice;

		@Bean
		public AuthenticationProvider authenticationProvider() {

		    DaoAuthenticationProvider provider =
		            new DaoAuthenticationProvider(userdetailsservice); // ✅ pass service here

		    provider.setPasswordEncoder(new BCryptPasswordEncoder(15));
		    return provider;
		}
		
		@Bean
		public AuthenticationManager authManager(AuthenticationConfiguration config) {
			return config.getAuthenticationManager();
		}


}
