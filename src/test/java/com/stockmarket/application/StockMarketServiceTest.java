package com.stockmarket.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.stockmarket.application.exceptions.InvalidTradeException;
import com.stockmarket.application.exceptions.ResourceNotFoundException;
import com.stockmarket.domain.*;
import com.stockmarket.infrastructure.*;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockMarketServiceTest {

    @Mock
    private BankStockRepository bankStockRepository;
    @Mock
    private WalletRepository walletRepository;
    @Mock
    private WalletStockRepository walletStockRepository;
    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private StockMarketService stockMarketService;

    @Test
    void shouldSuccessfullyBuyStockAndCreateWalletIfMissing() {
        // Given (Przygotowanie danych)
        String walletId = "wallet123";
        String stockName = "AAPL";

        BankStock bankStock = new BankStock(stockName, 10);
        when(bankStockRepository.findById(stockName)).thenReturn(Optional.of(bankStock));
        when(walletRepository.existsById(walletId)).thenReturn(false); // Symulujemy, że portfela nie ma [cite: 19]
        when(walletStockRepository.findByWalletIdAndStockName(walletId, stockName))
                .thenReturn(Optional.empty());

        // When (Wywołanie logiki)
        stockMarketService.trade(walletId, stockName, TradeType.BUY);

        // Then (Weryfikacja założeń)
        assertEquals(9, bankStock.getQuantity()); // Bank powinien stracić 1 akcję [cite: 20]

        // Weryfikacja, czy zapisano nowy portfel, zaktualizowano akcje i dodano log [cite: 19, 42]
        verify(walletRepository, times(1)).save(any(Wallet.class));
        verify(walletStockRepository, times(1)).save(any(WalletStock.class));
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test
    void shouldThrowExceptionWhenBuyingNonExistentStock() {
        // Given
        String walletId = "wallet123";
        String stockName = "UNKNOWN_STOCK";

        when(bankStockRepository.findById(stockName)).thenReturn(Optional.empty());

        // When & Then
        // Jeśli akcja nie istnieje w banku, operacja powinna wyrzucić ResourceNotFoundException (mapowane na 404) [cite: 15]
        assertThrows(ResourceNotFoundException.class, () ->
                stockMarketService.trade(walletId, stockName, TradeType.BUY)
        );

        // Upewniamy się, że nic nie zapisano do bazy (ani portfela, ani logów)
        verify(walletRepository, never()).save(any());
        verify(auditLogRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenBuyingButBankIsEmpty() {
        // Given
        String walletId = "wallet123";
        String stockName = "AAPL";

        BankStock emptyBankStock = new BankStock(stockName, 0); // Bank ma 0 akcji
        when(bankStockRepository.findById(stockName)).thenReturn(Optional.of(emptyBankStock));
        when(walletRepository.existsById(walletId)).thenReturn(true);
        when(walletStockRepository.findByWalletIdAndStockName(walletId, stockName))
                .thenReturn(Optional.of(new WalletStock(walletId, stockName, 0)));

        // When & Then
        // Jeśli brakuje akcji w banku, kupno kończy się błędem InvalidTradeException (mapowane na 400) 
        InvalidTradeException exception = assertThrows(InvalidTradeException.class, () ->
                stockMarketService.trade(walletId, stockName, TradeType.BUY)
        );
        assertEquals("Not enough stocks in the bank", exception.getMessage());
        verify(auditLogRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenSellingButWalletIsEmpty() {
        // Given
        String walletId = "wallet123";
        String stockName = "AAPL";

        BankStock bankStock = new BankStock(stockName, 10);
        when(bankStockRepository.findById(stockName)).thenReturn(Optional.of(bankStock));
        when(walletRepository.existsById(walletId)).thenReturn(true);

        // Portfel ma 0 akcji tego typu
        WalletStock emptyWalletStock = new WalletStock(walletId, stockName, 0);
        when(walletStockRepository.findByWalletIdAndStockName(walletId, stockName))
                .thenReturn(Optional.of(emptyWalletStock));

        // When & Then
        // Jeśli brakuje akcji w portfelu, sprzedaż kończy się błędem InvalidTradeException (mapowane na 400) [cite: 17]
        InvalidTradeException exception = assertThrows(InvalidTradeException.class, () ->
                stockMarketService.trade(walletId, stockName, TradeType.SELL)
        );
        assertEquals("Not enough stocks in the wallet", exception.getMessage());
        verify(auditLogRepository, never()).save(any());
    }
}