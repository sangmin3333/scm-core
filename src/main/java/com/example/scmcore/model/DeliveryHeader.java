package com.example.scmcore.model;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DeliveryHeader {
    private Long dlvHeaderId;
    private String dlvDocNo;
    private Long companyId;
    private LocalDate dlvDate;
    private String status;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime postedAt;
}
