package com.example.scmcore.model;
import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GoodsReceiptLine {
    private Long grLineId;
    private Long grHeaderId;
    private Long poLineId;
    private Integer lineNo;
    private Long itemId;
    private Double grQty;
    private String qcStatus;
    private Double passQty;
    private Double failQty;
    private LocalDateTime createdAt;
}
