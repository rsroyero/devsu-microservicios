package com.devsu.accounts.infrastructure.web;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.math.BigDecimal;

@JsonPropertyOrder({"Fecha", "Cliente", "Numero Cuenta", "Tipo", "Saldo Inicial", "Estado", "Movimiento",
        "Saldo Disponible"})
public record StatementLineResponse(
        @JsonProperty("Fecha") String date,
        @JsonProperty("Cliente") String customer,
        @JsonProperty("Numero Cuenta") String accountNumber,
        @JsonProperty("Tipo") String accountType,
        @JsonProperty("Saldo Inicial") BigDecimal initialBalance,
        @JsonProperty("Estado") boolean active,
        @JsonProperty("Movimiento") BigDecimal amount,
        @JsonProperty("Saldo Disponible") BigDecimal balance) {
}
