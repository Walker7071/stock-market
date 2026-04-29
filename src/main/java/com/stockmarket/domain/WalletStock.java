package com.stockmarket.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class WalletStock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String walletId;
    private String stockName;
    private int quantity;

    @Version
    private Long version;

    public WalletStock(String walletId, String stockName, int quantity) {
        this.walletId = walletId;
        this.stockName = stockName;
        this.quantity = quantity;
    }
}