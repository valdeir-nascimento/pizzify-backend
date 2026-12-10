package com.pizzify.identity.presentation.account;

import com.pizzify.identity.presentation.account.openapi.AccountControllerOpenApi;
import com.pizzify.identity.application.deactivate.DeactivateAccountCommand;
import com.pizzify.identity.application.facade.IdentityFacade;
import com.pizzify.identity.application.get.GetAccountByIdQuery;
import com.pizzify.identity.application.list.ListAccountsQuery;
import com.pizzify.identity.application.reactivate.ReactivateAccountCommand;
import com.pizzify.identity.domain.enums.AccountStatus;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.presentation.account.request.ProvisionAccountRequest;
import com.pizzify.shared.presentation.ResponseFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController implements AccountControllerOpenApi {

    private final IdentityFacade identityFacade;

    @Override
    @PostMapping
    public ResponseEntity<Object> provision(@Valid @RequestBody final ProvisionAccountRequest request) {
        return ResponseFactory.created(identityFacade.provision(request.from()));
    }

    @Override
    @GetMapping
    public ResponseEntity<Object> list(
        @RequestParam(defaultValue = "0") final int page,
        @RequestParam(defaultValue = "20") final int size,
        @RequestParam(required = false) final Role role,
        @RequestParam(required = false) final AccountStatus status) {
        return ResponseFactory.ok(identityFacade.list(new ListAccountsQuery(page, size, role, status)));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable final UUID id) {
        return ResponseFactory.ok(identityFacade.getById(new GetAccountByIdQuery(id)));
    }

    @Override
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Object> deactivate(@PathVariable final UUID id) {
        return ResponseFactory.ok(identityFacade.deactivate(new DeactivateAccountCommand(id)));
    }

    @Override
    @PostMapping("/{id}/reactivate")
    public ResponseEntity<Object> reactivate(@PathVariable final UUID id) {
        return ResponseFactory.ok(identityFacade.reactivate(new ReactivateAccountCommand(id)));
    }
}
