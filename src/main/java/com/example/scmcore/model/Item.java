package com.example.scmcore.model;
import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Item {
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String unit;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
