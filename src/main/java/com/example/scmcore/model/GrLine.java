package com.example.scmcore.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GrLine {
    private Long grLineId;
    private Long grId;
    private Long itemId;
    private BigDecimal qty;
    private LocalDateTime createdDate;
}
