package com.devsu.accounts.infrastructure.messaging;

public record CustomerEventMessage(String type, String customerId, String name) {
}
