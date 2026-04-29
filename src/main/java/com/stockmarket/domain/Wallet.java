package com.stockmarket.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Wallet {
    @Id
    private String id;

    public Wallet(String id) {
        this.id = id;
    }
}