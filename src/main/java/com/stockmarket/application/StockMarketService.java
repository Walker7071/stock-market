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
        BankStock bankStock = bankStockRepository.findById(stockName)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found in the bank"));

        if (!walletRepository.existsById(walletId)) {
            walletRepository.save(new Wallet(walletId));
        }

        WalletStock walletStock = walletStockRepository.findByWalletIdAndStockName(walletId, stockName)
                .orElse(new WalletStock(walletId, stockName, 0));

        if (type == TradeType.BUY) {
            if (bankStock.getQuantity() <= 0) {
                throw new InvalidTradeException("Not enough stocks in the bank");
            }
            bankStock.setQuantity(bankStock.getQuantity() - 1);
            walletStock.setQuantity(walletStock.getQuantity() + 1);

        } else if (type == TradeType.SELL) {
            if (walletStock.getQuantity() <= 0) {
                throw new InvalidTradeException("Not enough stocks in the wallet");
            }
            bankStock.setQuantity(bankStock.getQuantity() + 1);
            walletStock.setQuantity(walletStock.getQuantity() - 1);
        }

        bankStockRepository.save(bankStock);
        walletStockRepository.save(walletStock);

        auditLogRepository.save(new AuditLog(type.name().toLowerCase(), walletId, stockName));
    }

    @Transactional
    public void setBankState(List<BankStock> newStocks) {

        bankStockRepository.deleteAll();
        bankStockRepository.saveAll(newStocks);
    }


    public List<WalletStock> getWalletStocks(String walletId) {
        if (!walletRepository.existsById(walletId)) {
            throw new ResourceNotFoundException("Wallet not found");
        }
        return walletStockRepository.findAllByWalletId(walletId);
    }

    public int getSingleWalletStockQuantity(String walletId, String stockName) {
        return walletStockRepository.findByWalletIdAndStockName(walletId, stockName)
                .map(WalletStock::getQuantity)
                .orElse(0);
    }

    public List<BankStock> getBankStocks() {
        return bankStockRepository.findAll();
    }

    public List<AuditLog> getAuditLog() {
        return auditLogRepository.findAllByOrderByTimestampAsc();
    }
}