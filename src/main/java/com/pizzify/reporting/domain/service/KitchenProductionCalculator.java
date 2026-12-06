package com.pizzify.reporting.domain.service;

import com.pizzify.reporting.domain.gateway.view.KitchenProduction;
import com.pizzify.reporting.domain.report.KitchenProductionReport;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.List;

/**
 * Calcula o relatório de produção da cozinha (regra de negócio no domínio): contagem de comandas por
 * status e o tempo médio (abertura → pronta) em minutos, considerando <b>apenas</b> as comandas que
 * ficaram prontas. Sem comandas prontas, o tempo médio é {@code null}.
 */
public class KitchenProductionCalculator {

    private static final String QUEUED = "QUEUED";
    private static final String IN_PROGRESS = "IN_PROGRESS";
    private static final String READY = "READY";
    private static final String CANCELLED = "CANCELLED";
    private static final int SECONDS_PER_MINUTE = 60;

    public KitchenProductionReport calculate(final List<KitchenProduction> tickets) {
        long queued = 0;
        long inProgress = 0;
        long ready = 0;
        long cancelled = 0;
        long readyWithTime = 0;
        long totalSeconds = 0;

        for (final KitchenProduction ticket : tickets) {
            switch (ticket.status()) {
                case QUEUED -> queued++;
                case IN_PROGRESS -> inProgress++;
                case READY -> ready++;
                case CANCELLED -> cancelled++;
                default -> {
                    // status desconhecido: ignorado na contagem conhecida
                }
            }
            if (READY.equals(ticket.status()) && ticket.openedAt() != null && ticket.readyAt() != null) {
                totalSeconds += Duration.between(ticket.openedAt(), ticket.readyAt()).getSeconds();
                readyWithTime++;
            }
        }

        final BigDecimal averageMinutes = readyWithTime == 0
            ? null
            : BigDecimal.valueOf(totalSeconds)
                .divide(BigDecimal.valueOf((long) readyWithTime * SECONDS_PER_MINUTE), 2, RoundingMode.HALF_UP);

        return KitchenProductionReport.of(queued, inProgress, ready, cancelled, averageMinutes);
    }
}
