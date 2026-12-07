package com.pizzify.notification.presentation.notification;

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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

/**
 * API de avisos ao cliente (012). Enviar/retentar são comandos sob demanda; consultar/listar são leitura.
 * A listagem por pedido (histórico) e a listagem por filtro de auditoria compartilham {@code GET
 * /notifications}: com {@code orderId}, devolve o histórico do pedido; sem ele, a página filtrada.
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationFacade notificationFacade;

    @PostMapping
    public ResponseEntity<Object> send(@RequestBody final SendNotificationRequest request) {
        return ResponseFactory.created(notificationFacade.send(request.from()));
    }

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

    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable final UUID id) {
        return ResponseFactory.ok(notificationFacade.getById(new GetNotificationByIdQuery(id)));
    }

    @PostMapping("/{id}/retry")
    public ResponseEntity<Object> retry(@PathVariable final UUID id) {
        return ResponseFactory.ok(notificationFacade.retry(new RetryNotificationCommand(id)));
    }
}
