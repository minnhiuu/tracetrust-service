package iuh.fit.ktpm18a.controller;

import iuh.fit.ktpm18a.dto.request.AuthenticationRequest;
import iuh.fit.ktpm18a.dto.request.IntrospectRequest;
import iuh.fit.ktpm18a.dto.response.ApiResponse;
import iuh.fit.ktpm18a.dto.response.AuthenticationResponse;
import iuh.fit.ktpm18a.dto.response.IntrospectResponse;
import iuh.fit.ktpm18a.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import iuh.fit.ktpm18a.dto.request.RefreshRequest;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationController {

    AuthenticationService authenticationService;

    @PostMapping("/login")
    public ApiResponse<AuthenticationResponse> authenticate(@RequestBody @Valid AuthenticationRequest request) {
        AuthenticationResponse result = authenticationService.authenticate(request);
        return ApiResponse.success("Login successful", result);
    }

    @PostMapping("/verify")
    public ApiResponse<IntrospectResponse> introspect(@RequestBody @Valid IntrospectRequest request) {
        IntrospectResponse result = authenticationService.introspect(request);
        return ApiResponse.success("Token inspection completed", result);
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthenticationResponse> refresh(@RequestBody @Valid RefreshRequest request) {
        AuthenticationResponse result = authenticationService.refresh(request);
        return ApiResponse.success("Token refreshed successfully", result);
    }
}
