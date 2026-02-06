package com.example.scmcore.model;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GoodsReceiptHeader {
    private Long grHeaderId;
    private String grDocNo;
    private Long poHeaderId;
    private LocalDate grDate;
    private String status;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime postedAt;
}
