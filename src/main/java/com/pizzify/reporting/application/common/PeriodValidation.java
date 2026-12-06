package com.pizzify.reporting.application.common;

import com.pizzify.reporting.domain.enums.ReportingErrorCodes;
import com.pizzify.shared.application.ApplicationError;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.handler.Notification;

import java.time.Instant;
import java.util.Optional;

/**
 * Valida o período de um relatório pelo padrão Notification (acumulável, sem exceção de fluxo),
 * compartilhada pelos 4 use cases de consulta: {@code from}/{@code to} são obrigatórios e
 * {@code to >= from} (período pontual permitido). Devolve a recusa pronta quando inválido.
 */
public final class PeriodValidation {

    private PeriodValidation() {
    }

    public static Optional<ApplicationError> check(final Instant from, final Instant to) {
        final Notification notification = Notification.create();
        if (from == null || to == null) {
            final String field = from == null ? "from" : "to";
            notification.append(ErrorMessage.of(ReportingErrorCodes.PERIOD_REQUIRED, "O período é obrigatório (from e to).", field));
        } else if (to.isBefore(from)) {
            notification.append(ErrorMessage.of(ReportingErrorCodes.PERIOD_INVALID, "O fim do período não pode ser anterior ao início.", "to"));
        }
        return notification.hasErrors()
            ? Optional.of(ReportingRefusals.from(notification))
            : Optional.empty();
    }
}
