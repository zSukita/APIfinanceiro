package com.finance.api.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "rate_limit_logs")
public class RateLimitLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "ip_address", nullable = false, length = 45)
    private String ipAddress;
    
    @Column(name = "request_count", nullable = false)
    @Builder.Default
    private Integer requestCount = 1;
    
    @Column(name = "window_start", nullable = false)
    @CreationTimestamp
    private Instant windowStart;
    
    @Column(name = "last_request", nullable = false)
    @CreationTimestamp
    private Instant lastRequest;
}