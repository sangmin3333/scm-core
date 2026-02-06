package com.example.scmcore.model;
import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DeliveryLine {
    private Long dlvLineId;
    private Long dlvHeaderId;
    private Integer lineNo;
    private Long itemId;
    private Double dlvQty;
    private LocalDateTime createdAt;
    private Long orderRefId;  // CRM Order ID 참조
}
