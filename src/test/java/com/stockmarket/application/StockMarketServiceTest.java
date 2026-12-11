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

import org.mockito.InOrder;

import java.util.List;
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
        String walletId = "wallet123";
        String stockName = "AAPL";

        BankStock bankStock = new BankStock(stockName, 10);
        when(bankStockRepository.findById(stockName)).thenReturn(Optional.of(bankStock));
        when(walletRepository.existsById(walletId)).thenReturn(false);
        when(walletStockRepository.findByWalletIdAndStockName(walletId, stockName))
                .thenReturn(Optional.empty());

        stockMarketService.trade(walletId, stockName, TradeType.BUY);

        assertEquals(9, bankStock.getQuantity());

        verify(walletRepository, times(1)).save(any(Wallet.class));
        verify(walletStockRepository, times(1)).save(any(WalletStock.class));
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test
    void shouldThrowExceptionWhenBuyingNonExistentStock() {
        String walletId = "wallet123";
        String stockName = "UNKNOWN_STOCK";

        when(bankStockRepository.findById(stockName)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                stockMarketService.trade(walletId, stockName, TradeType.BUY)
        );

        verify(walletRepository, never()).save(any());
        verify(auditLogRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenBuyingButBankIsEmpty() {
        String walletId = "wallet123";
        String stockName = "AAPL";

        BankStock emptyBankStock = new BankStock(stockName, 0);
        when(bankStockRepository.findById(stockName)).thenReturn(Optional.of(emptyBankStock));
        when(walletRepository.existsById(walletId)).thenReturn(true);
        when(walletStockRepository.findByWalletIdAndStockName(walletId, stockName))
                .thenReturn(Optional.of(new WalletStock(walletId, stockName, 0)));

        InvalidTradeException exception = assertThrows(InvalidTradeException.class, () ->
                stockMarketService.trade(walletId, stockName, TradeType.BUY)
        );
        assertEquals("Not enough stocks in the bank", exception.getMessage());
        verify(auditLogRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenSellingButWalletIsEmpty() {
        String walletId = "wallet123";
        String stockName = "AAPL";

        BankStock bankStock = new BankStock(stockName, 10);
        when(bankStockRepository.findById(stockName)).thenReturn(Optional.of(bankStock));
        when(walletRepository.existsById(walletId)).thenReturn(true);

        WalletStock emptyWalletStock = new WalletStock(walletId, stockName, 0);
        when(walletStockRepository.findByWalletIdAndStockName(walletId, stockName))
                .thenReturn(Optional.of(emptyWalletStock));

        InvalidTradeException exception = assertThrows(InvalidTradeException.class, () ->
                stockMarketService.trade(walletId, stockName, TradeType.SELL)
        );
        assertEquals("Not enough stocks in the wallet", exception.getMessage());
        verify(auditLogRepository, never()).save(any());
    }

    @Test
    void shouldSuccessfullySellStockAndReturnItToTheBank() {
        String walletId = "wallet123";
        String stockName = "AAPL";

        BankStock bankStock = new BankStock(stockName, 4);
        WalletStock walletStock = new WalletStock(walletId, stockName, 2);
        when(bankStockRepository.findById(stockName)).thenReturn(Optional.of(bankStock));
        when(walletRepository.existsById(walletId)).thenReturn(true);
        when(walletStockRepository.findByWalletIdAndStockName(walletId, stockName))
                .thenReturn(Optional.of(walletStock));

        stockMarketService.trade(walletId, stockName, TradeType.SELL);

        assertEquals(5, bankStock.getQuantity());
        assertEquals(1, walletStock.getQuantity());
        verify(walletRepository, never()).save(any());
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test
    void shouldReplaceWholeBankStateWhenSettingIt() {
        List<BankStock> newState = List.of(new BankStock("AAPL", 10), new BankStock("TSLA", 5));

        stockMarketService.setBankState(newState);

        InOrder order = inOrder(bankStockRepository);
        order.verify(bankStockRepository).deleteAll();
        order.verify(bankStockRepository).saveAll(newState);
    }

    @Test
    void shouldThrowExceptionWhenReadingStocksOfUnknownWallet() {
        when(walletRepository.existsById("ghost")).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> stockMarketService.getWalletStocks("ghost"));
    }

    @Test
    void shouldReturnZeroWhenWalletHasNoSuchStock() {
        when(walletStockRepository.findByWalletIdAndStockName("wallet123", "AAPL"))
                .thenReturn(Optional.empty());

        assertEquals(0, stockMarketService.getSingleWalletStockQuantity("wallet123", "AAPL"));
    }
}
