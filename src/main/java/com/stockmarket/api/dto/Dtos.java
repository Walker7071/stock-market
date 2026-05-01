package com.stockmarket.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.stockmarket.domain.TradeType;
import java.util.List;

public class Dtos {
    public record TradeRequest(TradeType type) {}

    public record StockDto(String name, int quantity) {}

    public record WalletResponse(String id, List<StockDto> stocks) {}


    public record BankStateDto(List<StockDto> stocks) {}

    public record LogEntryDto(
            String type,
            @JsonProperty("wallet_id") String walletId,
            @JsonProperty("stock_name") String stockName
    ) {}

    public record LogResponse(List<LogEntryDto> log) {}
}