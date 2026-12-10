package com.pizzify.payment.presentation.payment;

import com.pizzify.payment.presentation.payment.openapi.PaymentControllerOpenApi;
import com.pizzify.payment.application.confirm.ConfirmPaymentCommand;
import com.pizzify.payment.application.facade.PaymentFacade;
import com.pizzify.payment.application.retrieve.get.GetPaymentByIdQuery;
import com.pizzify.payment.application.retrieve.getbyorder.GetPaymentByOrderQuery;
import com.pizzify.payment.application.retrieve.list.ListPaymentsQuery;
import com.pizzify.payment.application.retry.RetryPaymentCommand;
import com.pizzify.payment.domain.enums.PaymentMethod;
import com.pizzify.payment.domain.enums.PaymentStatus;
import com.pizzify.payment.presentation.payment.request.FailPaymentRequest;
import com.pizzify.payment.presentation.payment.request.RefundPaymentRequest;
import com.pizzify.payment.presentation.payment.request.RegisterPaymentRequest;
import com.pizzify.shared.presentation.ResponseFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController implements PaymentControllerOpenApi {

    private final PaymentFacade paymentFacade;

    @Override
    @PostMapping
    public ResponseEntity<Object> register(@Valid @RequestBody final RegisterPaymentRequest request) {
        return ResponseFactory.created(paymentFacade.register(request.from()));
    }

    @Override
    @GetMapping
    public ResponseEntity<Object> list(
        @RequestParam(defaultValue = "0") final int page,
        @RequestParam(defaultValue = "20") final int size,
        @RequestParam(required = false) final PaymentStatus status,
        @RequestParam(required = false) final PaymentMethod method) {
        return ResponseFactory.ok(paymentFacade.list(new ListPaymentsQuery(page, size, status, method)));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable final UUID id) {
        return ResponseFactory.ok(paymentFacade.getById(new GetPaymentByIdQuery(id)));
    }

    @Override
    @GetMapping("/by-order/{orderId}")
    public ResponseEntity<Object> getByOrder(@PathVariable final UUID orderId) {
        return ResponseFactory.ok(paymentFacade.getByOrder(new GetPaymentByOrderQuery(orderId)));
    }

    @Override
    @PostMapping("/{id}/confirm")
    public ResponseEntity<Object> confirm(@PathVariable final UUID id) {
        return ResponseFactory.ok(paymentFacade.confirm(new ConfirmPaymentCommand(id)));
    }

    @Override
    @PostMapping("/{id}/fail")
    public ResponseEntity<Object> fail(@PathVariable final UUID id, @Valid @RequestBody final FailPaymentRequest request) {
        return ResponseFactory.ok(paymentFacade.fail(request.from(id)));
    }

    @Override
    @PostMapping("/{id}/retry")
    public ResponseEntity<Object> retry(@PathVariable final UUID id) {
        return ResponseFactory.ok(paymentFacade.retry(new RetryPaymentCommand(id)));
    }

    @Override
    @PostMapping("/{id}/refund")
    public ResponseEntity<Object> refund(@PathVariable final UUID id, @Valid @RequestBody final RefundPaymentRequest request) {
        return ResponseFactory.ok(paymentFacade.refund(request.from(id)));
    }
}
