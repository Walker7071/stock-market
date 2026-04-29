package com.stockmarket.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.stockmarket.domain.AuditLog;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Pobiera wszystkie logi posortowane rosnąco po czasie (od najstarszego)
    List<AuditLog> findAllByOrderByTimestampAsc();
}