package com.pizzify.reporting.domain.enums;

import com.pizzify.shared.domain.ErrorCode;

/**
 * Códigos de erro do contexto Relatórios. Contexto de leitura: a única falha previsível é o período
 * (ausente ou invertido); tudo mais é sucesso (eventualmente com zeros) ou falha técnica.
 */
public enum ReportingErrorCodes implements ErrorCode {

    PERIOD_REQUIRED("reporting.period.required"),
    PERIOD_INVALID("reporting.period.invalid"),
    VALIDATION_FAILED("reporting.validation_failed");

    private final String code;

    ReportingErrorCodes(final String code) {
        this.code = code;
    }

    @Override
    public String code() {
        return code;
    }
}
