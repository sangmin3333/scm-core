package com.example.scmcore.controller;

import com.example.scmcore.model.DeliveryHeader;
import com.example.scmcore.model.DeliveryLine;
import com.example.scmcore.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.Collections;

/**
 * SCM → CRM 연동 검증용 테스트 콘솔
 *
 * 실행 흐름:
 * 1. UI 버튼 클릭
 * 2. DeliveryService.postDelivery() 호출
 * 3. @Transactional 커밋
 * 4. @TransactionalEventListener(AFTER_COMMIT) 발동
 * 5. CrmClient.notifyDeliveryPosted() 호출
 * 6. CRM API /api/shipments/from-scm 실제 호출
 * 7. CRM ShipmentService.receiveFromScm() 실행
 * 8. deliveryId UNIQUE 체크 → Idempotent 처리
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class TestConsoleController {

    private final DeliveryService deliveryService;

    @GetMapping("/test-console")
    public String showConsole() {
        return "test-console";
    }

    @PostMapping("/test-console/send")
    public String sendDelivery(
            @RequestParam Long deliveryId,
            @RequestParam Long orderRefId,  // CRM Order ID 추가
            @RequestParam Long itemId,
            @RequestParam Double qty,
            Model model) {

        StringBuilder result = new StringBuilder();

        try {
            DeliveryHeader header = DeliveryHeader.builder()
                    .dlvHeaderId(deliveryId)
                    .companyId(1L)
                    .dlvDate(LocalDate.now())
                    .status("DRAFT")
                    .build();

            DeliveryLine line = DeliveryLine.builder()
                    .itemId(itemId)
                    .dlvQty(qty)
                    .orderRefId(orderRefId)  // Order ID 설정
                    .build();

            // 핵심: DeliveryService 호출 → AFTER_COMMIT → CRM 연동
            deliveryService.postDelivery(deliveryId, header, Collections.singletonList(line));

            result.append("✅ Delivery ").append(deliveryId).append(" POSTED\n");
            result.append("✅ Order Ref: ").append(orderRefId).append("\n");
            result.append("✅ SCM 트랜잭션 커밋 완료\n");
            result.append("✅ CRM API 호출됨 (비동기)\n");
            result.append("\n→ CRM 콘솔 로그 확인 필요\n");

            log.info("Test: Delivery {} → CRM 전송 (orderRefId={})", deliveryId, orderRefId);

        } catch (Exception e) {
            result.append("❌ 오류: ").append(e.getMessage());
            log.error("Test error", e);
        }

        model.addAttribute("result", result.toString());
        model.addAttribute("lastDeliveryId", deliveryId);
        model.addAttribute("lastItemId", itemId);
        model.addAttribute("lastQty", qty);

        return "test-console";
    }
}
