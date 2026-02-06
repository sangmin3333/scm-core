package com.example.scmcore.model;
import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PurchaseOrderLine {
    private Long poLineId;
    private Long poHeaderId;
    private Integer lineNo;
    private Long itemId;
    private Double orderQty;
    private Double unitPrice;
    private Double lineAmount;
    private LocalDateTime createdAt;
}
