package com.stockmarket.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.stockmarket.api.dto.Dtos.*;
import com.stockmarket.application.StockMarketService;
import com.stockmarket.domain.BankStock;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class StockMarketController {

    private final StockMarketService service;

    @PostMapping("/wallets/{wallet_id}/stocks/{stock_name}")
    public ResponseEntity<Void> trade(
            @PathVariable("wallet_id") String walletId,
            @PathVariable("stock_name") String stockName,
            @RequestBody TradeRequest request) {

        service.trade(walletId, stockName, request.type());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/wallets/{wallet_id}")
    public WalletResponse getWallet(@PathVariable("wallet_id") String walletId) {
        List<StockDto> stocks = service.getWalletStocks(walletId).stream()
                .map(ws -> new StockDto(ws.getStockName(), ws.getQuantity()))
                .toList();
        return new WalletResponse(walletId, stocks);
    }

    @GetMapping("/wallets/{wallet_id}/stocks/{stock_name}")
    public int getWalletStockQuantity(
            @PathVariable("wallet_id") String walletId,
            @PathVariable("stock_name") String stockName) {
        return service.getSingleWalletStockQuantity(walletId, stockName);
    }

    @GetMapping("/stocks")
    public BankStateDto getBankStocks() {
        List<StockDto> stocks = service.getBankStocks().stream()
                .map(bs -> new StockDto(bs.getName(), bs.getQuantity()))
                .toList();
        return new BankStateDto(stocks);
    }

    @PostMapping("/stocks")
    public ResponseEntity<Void> setBankStocks(@RequestBody BankStateDto request) {
        List<BankStock> newStocks = request.stocks().stream()
                .map(dto -> new BankStock(dto.name(), dto.quantity()))
                .toList();
        service.setBankState(newStocks);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/log")
    public LogResponse getLog() {
        List<LogEntryDto> logs = service.getAuditLog().stream()
                .map(log -> new LogEntryDto(log.getType(), log.getWalletId(), log.getStockName()))
                .toList();
        return new LogResponse(logs);
    }

    @PostMapping("/chaos")
    public void chaos() {
        System.exit(1);
    }
}