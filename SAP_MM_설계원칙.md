# SCM Core - SAP MM 설계 핵심 원칙

## 📐 구조 다이어그램

```
[마스터]
  ITEM (품목 마스터)
    ↓
[문서]
  PO_HEADER (주문 헤더)
    ├─ PO_LINE (주문 라인)
    ↓
  GR_HEADER (입고 헤더)
    ├─ GR_LINE (입고 라인 + QC 정보)
    ↓
  [집계]
  INVENTORY (재고 - 조회 전용)
    ↓
  [문서]
  DELIVERY_HEADER (출고 헤더)
    ├─ DELIVERY_LINE (출고 라인)
```

---

## 🔄 Workflow

```
1. PO 생성 (DRAFT)
   ↓
2. PO 확정 (CONFIRMED)
   ↓
3. GR 생성 (DRAFT, QC_STATUS=PENDING)
   ↓
4. QC 처리 (QC_STATUS=PASS, PASS_QTY 설정)
   ↓
5. GR 전기 (POSTED)
   → 재고 반영: PASS_QTY만큼 ON_HAND_QTY 증가
   ↓
6. Delivery 생성 (DRAFT)
   → 재고 예약: RESERVED_QTY 증가
   ↓
7. Delivery 전기 (POSTED)
   → 재고 차감: ON_HAND_QTY -, RESERVED_QTY -
```

---

## ⭐ 5대 핵심 원칙

### 1. 문서 중심 설계
- 모든 데이터 변경은 **문서 전기(POST)의 결과**
- DRAFT → POSTED 전환 시점에만 재고 변경

### 2. Header/Line 필수 구조
- 1개 문서에 여러 품목 가능
- 분할 입고, 부분 출고 자연스럽게 처리
- 금액/수량 집계는 Header에서 관리

### 3. 검수는 입고의 속성
- QC는 독립 문서가 아님 (❌ QUALITY_CHECK 테이블)
- GR_LINE의 QC_STATUS로 관리
- 상태: **PENDING / PASS / FAIL** (PARTIAL 없음)
- 부분합격: `PASS_QTY < GR_QTY`로 표현

### 4. Inventory는 집계 전용
- 직접 수정 API 제공 안 함
- GR POST → ON_HAND_QTY 증가 (PASS_QTY만)
- Delivery POST → ON_HAND_QTY 감소, RESERVED_QTY 감소
- **InventoryService 역할**: 조회, 가용재고 계산, 출고 가능 여부 검증

### 5. 상태 전이 강제
- DRAFT PO에 대한 GR 생성 불가
- QC 미완료 GR 전기 불가
- 가용재고 부족 시 Delivery 생성 불가

---

## 🎯 GR 전기 정책 (핵심)

### 질문: "QC FAIL이 있으면 전기가 안 되나요?"
**답변**: 
"GR 전기는 QC 결과와 무관하게 가능합니다. 단, 재고 반영은 PASS_QTY만 적용됩니다. FAIL_QTY는 폐기/반품 대상으로 재고에 반영되지 않습니다."

### 예시
```
GR_QTY: 100
PASS_QTY: 80
FAIL_QTY: 20
QC_STATUS: PASS

GR POST 시:
→ ON_HAND_QTY += 80 (PASS_QTY만)
→ FAIL 20은 재고 미반영
```

---

## 📊 재고 관리 정책

### Inventory 컬럼
```sql
ON_HAND_QTY     -- 실재고 (GR POST 결과)
RESERVED_QTY    -- 예약 수량 (Delivery DRAFT 결과)
```

### 가용재고
```
AVAILABLE = ON_HAND_QTY - RESERVED_QTY
```

### 업데이트 시점

| 이벤트 | ON_HAND | RESERVED |
|--------|---------|----------|
| GR POST (PASS) | +PASS_QTY | - |
| GR POST (FAIL) | **변화 없음** | - |
| Delivery 생성 | - | +DLV_QTY |
| Delivery POST | -DLV_QTY | -DLV_QTY |

---

## 🏗 패키지 구조

```
com.example.scmcore
├── document (문서 중심)
│   ├── po
│   │   ├── PurchaseOrderHeader
│   │   ├── PurchaseOrderLine
│   │   ├── PurchaseOrderService
│   │   └── PurchaseOrderController
│   ├── gr
│   │   ├── GoodsReceiptHeader
│   │   ├── GoodsReceiptLine
│   │   ├── GoodsReceiptService (POST 로직 포함)
│   │   └── GoodsReceiptController
│   └── delivery
│       ├── DeliveryHeader
│       ├── DeliveryLine
│       ├── DeliveryService (POST 로직 포함)
│       └── DeliveryController
├── master
│   └── item
│       ├── Item
│       └── ItemService
└── inventory
    ├── Inventory
    └── InventoryService (조회·검증 전용)
```

---

## 🔧 InventoryService 명확화

### 역할
- ❌ **수정 API 없음**
- ✅ **조회 전용**
- ✅ **가용재고 계산**
- ✅ **출고 가능 여부 검증**

### 메서드 예시
```java
// 조회
Inventory getInventory(Long itemId)
List<Inventory> getAllInventories()

// 검증
boolean isAvailable(Long itemId, Double qty)
Double getAvailableQty(Long itemId)
```

### 설명 문구 (면접용)
"InventoryService는 집계 조회 및 검증 책임만 가지며, 수량 변경은 문서 전기 서비스(GoodsReceiptService, DeliveryService)에서만 발생합니다."

---

## 🎓 면접 대응 포인트

### Q: "PARTIAL 상태가 없는 이유는?"
**A**: "SAP MM에는 QC PARTIAL 개념이 없습니다. 부분합격은 PASS_QTY < GR_QTY로 표현하며, 상태는 PASS입니다. 전기 시 PASS_QTY만 재고 반영됩니다."

### Q: "검수 실패 시 전기가 되나요?"
**A**: "네, GR 전기는 QC 결과와 무관하게 가능합니다. PASS_QTY만 재고에 반영되고, FAIL_QTY는 폐기/반품 대상으로 재고 미반영됩니다."

### Q: "Inventory에 왜 Service가 있나요?"
**A**: "InventoryService는 집계 조회와 출고 가능 여부 검증만 담당합니다. 수량 변경은 GR/Delivery 전기에서만 발생합니다."

### Q: "Header/Line 구조의 장점은?"
**A**: "1건의 주문에 여러 품목, 분할 입고, 부분 출고가 자연스럽습니다. 금액 합계는 Header에서 관리해 정합성을 보장합니다."

### Q: "왜 POST 시점에만 재고 반영하나요?"
**A**: "감사 추적(Audit Trail)과 트랜잭션 무결성 보장을 위해서입니다. DRAFT는 작업 중 상태이고, POST는 확정·전기된 상태입니다."

---

## 🚀 Ecount vs SAP MM 비교

| 항목 | Ecount (Before) | SAP MM (After) |
|------|----------------|----------------|
| **문서 구조** | 단일 테이블 | Header + Line |
| **검수** | 독립 문서 | GR Line 속성 |
| **재고 반영** | 각 단계 즉시 | POST 시점만 |
| **상태** | CREATED/PARTIAL/COMPLETED | DRAFT/POSTED |
| **Inventory** | CRUD 가능 | 집계 전용 |
| **부분합격** | PARTIAL 상태 | PASS_QTY < GR_QTY |

---

**이 문서는 포트폴리오 본문이 아닌 설계 인계·면접 대비용입니다.**
