package com.pizzify.notification.presentation.notification;

import com.pizzify.notification.presentation.notification.openapi.NotificationControllerOpenApi;
import com.pizzify.notification.application.facade.NotificationFacade;
import com.pizzify.notification.application.retrieve.get.GetNotificationByIdQuery;
import com.pizzify.notification.application.retrieve.list.ListNotificationsQuery;
import com.pizzify.notification.application.retrieve.listbyorder.ListNotificationsByOrderQuery;
import com.pizzify.notification.application.retry.RetryNotificationCommand;
import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.enums.NotificationStatus;
import com.pizzify.notification.presentation.notification.request.SendNotificationRequest;
import com.pizzify.shared.presentation.ResponseFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController implements NotificationControllerOpenApi {

    private final NotificationFacade notificationFacade;

    @Override
    @PostMapping
    public ResponseEntity<Object> send(@Valid @RequestBody final SendNotificationRequest request) {
        return ResponseFactory.created(notificationFacade.send(request.from()));
    }

    @Override
    @GetMapping
    public ResponseEntity<Object> list(
        @RequestParam(required = false) final UUID orderId,
        @RequestParam(defaultValue = "0") final int page,
        @RequestParam(defaultValue = "20") final int size,
        @RequestParam(required = false) final NotificationStatus status,
        @RequestParam(required = false) final NotificationChannel channel,
        @RequestParam(required = false) final NotificationEvent event,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final Instant from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final Instant to) {
        if (orderId != null) {
            return ResponseFactory.ok(notificationFacade.listByOrder(new ListNotificationsByOrderQuery(orderId)));
        }
        return ResponseFactory.ok(notificationFacade.list(
            new ListNotificationsQuery(page, size, status, channel, event, from, to)));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable final UUID id) {
        return ResponseFactory.ok(notificationFacade.getById(new GetNotificationByIdQuery(id)));
    }

    @Override
    @PostMapping("/{id}/retry")
    public ResponseEntity<Object> retry(@PathVariable final UUID id) {
        return ResponseFactory.ok(notificationFacade.retry(new RetryNotificationCommand(id)));
    }
}
