package com.stockmarket.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.stockmarket.domain.WalletStock;

import java.util.List;
import java.util.Optional;

@Repository
public interface WalletStockRepository extends JpaRepository<WalletStock, Long> {

    // Potrzebne do endpointu: GET /wallets/{wallet_id}/stocks/{stock_name}
    // oraz do sprawdzania, czy użytkownik ma daną akcję przy próbie sprzedaży.
    Optional<WalletStock> findByWalletIdAndStockName(String walletId, String stockName);

    // Potrzebne do endpointu: GET /wallets/{wallet_id}
    List<WalletStock> findAllByWalletId(String walletId);
}