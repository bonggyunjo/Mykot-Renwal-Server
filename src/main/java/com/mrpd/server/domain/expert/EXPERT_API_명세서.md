# 전문가(Expert) API 명세서

## 개요

전문가 정보 관리 API입니다. 전문가 정보의 생성, 조회, 수정, 삭제 기능을 제공하며, 관리자 승인 기능을 포함합니다.

**Base URL**: `/api/v1/expert`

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

## 1. 전문가 정보 생성

새로운 전문가 정보를 등록합니다. 현재 로그인한 사용자가 전문가로 등록됩니다.

### 요청

**HTTP Method**: `POST`  
**URL**: `/api/v1/expert`  
**Content-Type**: `multipart/form-data`  
**인증**: JWT 토큰 필요

**Request Body** (multipart/form-data):

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| name | String | ✅ | 이름/상호명 |
| email | String | ✅ | 이메일 주소 |
| phone | String | ✅ | 전화번호 |
| website | String | ❌ | 웹사이트 주소 |
| city | String | ✅ | 소재 지역 |
| bio | String | ✅ | 소개/경력 내용 |
| hours | String | ✅ | 영업 시간 |
| timezone | String | ✅ | 시간대 정보 |
| region | String | ✅ | 서비스 가능 지역대 |
| meet | String | ✅ | 미팅 방식 |
| policy | String | ✅ | 취소/환불/유의사항 정책 |
| visibility | Visibility | ✅ | 공개 여부 설정 (PUBLIC, PRIVATE) |
| specialty | Specialty | ✅ | 전문 분야 |
| documentImages | File[] | ❌ | 증명 서류 이미지 파일 목록 |

**Visibility 값**:
- `PUBLIC`: 공개
- `PRIVATE`: 비공개

**Specialty 값**:
- 전문 분야 열거형 값

### 응답

**성공 응답 (201 Created)**:

```json
{
  "resultCode": "201",
  "msg": "전문가 정보가 생성되었습니다.",
  "data": {
    "id": 1,
    "name": "전문가 이름",
    "email": "expert@example.com",
    "phone": "010-1234-5678",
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

## 2. 전문가 목록 조회

등록된 모든 전문가 정보를 조회합니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/expert`  
**인증**: 불필요

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "전문가 목록을 조회했습니다.",
  "data": [
    {
      "id": 1,
      "name": "전문가 이름",
      "email": "expert@example.com",
      "phone": "010-1234-5678",
      "city": "서울",
      "specialty": "전문분야",
      "status": "APPROVED",
      "visibility": "PUBLIC"
    }
  ]
}
```

---

## 3. 전문가 상세 조회

특정 전문가의 상세 정보를 조회합니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/expert/{expertId}`  
**인증**: 불필요

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| expertId | Long | ✅ | 전문가 ID |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "전문가 정보를 조회했습니다.",
  "data": {
    "id": 1,
    "name": "전문가 이름",
    "email": "expert@example.com",
    "phone": "010-1234-5678",
    "website": "https://example.com",
    "city": "서울",
    "bio": "소개/경력 내용",
    "hours": "09:00 - 18:00",
    "timezone": "Asia/Seoul",
    "region": "서울, 경기",
    "meet": "온라인, 오프라인",
    "policy": "취소/환불/유의사항 정책",
    "visibility": "PUBLIC",
    "specialty": "전문분야",
    "status": "APPROVED",
    "documentImageUrls": [
      "http://localhost:8090/api/v1/files/expert-documents/2024/01/uuid_filename.jpg"
    ],
    "createdAt": "2024-01-01T10:00:00"
  }
}
```

**에러 응답**:

- **404 Not Found**:
```json
{
  "resultCode": "404",
  "msg": "전문가 정보를 찾을 수 없습니다."
}
```

---

## 4. 전문가 정보 수정

기존 전문가 정보의 내용을 수정합니다. 작성자만 수정 가능합니다.

### 요청

**HTTP Method**: `PUT`  
**URL**: `/api/v1/expert/{expertId}`  
**Content-Type**: `multipart/form-data`  
**인증**: JWT 토큰 필요 (작성자 확인)

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| expertId | Long | ✅ | 전문가 ID |

**Request Body** (multipart/form-data):

모든 필드는 선택사항이며, 전송한 필드만 수정됩니다.

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| name | String | ❌ | 이름/상호명 |
| email | String | ❌ | 이메일 주소 |
| phone | String | ❌ | 전화번호 |
| website | String | ❌ | 웹사이트 주소 |
| city | String | ❌ | 소재 지역 |
| bio | String | ❌ | 소개/경력 내용 |
| hours | String | ❌ | 영업 시간 |
| timezone | String | ❌ | 시간대 정보 |
| region | String | ❌ | 서비스 가능 지역대 |
| meet | String | ❌ | 미팅 방식 |
| policy | String | ❌ | 취소/환불/유의사항 정책 |
| visibility | Visibility | ❌ | 공개 여부 설정 |
| specialty | Specialty | ❌ | 전문 분야 |
| documentImages | File[] | ❌ | 증명 서류 이미지 파일 목록 (기존 이미지는 삭제됨) |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "전문가 정보가 수정되었습니다.",
  "data": {
    "id": 1,
    "name": "수정된 이름",
    "email": "expert@example.com",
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
  "msg": "전문가 정보를 찾을 수 없습니다."
}
```

---

## 5. 전문가 정보 삭제

기존 전문가 정보를 삭제합니다. 작성자만 삭제 가능합니다.

### 요청

**HTTP Method**: `DELETE`  
**URL**: `/api/v1/expert/{expertId}`  
**인증**: JWT 토큰 필요 (작성자 확인)

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| expertId | Long | ✅ | 전문가 ID |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "전문가 정보가 삭제되었습니다.",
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
  "msg": "전문가 정보를 찾을 수 없습니다."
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

1. **인증**: 전문가 정보 생성, 수정, 삭제는 JWT 토큰이 필요합니다.

2. **권한**: 전문가 정보 수정 및 삭제는 작성자만 가능합니다.

3. **상태 관리**: 전문가 정보는 생성 시 `PENDING` 상태로 등록되며, 관리자 승인 후 `APPROVED` 상태가 됩니다.

4. **증명 서류**: 전문가 등록 시 증명 서류 이미지를 업로드할 수 있으며, 수정 시 기존 이미지는 삭제되고 새로운 이미지로 교체됩니다.

5. **공개 여부**: `visibility`가 `PRIVATE`인 경우 목록 조회에서 제외될 수 있습니다.

6. **파일 접근**: 증명 서류 이미지는 다음 URL 형식으로 접근할 수 있습니다:
   - `http://localhost:8090/api/v1/files/expert-documents/{year}/{month}/{filename}`

