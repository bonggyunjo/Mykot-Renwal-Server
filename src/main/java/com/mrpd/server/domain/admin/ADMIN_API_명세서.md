# 관리자(Admin) API 명세서

## 개요

관리자 전용 API입니다. 사용자, 전문가, 구인 구직, 베네핏 파트너 관리 및 통계 조회 기능을 제공합니다.

**Base URL**: `/api/v1/admin`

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
| resultCode | String | HTTP 상태 코드 (예: "200", "400") |
| msg | String | 응답 메시지 |
| data | Object/Array | 응답 데이터 (성공 시) |

---

## 인증 및 권한

모든 관리자 API는 다음 요구사항을 만족해야 합니다:

- **인증**: JWT 토큰 필요
- **권한**: `ADMIN` 역할 필요 (`@PreAuthorize("hasRole('ADMIN')")`)

---

## 1. 유저 관리 API

### 1.1. 유저 목록 조회

등록된 모든 유저 정보를 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/users`  
**인증**: JWT 토큰 + ADMIN 역할 필요

**응답 예시**:
```json
{
  "resultCode": "200",
  "msg": "유저 목록을 조회했습니다.",
  "data": [
    {
      "id": 1,
      "accountId": "user@example.com",
      "nickname": "사용자닉네임",
      "createdAt": "2024-01-01T10:00:00"
    }
  ]
}
```

### 1.2. 유저 상세 조회

특정 유저의 상세 정보를 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/users/{userId}`  
**인증**: JWT 토큰 + ADMIN 역할 필요

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| userId | Long | ✅ | 유저 ID |

### 1.3. 유저 정보 수정

관리자가 유저 정보를 수정합니다.

**HTTP Method**: `PUT`  
**URL**: `/api/v1/admin/users/{userId}`  
**Content-Type**: `application/json`  
**인증**: JWT 토큰 + ADMIN 역할 필요

**Request Body**:
```json
{
  "nickname": "수정된닉네임"
}
```

### 1.4. 유저 정보 삭제

관리자가 유저 정보를 삭제합니다.

**HTTP Method**: `DELETE`  
**URL**: `/api/v1/admin/users/{userId}`  
**인증**: JWT 토큰 + ADMIN 역할 필요

### 1.5. 유저 로그인 히스토리 조회

특정 유저의 로그인 히스토리를 페이지네이션으로 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/users/{userId}/login-history`  
**인증**: JWT 토큰 + ADMIN 역할 필요

**Query Parameters**:

| 파라미터 | 타입 | 필수 | 기본값 | 설명 |
|----------|------|------|--------|------|
| page | int | ❌ | 1 | 페이지 번호 (1부터 시작) |
| size | int | ❌ | 10 | 페이지 크기 |

---

## 2. 전문가 관리 API

### 2.1. 전문가 목록 조회

등록된 모든 전문가를 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/expert`  
**인증**: JWT 토큰 + ADMIN 역할 필요

### 2.2. 전문가 상세 조회

특정 전문가의 상세 정보를 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/expert/{expertId}`  
**인증**: JWT 토큰 + ADMIN 역할 필요

### 2.3. 전문가 상태 변경

관리자가 전문가의 승인 상태를 변경합니다.

**HTTP Method**: `PUT`  
**URL**: `/api/v1/admin/expert/{expertId}/status`  
**인증**: JWT 토큰 + ADMIN 역할 필요

**Query Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| status | String | ✅ | 변경할 상태 (PENDING, APPROVED, REJECTED, SUSPENDED) |

**Status 값**:
- `PENDING`: 대기 중
- `APPROVED`: 승인됨
- `REJECTED`: 거부됨
- `SUSPENDED`: 정지됨

### 2.4. 전문가 정보 수정

관리자가 전문가 정보를 수정합니다.

**HTTP Method**: `PUT`  
**URL**: `/api/v1/admin/expert/{expertId}`  
**Content-Type**: `application/json`  
**인증**: JWT 토큰 + ADMIN 역할 필요

### 2.5. 전문가 정보 삭제

관리자가 전문가 정보를 삭제합니다.

**HTTP Method**: `DELETE`  
**URL**: `/api/v1/admin/expert/{expertId}`  
**인증**: JWT 토큰 + ADMIN 역할 필요

---

## 3. 구인 구직 관리 API

### 3.1. 구인 정보 목록 조회

등록된 모든 구인 정보를 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/job-offer`  
**인증**: JWT 토큰 + ADMIN 역할 필요

### 3.2. 구인 정보 상세 조회

특정 구인 정보의 상세 내용을 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/job-offer/{offerId}`  
**인증**: JWT 토큰 + ADMIN 역할 필요

### 3.3. 구인 정보 상태 변경

관리자가 구인 정보의 승인 상태를 변경합니다.

**HTTP Method**: `PUT`  
**URL**: `/api/v1/admin/job-offer/{offerId}/status`  
**인증**: JWT 토큰 + ADMIN 역할 필요

**Query Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| status | String | ✅ | 변경할 상태 (PENDING, APPROVED, REJECTED, SUSPENDED) |

### 3.4. 구인 정보 수정

관리자가 구인 정보를 수정합니다.

**HTTP Method**: `PUT`  
**URL**: `/api/v1/admin/job-offer/{offerId}`  
**Content-Type**: `application/json`  
**인증**: JWT 토큰 + ADMIN 역할 필요

### 3.5. 구인 정보 삭제

관리자가 구인 정보를 삭제합니다.

**HTTP Method**: `DELETE`  
**URL**: `/api/v1/admin/job-offer/{offerId}`  
**인증**: JWT 토큰 + ADMIN 역할 필요

---

## 4. 베네핏 파트너 관리 API

### 4.1. 베네핏 파트너 목록 조회

등록된 모든 베네핏 파트너 정보를 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/partner`  
**인증**: JWT 토큰 + ADMIN 역할 필요

### 4.2. 베네핏 파트너 상세 조회

특정 베네핏 파트너의 상세 정보를 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/partner/{partnerId}`  
**인증**: JWT 토큰 + ADMIN 역할 필요

### 4.3. 베네핏 파트너 상태 변경

관리자가 베네핏 파트너의 승인 상태를 변경합니다.

**HTTP Method**: `PUT`  
**URL**: `/api/v1/admin/partner/{partnerId}/status`  
**인증**: JWT 토큰 + ADMIN 역할 필요

**Query Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| status | String | ✅ | 변경할 상태 (PENDING, APPROVED, REJECTED, SUSPENDED) |

### 4.4. 베네핏 파트너 정보 수정

관리자가 베네핏 파트너 정보를 수정합니다.

**HTTP Method**: `PUT`  
**URL**: `/api/v1/admin/partner/{partnerId}`  
**Content-Type**: `application/json`  
**인증**: JWT 토큰 + ADMIN 역할 필요

### 4.5. 베네핏 파트너 정보 삭제

관리자가 베네핏 파트너 정보를 삭제합니다.

**HTTP Method**: `DELETE`  
**URL**: `/api/v1/admin/partner/{partnerId}`  
**인증**: JWT 토큰 + ADMIN 역할 필요

---

## 5. 통계 API

### 5.1. 전체 통계 조회

유저, 전문가, 구인 구직, 베네핏 파트너의 전체 통계를 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/statistics`  
**인증**: JWT 토큰 + ADMIN 역할 필요

**응답 예시**:
```json
{
  "resultCode": "200",
  "msg": "전체 통계를 조회했습니다.",
  "data": {
    "totalUsers": 100,
    "totalExperts": 50,
    "totalJobOffers": 200,
    "totalPartners": 30
  }
}
```

### 5.2. 유저 통계 조회

유저 통계를 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/statistics/users`  
**인증**: JWT 토큰 + ADMIN 역할 필요

### 5.3. 전문가 통계 조회

전문가 상태별 통계 및 처리율을 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/statistics/experts`  
**인증**: JWT 토큰 + ADMIN 역할 필요

**응답 예시**:
```json
{
  "resultCode": "200",
  "msg": "전문가 통계를 조회했습니다.",
  "data": {
    "total": 50,
    "pending": 10,
    "approved": 30,
    "rejected": 5,
    "suspended": 5,
    "approvalRate": 60.0
  }
}
```

### 5.4. 구인 구직 통계 조회

구인 구직 상태별 통계 및 처리율을 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/statistics/job-offers`  
**인증**: JWT 토큰 + ADMIN 역할 필요

### 5.5. 베네핏 파트너 통계 조회

베네핏 파트너 상태별 통계 및 처리율을 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/statistics/partners`  
**인증**: JWT 토큰 + ADMIN 역할 필요

---
## 6. 서포터즈 API

### 6.1 전체 서포터즈 신청 목록 조회

등록된 모든 서포터즈 및 로컬 메이트의 신청 내역을 조회합니다.

**HTTP Method**: `GET`  
**URL**: `/api/v1/admin/supporters`  
**권한**: 관리자(`ROLE_ADMIN`) 

**응답 예시**:
```json
{
  "resultCode": "200",
  "msg": "신청 목록 조회 성공",
  "data": [
    {
      "id": 1,
      "name": "Jane Doe",
      "gender": "female",
      "university": "서울대학교",
      "major": "경영학",
      "email": "jane@example.com",
      "phoneNumber": "010-1234-5678",
      "nationality": "USA",
      "visaType": "D-2",
      "snsChannels": ["Instagram", "YouTube"],
      "followerCount": "1500",
      "status": "PENDING",
      "isOfficialSupporter": true,
      "createdAt": "2026-01-09T15:30:00",
      "categories": [
        { "id": 1, "name": "K-Food" }
      ]
    }
  ]
}
```

### 6.2 서포터즈 심사 (승인/거절)

특정  사용자의 서포터즈 신청 건에 대해 승인 또는 거절 처리를 수행합니다. 

심사 결과 상태와 함께 관리자 코멘트를 남길 수 있습니다.

**HTTP Method**: `PATCH`  
**URL**: `/api/v1/admin/supporters/{id}/evaluate`  
**권한**: 관리자(`ROLE_ADMIN`)

**응답 예시**
```json
{
"resultCode": "200",
"msg": "심사 결과가 성공적으로 반영되었습니다.",
"data": null
}
```

---

## 에러 코드

| 에러 코드 | HTTP 상태 | 설명 |
|-----------|-----------|------|
| 200 | OK | 요청 성공 |
| 400 | Bad Request | 잘못된 요청 데이터 |
| 401 | Unauthorized | 인증 실패 |
| 403 | Forbidden | 권한 없음 (ADMIN 역할 없음) |
| 404 | Not Found | 리소스를 찾을 수 없음 |

---

## 참고사항

1. **권한 확인**: 모든 관리자 API는 `@PreAuthorize("hasRole('ADMIN')")` 어노테이션으로 보호되어 있어, ADMIN 역할이 없는 사용자는 접근할 수 없습니다.

2. **상태 관리**: 전문가, 구인 구직, 베네핏 파트너는 상태 변경 API를 통해 승인/거부/정지 처리를 할 수 있습니다.

3. **통계**: 통계 API는 실시간으로 데이터를 집계하여 반환합니다.

4. **로그인 히스토리**: 관리자는 특정 유저의 로그인 히스토리를 페이지네이션으로 조회할 수 있습니다.

5. **데이터 수정**: 관리자는 모든 리소스의 정보를 수정할 수 있으며, 작성자 확인 없이 수정이 가능합니다.

