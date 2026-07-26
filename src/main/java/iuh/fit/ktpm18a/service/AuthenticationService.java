package iuh.fit.ktpm18a.service;

import iuh.fit.ktpm18a.dto.request.AuthenticationRequest;
import iuh.fit.ktpm18a.dto.request.IntrospectRequest;
import iuh.fit.ktpm18a.dto.response.AuthenticationResponse;
import iuh.fit.ktpm18a.dto.response.IntrospectResponse;

import iuh.fit.ktpm18a.dto.request.RefreshRequest;

public interface AuthenticationService {
    AuthenticationResponse authenticate(AuthenticationRequest request);
    IntrospectResponse introspect(IntrospectRequest request);
    AuthenticationResponse refresh(RefreshRequest request);
}
