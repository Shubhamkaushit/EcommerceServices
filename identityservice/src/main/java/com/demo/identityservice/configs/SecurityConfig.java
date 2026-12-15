package com.demo.identityservice.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception{
		
		System.out.println("========== SECURITY CONFIG LOADED ==========");
		
		return httpSecurity
			.csrf(AbstractHttpConfigurer::disable)
			.authorizeHttpRequests(
				auth -> auth.requestMatchers(
						"/identity/register",
						"/identity/login"
					).permitAll()
					.anyRequest().authenticated()
			)
			.oauth2ResourceServer(
				oauth -> oauth.jwt(Customizer.withDefaults())
			)
			.build();
	}
}
