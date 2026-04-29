package com.stockmarket.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.stockmarket.domain.Wallet;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, String> {
}