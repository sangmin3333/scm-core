# SCM → CRM 연동 테스트 콘솔

## 실행 방법

### 1. CRM 서버 실행 (필수)
```bash
cd crm
mvn spring-boot:run
```
→ 포트 8080에서 실행

### 2. SCM 서버 실행
```bash
cd scm-core
mvn spring-boot:run
```
→ 포트 8081에서 실행

### 3. 테스트 콘솔 접속
```
http://localhost:8081/test-console
```

---

## 검증 시나리오

### ✅ 시나리오 1: 첫 전송
1. Delivery ID: `100` 입력
2. **[출고 전송]** 클릭
3. CRM 콘솔 확인:
```
INFO: Shipment recorded: deliveryId=100
```

### ✅ 시나리오 2: 중복 전송 (Idempotent)
1. **[중복 전송 (동일 ID)]** 클릭
2. CRM 콘솔 확인:
```
INFO: Duplicate delivery ignored: deliveryId=100
```

### ✅ 시나리오 3: 다른 ID 전송
1. **[다른 ID 전송 (+1)]** 클릭
2. Delivery ID가 101로 자동 증가
3. CRM 콘솔 확인:
```
INFO: Shipment recorded: deliveryId=101
```

---

## 실행 흐름

```
[UI 버튼 클릭]
    ↓
TestConsoleController.sendDelivery()
    ↓
DeliveryService.postDelivery()
    ↓ @Transactional 커밋
    ↓
@TransactionalEventListener(AFTER_COMMIT)
    ↓
DeliveryEventListener.onDeliveryPosted()
    ↓
CrmClient.notifyDeliveryPosted()
    ↓ RestTemplate (3초 timeout)
    ↓
CRM: POST /api/shipments/from-scm
    ↓
ShipmentController.receiveFromScm()
    ↓
ShipmentService.receiveFromScm()
    ↓
  ├─ findByDeliveryId() 중복 체크
  ├─ Shipment INSERT
  └─ DuplicateKeyException 처리
```

---

## 확인 포인트

### SCM 콘솔 (localhost:8081)
```
INFO: Delivery posted: dlvHeaderId=100
INFO: Notified CRM: deliveryId=100
```

### CRM 콘솔 (localhost:8080)
```
INFO: Shipment recorded: deliveryId=100

(중복 시)
INFO: Duplicate delivery ignored: deliveryId=100

(또는)
INFO: Duplicate delivery (race condition): deliveryId=100
```

---

## 트러블슈팅

### CRM 서버가 안 떠 있는 경우
```
SCM 콘솔:
ERROR: Failed to notify CRM: Connection refused
```
→ CRM 서버 먼저 실행 필요

### Timeout 발생
```
ERROR: Read timed out (5초)
```
→ CRM 서버 응답 지연 또는 다운

---

## 포트폴리오 설명 문구

"SCM → CRM 출고 이벤트 연동 (Idempotent 처리 포함)을 
CMD 없이 검증 가능한 테스트 콘솔 구현"

**기술 포인트:**
- @TransactionalEventListener(AFTER_COMMIT)로 트랜잭션 경계 보장
- RestTemplate timeout 설정 (3초/5초)
- CRM 중복 방지: 서비스 체크 + DB UNIQUE + DuplicateKeyException 처리
