# 베네핏 파트너(BenefitPartner) API 명세서

## 개요

베네핏 파트너 정보 관리 API입니다. 베네핏 파트너 정보의 생성, 조회, 수정, 삭제 기능을 제공하며, 관리자 승인 기능을 포함합니다.

**Base URL**: `/api/v1/benefit-partner`

---

## 공통 응답 형식

모든 API는 다음 형식의 응답을 반환합니다:

```json
{
  "resultCode": "200",
  "msg": "성공 메시지",
  "data": { ... }
}
```

### 응답 필드 설명

| 필드 | 타입 | 설명 |
|------|------|------|
| resultCode | String | HTTP 상태 코드 (예: "200", "201", "400") |
| msg | String | 응답 메시지 |
| data | Object/Array | 응답 데이터 (성공 시) |

---

## 1. 베네핏 파트너 정보 생성

새로운 베네핏 파트너 정보를 등록합니다. 현재 로그인한 사용자가 베네핏 파트너를 등록합니다.

### 요청

**HTTP Method**: `POST`  
**URL**: `/api/v1/benefit-partner`  
**Content-Type**: `application/json`  
**인증**: JWT 토큰 필요

**Request Body**:

```json
{
  "businessName": "상호명",
  "representativeName": "대표자명",
  "category": "카테고리",
  "address": "주소",
  "phone": "010-1234-5678",
  "email": "partner@example.com",
  "description": "설명"
}
```

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| businessName | String | ✅ | 상호명 |
| representativeName | String | ✅ | 대표자명 |
| category | String | ✅ | 카테고리 |
| address | String | ✅ | 주소 |
| phone | String | ✅ | 전화번호 |
| email | String | ✅ | 이메일 주소 |
| description | String | ❌ | 설명 |

### 응답

**성공 응답 (201 Created)**:

```json
{
  "resultCode": "201",
  "msg": "베네핏 파트너 정보가 생성되었습니다.",
  "data": {
    "id": 1,
    "businessName": "상호명",
    "representativeName": "대표자명",
    "status": "PENDING",
    "createdAt": "2024-01-01T10:00:00"
  }
}
```

**에러 응답**:

- **400 Bad Request** (잘못된 요청 데이터):
```json
{
  "resultCode": "400",
  "msg": "잘못된 요청 데이터"
}
```

- **404 Not Found** (사용자를 찾을 수 없음):
```json
{
  "resultCode": "404",
  "msg": "사용자를 찾을 수 없습니다."
}
```

---

## 2. 베네핏 파트너 목록 조회

승인된 모든 베네핏 파트너 정보를 조회합니다. Status가 APPROVED인 베네핏 파트너만 조회됩니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/benefit-partner`  
**인증**: 불필요

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "베네핏 파트너 목록을 조회했습니다.",
  "data": [
    {
      "id": 1,
      "businessName": "상호명",
      "representativeName": "대표자명",
      "category": "카테고리",
      "address": "주소",
      "phone": "010-1234-5678",
      "email": "partner@example.com",
      "status": "APPROVED"
    }
  ]
}
```

---

## 3. 베네핏 파트너 상세 조회

특정 베네핏 파트너의 상세 정보를 조회합니다. Status에 상관없이 모든 상태의 베네핏 파트너를 조회할 수 있습니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/benefit-partner/{partnerId}`  
**인증**: 불필요

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| partnerId | Long | ✅ | 베네핏 파트너 ID |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "베네핏 파트너 정보를 조회했습니다.",
  "data": {
    "id": 1,
    "businessName": "상호명",
    "representativeName": "대표자명",
    "category": "카테고리",
    "address": "주소",
    "phone": "010-1234-5678",
    "email": "partner@example.com",
    "description": "설명",
    "status": "APPROVED",
    "createdAt": "2024-01-01T10:00:00"
  }
}
```

**에러 응답**:

- **404 Not Found**:
```json
{
  "resultCode": "404",
  "msg": "베네핏 파트너 정보를 찾을 수 없습니다."
}
```

---

## 4. 베네핏 파트너 정보 수정

기존 베네핏 파트너 정보의 내용을 수정합니다. 작성자만 수정 가능하며, Status에 상관없이 모든 상태의 베네핏 파트너를 수정할 수 있습니다.

### 요청

**HTTP Method**: `PUT`  
**URL**: `/api/v1/benefit-partner/{partnerId}`  
**Content-Type**: `application/json`  
**인증**: JWT 토큰 필요 (작성자 확인)

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| partnerId | Long | ✅ | 베네핏 파트너 ID |

**Request Body**:

```json
{
  "businessName": "수정된 상호명",
  "representativeName": "대표자명",
  "category": "카테고리",
  "address": "주소",
  "phone": "010-1234-5678",
  "email": "partner@example.com",
  "description": "설명"
}
```

모든 필드는 선택사항입니다.

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "베네핏 파트너 정보가 수정되었습니다.",
  "data": {
    "id": 1,
    "businessName": "수정된 상호명",
    ...
  }
}
```

**에러 응답**:

- **403 Forbidden** (작성자가 아닌 경우):
```json
{
  "resultCode": "403",
  "msg": "작성자가 아닙니다."
}
```

- **404 Not Found**:
```json
{
  "resultCode": "404",
  "msg": "베네핏 파트너 정보를 찾을 수 없습니다."
}
```

---

## 5. 베네핏 파트너 정보 삭제

기존 베네핏 파트너 정보를 삭제합니다. 작성자만 삭제 가능합니다.

### 요청

**HTTP Method**: `DELETE`  
**URL**: `/api/v1/benefit-partner/{partnerId}`  
**인증**: JWT 토큰 필요 (작성자 확인)

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| partnerId | Long | ✅ | 베네핏 파트너 ID |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "베네핏 파트너 정보가 삭제되었습니다.",
  "data": null
}
```

**에러 응답**:

- **403 Forbidden** (작성자가 아닌 경우):
```json
{
  "resultCode": "403",
  "msg": "작성자가 아닙니다."
}
```

- **404 Not Found**:
```json
{
  "resultCode": "404",
  "msg": "베네핏 파트너 정보를 찾을 수 없습니다."
}
```

---

## 에러 코드

| 에러 코드 | HTTP 상태 | 설명 |
|-----------|-----------|------|
| 200 | OK | 요청 성공 |
| 201 | Created | 리소스 생성 성공 |
| 400 | Bad Request | 잘못된 요청 데이터 |
| 401 | Unauthorized | 인증 실패 |
| 403 | Forbidden | 권한 없음 (작성자가 아님) |
| 404 | Not Found | 리소스를 찾을 수 없음 |

---

## 참고사항

1. **인증**: 베네핏 파트너 정보 생성, 수정, 삭제는 JWT 토큰이 필요합니다.

2. **권한**: 베네핏 파트너 정보 수정 및 삭제는 작성자만 가능합니다.

3. **상태 관리**: 베네핏 파트너 정보는 생성 시 `PENDING` 상태로 등록되며, 관리자 승인 후 `APPROVED` 상태가 됩니다.

4. **목록 조회**: 목록 조회 API는 `APPROVED` 상태인 베네핏 파트너만 반환합니다.

5. **상세 조회**: 상세 조회 API는 모든 상태의 베네핏 파트너를 조회할 수 있습니다.

