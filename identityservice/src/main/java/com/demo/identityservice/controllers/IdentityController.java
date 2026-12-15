package com.demo.identityservice.controllers;

import com.demo.identityservice.dtos.LoginRequestDto;
import com.demo.identityservice.dtos.RegisterRequestDto;
import com.demo.identityservice.dtos.TokenResponseDto;
import com.demo.identityservice.dtos.UserResponseDto;
import com.demo.identityservice.services.IdentityService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.cloud.client.loadbalancer.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/identity")
@AllArgsConstructor
public class IdentityController {
	
	private final IdentityService identityService;
	
	@PostMapping("/register")
	public ResponseEntity<UserResponseDto> register(@RequestBody @Valid RegisterRequestDto requestDto){
	
		return ResponseEntity.status(HttpStatus.CREATED).body(identityService.register(requestDto));
	}
	
	@PostMapping("/login")
	public ResponseEntity<TokenResponseDto> login(@RequestBody @Valid LoginRequestDto requestDto){
		
		return ResponseEntity.status(HttpStatus.OK).body(identityService.login(requestDto));
	}
	
	@GetMapping("/me")
	public ResponseEntity<UserResponseDto> me(Authentication authentication){
	
		System.out.println(authentication);
		
		return null;
	}
	
	@DeleteMapping("/dev/resetusers")
	public String resetUsers() {
		
		identityService.resetUsers();
		
		return "All users deleted";
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/admin")
	public String admin() {
		return "Admin Endpoint";
	}
	
	@PreAuthorize("hasRole('SUPER_ADMIN')")
	@GetMapping("/superadmin")
	public String superAdmin() {
		return "Super Admin Endpoint";
	}
}
