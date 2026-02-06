package com.example.scmcore.service;

import com.example.scmcore.dto.DeliveryPostedEvent;
import com.example.scmcore.model.DeliveryHeader;
import com.example.scmcore.model.DeliveryLine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryTestService {
    
    private final ApplicationEventPublisher eventPublisher;
    private final Map<Long, DeliveryHeader> deliveryStore = new HashMap<>();
    
    @Transactional
    public Map<String, Object> simulateDeliveryPost(Long deliveryId, Long companyId, Long itemId, Double qty) {
        
        Map<String, Object> result = new HashMap<>();
        result.put("deliveryId", deliveryId);
        result.put("timestamp", LocalDateTime.now().toString());
        
        // 1. Delivery Header 생성/조회
        DeliveryHeader header = deliveryStore.computeIfAbsent(deliveryId, id -> {
            DeliveryHeader h = new DeliveryHeader();
            h.setDlvHeaderId(id);
            h.setDlvDocNo("DLV-TEST-" + id);
            h.setCompanyId(companyId);
            h.setDlvDate(LocalDate.now());
            h.setStatus("DRAFT");
            log.info("Created new delivery: {}", id);
            return h;
        });
        
        // 2. 상태 확인
        if (!"DRAFT".equals(header.getStatus())) {
            result.put("scmStatus", "ALREADY_POSTED");
            result.put("skipped", true);
            return result;
        }
        
        // 3. POST 처리
        header.setStatus("POSTED");
        header.setPostedAt(LocalDateTime.now());
        
        log.info("Delivery POSTED: dlvId={}, status={}", deliveryId, header.getStatus());
        result.put("scmStatus", "POSTED");
        result.put("postedAt", header.getPostedAt().toString());
        
        // 4. Delivery Line 생성
        DeliveryLine line = new DeliveryLine();
        line.setDlvLineId(1L);
        line.setDlvHeaderId(deliveryId);
        line.setLineNo(10);
        line.setItemId(itemId);
        line.setDlvQty(qty);
        
        // 5. 이벤트 발행 (AFTER_COMMIT에서 CRM 호출)
        DeliveryPostedEvent event = DeliveryPostedEvent.builder()
                .deliveryId(deliveryId)
                .companyId(header.getCompanyId())
                .itemId(line.getItemId())
                .qty(line.getDlvQty())
                .postedAt(header.getPostedAt())
                .build();
        
        eventPublisher.publishEvent(event);
        log.info("Event published: deliveryId={}", deliveryId);
        result.put("eventPublished", true);
        
        return result;
    }
}
