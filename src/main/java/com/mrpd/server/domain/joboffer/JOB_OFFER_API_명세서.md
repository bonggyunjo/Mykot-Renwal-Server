# 구인 정보(JobOffer) API 명세서

## 개요

구인 정보 관리 API입니다. 구인 정보의 생성, 조회, 수정, 삭제 기능을 제공하며, 작성자 확인 기능을 포함합니다.

**Base URL**: `/api/v1/job-offer`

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

## 1. 구인 정보 생성

새로운 구인 정보를 등록합니다.

### 요청

**HTTP Method**: `POST`  
**URL**: `/api/v1/job-offer`  
**Content-Type**: `application/json`  
**인증**: JWT 토큰 필요

**Request Body**:

```json
{
  "companyName": "ABC 회사",
  "contactEmail": "contact@company.com",
  "region": "서울",
  "workType": "fulltime",
  "title": "백엔드 개발자 채용",
  "visaConditions": "영주권 또는 취업비자 소지자",
  "languageLevel": "영어 중급 이상",
  "content": "3년 이상의 백엔드 개발 경력을 보유한 개발자를 채용합니다.",
  "applyEmail": "apply@company.com",
  "applyLink": "https://company.com/apply"
}
```

**필드 명세**:

| 필드 | 타입 | 필수 | 설명 | 예시 |
|------|------|------|------|------|
| companyName | String | ✅ | 회사명 | "ABC 회사" |
| contactEmail | String | ✅ | 연락처 이메일 | "contact@company.com" |
| region | String | ✅ | 근무 지역 | "서울" |
| workType | String | ✅ | 근무 형태 | "fulltime", "contract", "parttime", "intern" |
| title | String | ✅ | 구인 제목 | "백엔드 개발자 채용" |
| visaConditions | String | ✅ | 비자 조건 | "영주권 또는 취업비자 소지자" |
| languageLevel | String | ✅ | 언어 수준 요구사항 | "영어 중급 이상" |
| content | String | ✅ | 구인 상세 내용 | "상세 내용..." |
| applyEmail | String | ❌ | 지원 이메일 | "apply@company.com" |
| applyLink | String | ❌ | 지원 링크 | "https://company.com/apply" |

### 응답

**성공 응답 (201 Created)**:

```json
{
  "resultCode": "201",
  "msg": "구인 정보가 등록되었습니다",
  "data": {
    "id": 1,
    "title": "백엔드 개발자 채용",
    "content": "3년 이상의 백엔드 개발 경력을 보유한 개발자를 채용합니다.",
    "created_at": "2024-01-01T10:00:00"
  }
}
```

**에러 응답 (400 Bad Request)**:

```json
{
  "resultCode": "400",
  "msg": "잘못된 요청 데이터"
}
```

---

## 2. 구인 정보 목록 조회

등록된 모든 구인 정보를 조회합니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/job-offer`

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "모든 구인 정보 조회에 성공하였습니다.",
  "data": [
    {
      "id": 1,
      "companyName": "ABC 회사",
      "contactEmail": "contact@company.com",
      "region": "서울",
      "workType": "정규직",
      "title": "백엔드 개발자 채용",
      "visaConditions": "영주권 또는 취업비자 소지자",
      "languageLevel": "영어 중급 이상",
      "content": "3년 이상의 백엔드 개발 경력을 보유한 개발자를 채용합니다.",
      "applyEmail": "apply@company.com",
      "applyLink": "https://company.com/apply",
      "createdAt": "2024-01-01T10:00:00",
      "viewCount": 10
    }
  ]
}
```

---

## 3. 구인 정보 상세 조회

특정 구인 정보의 상세 내용을 조회합니다. 조회 시 조회수가 자동으로 1 증가합니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/job-offer/{offerId}`

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| offerId | Long | ✅ | 구인 정보 ID |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "해당 구인 정보 조회에 성공하였습니다.",
  "data": {
    "id": 1,
    "companyName": "ABC 회사",
    "contactEmail": "contact@company.com",
    "region": "서울",
    "workType": "정규직",
    "title": "백엔드 개발자 채용",
    "visaConditions": "영주권 또는 취업비자 소지자",
    "languageLevel": "영어 중급 이상",
    "content": "3년 이상의 백엔드 개발 경력을 보유한 개발자를 채용합니다.",
    "applyEmail": "apply@company.com",
    "applyLink": "https://company.com/apply",
    "createdAt": "2024-01-01T10:00:00",
    "viewCount": 11
  }
}
```

**에러 응답 (404 Not Found)**:

```json
{
  "resultCode": "404",
  "msg": "해당 아이디로 구직 정보를 찾을 수 없습니다"
}
```

---

## 4. 구인 정보 수정

기존 구인 정보의 내용을 수정합니다. 작성자만 수정 가능합니다.

### 요청

**HTTP Method**: `PUT`  
**URL**: `/api/v1/job-offer/{offerId}`  
**Content-Type**: `application/json`  
**인증**: JWT 토큰 필요 (작성자 확인)

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| offerId | Long | ✅ | 구인 정보 ID |

**Request Body**: `CreateJobOfferRequest`와 동일

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "구인 정보 업데이트에 성공하였습니다.",
  "data": {
    "id": 1,
    "title": "수정된 제목",
    "region": "부산",
    "companyName": "XYZ 회사",
    "workType": "계약직",
    "languageLevel": "영어 고급 이상"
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
  "msg": "해당 아이디로 구직 정보를 찾을 수 없습니다"
}
```

- **400 Bad Request**:
```json
{
  "resultCode": "400",
  "msg": "잘못된 요청 데이터"
}
```

---

## 5. 구인 정보 삭제

특정 구인 정보를 삭제합니다. 작성자만 삭제 가능합니다.

### 요청

**HTTP Method**: `DELETE`  
**URL**: `/api/v1/job-offer/{offerId}`  
**인증**: JWT 토큰 필요 (작성자 확인)

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| offerId | Long | ✅ | 구인 정보 ID |

### 응답

**성공 응답 (204 No Content)**:

응답 본문 없음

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
  "msg": "해당 아이디로 구직 정보를 찾을 수 없습니다"
}
```

---

## 에러 코드

| 에러 코드 | HTTP 상태 | 설명 |
|-----------|-----------|------|
| 200 | OK | 요청 성공 |
| 201 | Created | 리소스 생성 성공 |
| 204 | No Content | 삭제 성공 (응답 본문 없음) |
| 400 | Bad Request | 잘못된 요청 데이터 (유효하지 않은 WorkType 등) |
| 401 | Unauthorized | 인증 실패 |
| 403 | Forbidden | 권한 없음 (작성자가 아님) |
| 404 | Not Found | 리소스를 찾을 수 없음 |

---

## 참고사항

1. **인증**: 구인 정보 생성, 수정, 삭제는 JWT 토큰이 필요합니다.
2. **권한**: 구인 정보 수정 및 삭제는 작성자만 가능합니다.
3. **조회수**: 구인 정보 상세 조회 시 조회수가 자동으로 1 증가합니다.
4. **근무 형태**: workType은 "fulltime", "contract", "parttime", "intern" 중 하나여야 합니다.
5. **정렬**: 목록 조회 시 정렬 순서는 구현에 따라 다를 수 있습니다.
