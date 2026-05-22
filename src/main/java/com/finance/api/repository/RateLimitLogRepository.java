package com.finance.api.repository;

import com.finance.api.entity.RateLimitLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RateLimitLogRepository extends JpaRepository<RateLimitLog, UUID> {
    
    Optional<RateLimitLog> findByIpAddress(String ipAddress);
    
    Optional<RateLimitLog> findByIpAddressAndWindowStartAfter(String ipAddress, Instant windowStart);
    
    @Modifying
    @Query("DELETE FROM RateLimitLog r WHERE r.lastRequest < :cutoffTime")
    int deleteOlderThan(@Param("cutoffTime") Instant cutoffTime);
    
    @Modifying
    @Query("UPDATE RateLimitLog r SET r.requestCount = r.requestCount + 1, r.lastRequest = CURRENT_TIMESTAMP " +
           "WHERE r.ipAddress = :ipAddress")
    void incrementRequestCount(@Param("ipAddress") String ipAddress);
}