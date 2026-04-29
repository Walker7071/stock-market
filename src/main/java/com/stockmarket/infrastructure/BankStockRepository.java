package com.stockmarket.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.stockmarket.domain.BankStock;

@Repository
public interface BankStockRepository extends JpaRepository<BankStock, String> {
}
