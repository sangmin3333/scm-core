# SCM → CRM 연동 테스트 콘솔

## 실행 방법

### 1. CRM 서버 실행 (포트 8080)
```bash
cd crm
mvn spring-boot:run
```

### 2. SCM 서버 실행 (포트 8081)
```bash
cd scm-core
mvn spring-boot:run
```

### 3. 테스트 콘솔 접속
```
http://localhost:8081/test-console
```

---

## 검증 시나리오

### ✅ 시나리오 1: 첫 전송
1. Delivery ID: `100`
2. Item ID: `1`
3. 수량: `10`
4. [출고 전송] 클릭

**예상 결과:**
```
SCM 콘솔:
INFO: Delivery posted: dlvHeaderId=100
INFO: Notified CRM: deliveryId=100

CRM 콘솔:
INFO: Shipment recorded: deliveryId=100
```

### ✅ 시나리오 2: 중복 전송 (Idempotent 검증)
1. 동일한 Delivery ID: `100` 입력
2. [출고 전송] 클릭

**예상 결과:**
```
SCM 콘솔:
INFO: Notified CRM: deliveryId=100

CRM 콘솔:
INFO: Duplicate delivery ignored: deliveryId=100
```

### ✅ 시나리오 3: 다른 ID 전송
1. Delivery ID: `101` 입력
2. [출고 전송] 클릭

**예상 결과:**
```
CRM 콘솔:
INFO: Shipment recorded: deliveryId=101
```

---

## 흐름 확인

```
[UI 버튼 클릭]
    ↓
TestConsoleController.sendDelivery()
    ↓
DeliveryService.postDelivery()
    ↓ (트랜잭션 커밋)
    ↓
@TransactionalEventListener(AFTER_COMMIT)
    ↓
DeliveryEventListener.onDeliveryPosted()
    ↓
CrmClient.notifyDeliveryPosted()
    ↓ (RestTemplate)
    ↓
CRM API: POST /api/shipments/from-scm
    ↓
ShipmentController.receiveFromScm()
    ↓
ShipmentService.receiveFromScm()
    ↓
  ├─ 중복 체크 (findByDeliveryId)
  ├─ Shipment INSERT
  └─ DuplicateKeyException 처리
```

---

## 주의사항

1. **CRM 서버 먼저 실행**
   - SCM이 CRM API를 호출하므로 CRM이 먼저 떠 있어야 함

2. **DB 필수 아님**
   - Mock 객체로 이벤트만 발생
   - 실제 DB 없이도 연동 검증 가능

3. **로그 확인 위치**
   - SCM: `localhost:8081` 실행 콘솔
   - CRM: `localhost:8080` 실행 콘솔

4. **Timeout 설정**
   - Connect: 3초
   - Read: 5초
   - CRM 서버 다운 시 3초 후 실패

---

## 포트폴리오 설명 문구

"SCM → CRM 출고 이벤트 연동 (Idempotent 처리 포함)을 
CMD 없이 검증 가능한 테스트 콘솔 구현"
