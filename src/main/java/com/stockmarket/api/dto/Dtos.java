package com.stockmarket.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.stockmarket.domain.TradeType;
import java.util.List;

public class Dtos {
    // Żądanie kupna/sprzedaży [cite: 13]
    public record TradeRequest(TradeType type) {}

    // Pojedyncza pozycja akcji [cite: 21, 27]
    public record StockDto(String name, int quantity) {}

    // Odpowiedź ze stanem portfela [cite: 21]
    public record WalletResponse(String id, List<StockDto> stocks) {}

    // Odpowiedź/Żądanie dla stanu banku [cite: 27, 31]
    public record BankStateDto(List<StockDto> stocks) {}

    // Pojedynczy wpis w logu [cite: 39, 40, 41]
    public record LogEntryDto(
            String type,
            @JsonProperty("wallet_id") String walletId,
            @JsonProperty("stock_name") String stockName
    ) {}

    // Odpowiedź dla endpointu z logami [cite: 39]
    public record LogResponse(List<LogEntryDto> log) {}
}