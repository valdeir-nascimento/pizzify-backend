package com.pizzify.promotion.presentation.coupon;

import com.pizzify.promotion.presentation.coupon.openapi.CouponControllerOpenApi;
import com.pizzify.promotion.application.deactivate.DeactivateCouponCommand;
import com.pizzify.promotion.application.facade.PromotionFacade;
import com.pizzify.promotion.application.retrieve.get.GetCouponByIdQuery;
import com.pizzify.promotion.application.retrieve.get.GetCouponByCodeQuery;
import com.pizzify.promotion.application.retrieve.list.ListCouponsQuery;
import com.pizzify.promotion.domain.enums.CouponState;
import com.pizzify.promotion.domain.enums.CouponValidity;
import com.pizzify.promotion.presentation.coupon.request.ApplyCouponRequest;
import com.pizzify.promotion.presentation.coupon.request.CreateCouponRequest;
import com.pizzify.promotion.presentation.coupon.request.UpdateCouponRequest;
import com.pizzify.shared.presentation.ResponseFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
public class CouponController implements CouponControllerOpenApi {

    private final PromotionFacade promotionFacade;

    @Override
    @PostMapping
    public ResponseEntity<Object> create(@Valid @RequestBody final CreateCouponRequest request) {
        return ResponseFactory.created(promotionFacade.create(request.from()));
    }

    @Override
    @PostMapping("/apply")
    public ResponseEntity<Object> apply(@Valid @RequestBody final ApplyCouponRequest request) {
        return ResponseFactory.ok(promotionFacade.apply(request.from()));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable final UUID id) {
        return ResponseFactory.ok(promotionFacade.getById(new GetCouponByIdQuery(id)));
    }

    @Override
    @GetMapping("/by-code/{code}")
    public ResponseEntity<Object> getByCode(@PathVariable final String code) {
        return ResponseFactory.ok(promotionFacade.getByCode(new GetCouponByCodeQuery(code)));
    }

    @Override
    @GetMapping
    public ResponseEntity<Object> list(
        @RequestParam(defaultValue = "0") final int page,
        @RequestParam(defaultValue = "20") final int size,
        @RequestParam(required = false) final CouponState state,
        @RequestParam(required = false) final CouponValidity validity) {
        return ResponseFactory.ok(promotionFacade.list(new ListCouponsQuery(page, size, state, validity)));
    }

    @Override
    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable final UUID id, @Valid @RequestBody final UpdateCouponRequest request) {
        return ResponseFactory.ok(promotionFacade.update(request.from(id)));
    }

    @Override
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Object> deactivate(@PathVariable final UUID id) {
        return ResponseFactory.ok(promotionFacade.deactivate(new DeactivateCouponCommand(id)));
    }
}
