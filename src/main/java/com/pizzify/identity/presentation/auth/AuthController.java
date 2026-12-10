package com.pizzify.identity.presentation.auth;

import com.pizzify.identity.presentation.auth.openapi.AuthControllerOpenApi;
import com.pizzify.identity.application.facade.IdentityFacade;
import com.pizzify.identity.presentation.auth.request.LoginRequest;
import com.pizzify.identity.presentation.auth.request.RegisterCustomerRequest;
import com.pizzify.shared.presentation.ResponseFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController implements AuthControllerOpenApi {

    private final IdentityFacade identityFacade;

    @Override
    @PostMapping("/register")
    public ResponseEntity<Object> register(@Valid @RequestBody final RegisterCustomerRequest request) {
        return ResponseFactory.created(identityFacade.register(request.from()));
    }

    @Override
    @PostMapping("/login")
    public ResponseEntity<Object> login(@Valid @RequestBody final LoginRequest request) {
        return ResponseFactory.ok(identityFacade.authenticate(request.from()));
    }
}
