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

    // 1. Symulacja kupna lub sprzedaży pojedynczej akcji [cite: 12, 14]
    @PostMapping("/wallets/{wallet_id}/stocks/{stock_name}")
    public ResponseEntity<Void> trade(
            @PathVariable("wallet_id") String walletId,
            @PathVariable("stock_name") String stockName,
            @RequestBody TradeRequest request) {

        service.trade(walletId, stockName, request.type());
        // Udana operacja zwraca 200 OK [cite: 18]
        return ResponseEntity.ok().build();
    }

    // 2. Zwraca obecny stan konkretnego portfela [cite: 20, 22]
    @GetMapping("/wallets/{wallet_id}")
    public WalletResponse getWallet(@PathVariable("wallet_id") String walletId) {
        List<StockDto> stocks = service.getWalletStocks(walletId).stream()
                .map(ws -> new StockDto(ws.getStockName(), ws.getQuantity()))
                .toList();
        return new WalletResponse(walletId, stocks);
    }

    // 3. Zwraca pojedynczą liczbę ilości określonej akcji w portfelu [cite: 23, 24, 25]
    @GetMapping("/wallets/{wallet_id}/stocks/{stock_name}")
    public int getWalletStockQuantity(
            @PathVariable("wallet_id") String walletId,
            @PathVariable("stock_name") String stockName) {
        return service.getSingleWalletStockQuantity(walletId, stockName);
    }

    // 4. Zwraca aktualny stan banku [cite: 26, 29]
    @GetMapping("/stocks")
    public BankStateDto getBankStocks() {
        List<StockDto> stocks = service.getBankStocks().stream()
                .map(bs -> new StockDto(bs.getName(), bs.getQuantity()))
                .toList();
        return new BankStateDto(stocks);
    }

    // 5. Ustawia stan banku [cite: 30, 36]
    @PostMapping("/stocks")
    public ResponseEntity<Void> setBankStocks(@RequestBody BankStateDto request) {
        List<BankStock> newStocks = request.stocks().stream()
                .map(dto -> new BankStock(dto.name(), dto.quantity()))
                .toList();
        service.setBankState(newStocks);
        // Udana operacja zwraca 200 OK [cite: 37]
        return ResponseEntity.ok().build();
    }

    // 6. Zwraca cały log audytowy w kolejności wystąpienia [cite: 38, 41]
    @GetMapping("/log")
    public LogResponse getLog() {
        List<LogEntryDto> logs = service.getAuditLog().stream()
                .map(log -> new LogEntryDto(log.getType(), log.getWalletId(), log.getStockName()))
                .toList();
        return new LogResponse(logs);
    }

    // 7. Zabija instancję obsługującą to żądanie [cite: 44, 45]
    @PostMapping("/chaos")
    public void chaos() {
        // Natychmiastowo ubija maszynę wirtualną Javy kodem błędu
        System.exit(1);
    }
}