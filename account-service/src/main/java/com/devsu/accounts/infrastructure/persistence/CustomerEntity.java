package com.devsu.accounts.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Local copy of a customer. Its primary key is the public {@code customerId} assigned by
 * customer-service: this service never creates customers, so it needs no id of its own,
 * and saving a copy with an existing {@code customerId} replaces it.
 */
@Entity
@Table(name = "customer")
@Getter
@Setter
@NoArgsConstructor
public class CustomerEntity {

    @Id
    @Column(length = 36)
    private String customerId;

    @Column(nullable = false, length = 100)
    private String name;
}
