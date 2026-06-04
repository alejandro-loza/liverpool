package com.liverpool.orders.user.infrastructure.external;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record SepomexResponse(
        boolean error,
        @JsonProperty("code_error") int codeError,
        @JsonProperty("error_message") String errorMessage,
        SepomexData response
) {
    public record SepomexData(
            String cp,
            List<String> asentamiento,
            @JsonProperty("tipo_asentamiento") String tipoAsentamiento,
            String municipio,
            String ciudad,
            String estado,
            String pais
    ) {
        public String firstColony() {
            return (asentamiento != null && !asentamiento.isEmpty()) ? asentamiento.get(0) : null;
        }
    }
}
