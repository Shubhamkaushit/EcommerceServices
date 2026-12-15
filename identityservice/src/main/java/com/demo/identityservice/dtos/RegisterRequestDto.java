package com.demo.identityservice.dtos;

import com.demo.identityservice.models.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterRequestDto(

	@NotBlank
	String firstName,
	
	@NotBlank
	String lastName,
	
	@NotBlank
	String userName,
	
	@Email
	String email,
	
	@NotBlank
	String password,
	
	@NotNull
	Role role
) {
}
