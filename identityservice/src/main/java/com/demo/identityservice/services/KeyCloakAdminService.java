package com.demo.identityservice.services;

import com.demo.identityservice.dtos.KeyCloakTokenResponse;
import com.demo.identityservice.dtos.KeyCloakUserRequestDto;
import com.demo.identityservice.dtos.RegisterRequestDto;
import com.demo.identityservice.models.Credential;
import com.demo.identityservice.models.KeyCloakProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class KeyCloakAdminService {
	
	private final WebClient webClient;
	private final KeyCloakProperties keyCloakProperties;
	
	public KeyCloakTokenResponse getAdminToken() {
		
		MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
		
		formData.add("grant_type", "password");
		formData.add("client_id", keyCloakProperties.getAdmin().getClientId());
		formData.add("username", keyCloakProperties.getAdmin().getUsername());
		formData.add("password", keyCloakProperties.getAdmin().getPassword());
		
		return webClient.post()
			.uri(keyCloakProperties.getAdminTokenUrl())
			.contentType(MediaType.APPLICATION_FORM_URLENCODED)
			.bodyValue(formData)
			.retrieve()
			.bodyToMono(KeyCloakTokenResponse.class)
			.block();
	}
	
	public String createUser(RegisterRequestDto requestDto) {
		
		KeyCloakTokenResponse response = getAdminToken();
		
		Credential credential = Credential.builder()
			.type("password")
			.value(requestDto.password())
			.temporary(false)
			.build();
		
		KeyCloakUserRequestDto userRequestDto = KeyCloakUserRequestDto.builder()
			.username(requestDto.userName())
			.email(requestDto.email())
			.firstName(requestDto.firstName())
			.lastName(requestDto.lastName())
			.enabled(true)
			.credentials(List.of(credential))
			.build();
		
		var responseEntity = webClient.post().uri(keyCloakProperties.getCreateUserUrl())
			.header(
				"Authorization",
				"Bearer " + response.access_token()
			)
			.contentType(MediaType.APPLICATION_JSON)
			.bodyValue(userRequestDto)
			.retrieve()
			.toBodilessEntity()
			.block();
		
		String location = responseEntity.getHeaders().getFirst("Location");
		String userId = location.substring(location.lastIndexOf("/") + 1);
		
		return userId;
	}
	
	public void assignRealmRole(
		String userId,
		String roleName) {
		
		KeyCloakTokenResponse tokenResponse =
			getAdminToken();
		
		String roleUrl =
			"http://localhost:8181/admin/realms/ecommerce/roles/"
				+ roleName;
		
		Object role =
			webClient.get()
				.uri(roleUrl)
				.header(
					"Authorization",
					"Bearer " + tokenResponse.access_token()
				)
				.retrieve()
				.bodyToMono(Object.class)
				.block();
		
		String assignRoleUrl =
			"http://localhost:8181/admin/realms/ecommerce/users/"
				+ userId
				+ "/role-mappings/realm";
		
		webClient.post()
			.uri(assignRoleUrl)
			.header(
				"Authorization",
				"Bearer " + tokenResponse.access_token()
			)
			.contentType(MediaType.APPLICATION_JSON)
			.bodyValue(List.of(role))
			.retrieve()
			.toBodilessEntity()
			.block();
	}
	
	public void deleteAllUsers() {
		
		KeyCloakTokenResponse token =
			getAdminToken();
		
		List<Map<String, Object>> users =
			webClient.get()
				.uri("http://localhost:8181/admin/realms/ecommerce/users")
				.header(
					"Authorization",
					"Bearer " + token.access_token()
				)
				.retrieve()
				.bodyToMono(List.class)
				.block();
		
		for (Map<String, Object> user : users) {
			
			String userId =
				(String) user.get("id");
			
			webClient.delete()
				.uri(
					"http://localhost:8181/admin/realms/ecommerce/users/"
						+ userId
				)
				.header(
					"Authorization",
					"Bearer " + token.access_token()
				)
				.retrieve()
				.toBodilessEntity()
				.block();
		}
	}
}
