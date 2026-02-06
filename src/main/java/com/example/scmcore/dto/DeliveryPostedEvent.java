package com.example.scmcore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryPostedEvent {
    private Long deliveryId;
    private Long orderRefId;  // CRM Order ID 참조
    private Long companyId;
    private Long itemId;
    private Double qty;
    private LocalDateTime postedAt;
}
