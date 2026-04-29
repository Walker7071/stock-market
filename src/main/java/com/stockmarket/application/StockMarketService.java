package com.stockmarket.application;

import com.stockmarket.application.exceptions.InvalidTradeException;
import com.stockmarket.application.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.stockmarket.domain.*;
import com.stockmarket.infrastructure.*;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StockMarketService {

    private final BankStockRepository bankStockRepository;
    private final WalletRepository walletRepository;
    private final WalletStockRepository walletStockRepository;
    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void trade(String walletId, String stockName, TradeType type) {
        // 1. Sprawdzenie, czy akcja w ogóle istnieje w banku
        // Zgodnie z wymaganiami: "if the stock doesn't exist this should return 404" [cite: 15]
        BankStock bankStock = bankStockRepository.findById(stockName)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found in the bank"));

        // 2. Utworzenie portfela, jeśli nie istnieje
        // Zgodnie z wymaganiami: "if the wallet doesn't exist this operation should create it" [cite: 19]
        if (!walletRepository.existsById(walletId)) {
            walletRepository.save(new Wallet(walletId));
        }

        // 3. Pobranie lub utworzenie wpisu o akcji w portfelu
        WalletStock walletStock = walletStockRepository.findByWalletIdAndStockName(walletId, stockName)
                .orElse(new WalletStock(walletId, stockName, 0));

        // 4. Logika Kupna / Sprzedaży
        if (type == TradeType.BUY) {
            // Zgodnie z wymaganiami: "If there is no stock in the bank buy should fail with 400" [cite: 16]
            if (bankStock.getQuantity() <= 0) {
                throw new InvalidTradeException("Not enough stocks in the bank");
            }
            bankStock.setQuantity(bankStock.getQuantity() - 1);
            walletStock.setQuantity(walletStock.getQuantity() + 1);

        } else if (type == TradeType.SELL) {
            // Zgodnie z wymaganiami: "if there is no stock in the wallet sell should fail with 400" [cite: 17]
            if (walletStock.getQuantity() <= 0) {
                throw new InvalidTradeException("Not enough stocks in the wallet");
            }
            bankStock.setQuantity(bankStock.getQuantity() + 1);
            walletStock.setQuantity(walletStock.getQuantity() - 1);
        }

        // 5. Zapisanie zmian w bazie
        // Zgodnie z wymaganiami: "each operation should affect number of stocks available in the Bank" [cite: 20]
        bankStockRepository.save(bankStock);
        walletStockRepository.save(walletStock);

        // 6. Logowanie tylko udanych operacji na portfelach
        // Zgodnie z wymaganiami: "should log only successful operations" [cite: 42], "bank operations are excluded" [cite: 3]
        auditLogRepository.save(new AuditLog(type.name().toLowerCase(), walletId, stockName));
    }

    @Transactional
    public void setBankState(List<BankStock> newStocks) {
        // Czyści obecny stan i ustawia nowy.
        // Ta operacja celowo nie zapisuje się do logu audytowego [cite: 3]
        bankStockRepository.deleteAll();
        bankStockRepository.saveAll(newStocks);
    }

    // --- Metody do odczytu stanu (dla pozostałych endpointów) ---

    public List<WalletStock> getWalletStocks(String walletId) {
        if (!walletRepository.existsById(walletId)) {
            throw new ResourceNotFoundException("Wallet not found");
        }
        return walletStockRepository.findAllByWalletId(walletId);
    }

    public int getSingleWalletStockQuantity(String walletId, String stockName) {
        return walletStockRepository.findByWalletIdAndStockName(walletId, stockName)
                .map(WalletStock::getQuantity)
                .orElse(0); // Zwraca 0, jeśli portfel nie posiada danej akcji
    }

    public List<BankStock> getBankStocks() {
        return bankStockRepository.findAll();
    }

    public List<AuditLog> getAuditLog() {
        // Zapytanie posortowane rosnąco, zgodnie z założeniem, że logów nie będzie więcej niż 10000 [cite: 43]
        return auditLogRepository.findAllByOrderByTimestampAsc();
    }
}