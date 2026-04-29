package com.stockmarket.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class BankStock {
    @Id
    private String name; // Nazwa akcji jest unikalnym kluczem

    private int quantity;

    @Version
    private Long version; // Kluczowe do obsługi współbieżności w wielu instancjach!

    public BankStock(String name, int quantity) {
        this.name = name;
        this.quantity = quantity;
    }
}