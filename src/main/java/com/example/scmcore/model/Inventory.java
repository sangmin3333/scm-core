package com.example.scmcore.model;
import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Inventory {
    private Long invId;
    private Long itemId;
    private Double onHandQty;
    private Double reservedQty;
    private LocalDateTime updatedAt;
    
    public Double getAvailableQty() {
        return onHandQty - reservedQty;
    }
}
