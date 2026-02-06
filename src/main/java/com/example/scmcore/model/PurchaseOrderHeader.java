package com.example.scmcore.model;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PurchaseOrderHeader {
    private Long poHeaderId;
    private String poDocNo;
    private Long companyId;
    private LocalDate poDate;
    private String status;
    private Double totalAmount;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
