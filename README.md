# SCM Core (SAP MM Style)

## 🎯 SAP MM 설계 핵심

### 문서 중심 설계
- 모든 데이터 변경은 문서 전기(POST)의 결과
- DRAFT → POSTED 시점에만 재고 변경

### Header/Line 구조
- PO_HEADER + PO_LINE
- GR_HEADER + GR_LINE (QC 정보 포함)
- DELIVERY_HEADER + DELIVERY_LINE

### 검수 정책
- QC는 GR_LINE의 속성 (독립 테이블 없음)
- 상태: PENDING / PASS / FAIL
- 부분합격: PASS_QTY < GR_QTY

### 재고 관리
- GR POST (PASS) → ON_HAND_QTY 증가
- GR POST (FAIL) → 재고 미반영
- Delivery POST → ON_HAND_QTY -, RESERVED_QTY -

## 🚀 실행 방법

```bash
# 1. DB 설정
sqlplus / as sysdba
@sql/01_schema.sql

sqlplus SCM/SCM1234@localhost:1521/XE
@sql/02_test_data.sql

# 2. 실행
mvn spring-boot:run

# 3. Swagger
http://localhost:8081/swagger-ui.html
```

## 📐 Workflow

```
PO 생성 (DRAFT) 
→ PO 확정 (CONFIRMED)
→ GR 생성 (DRAFT, QC=PENDING)
→ QC 처리 (QC=PASS, PASS_QTY 설정)
→ GR 전기 (POSTED) - PASS_QTY만 재고 반영
→ Delivery 생성 (DRAFT) - RESERVED_QTY 증가
→ Delivery 전기 (POSTED) - 재고 차감
```
