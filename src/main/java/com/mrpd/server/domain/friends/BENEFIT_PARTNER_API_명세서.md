# 프렌즈 API 명세서

## 개요

프렌즈 정보 관리 API입니다. 프렌즈 정보의 생성, 조회, 수정, 삭제 기능을 제공하며, 관리자 승인 기능을 포함합니다.

**Base URL**: `/api/v1/friends`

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

## 1. 프렌즈 정보 생성

새로운 프렌즈 정보를 등록합니다. 현재 로그인한 사용자가 프렌즈를 등록합니다.

### 요청

**HTTP Method**: `POST`  
**URL**: `/api/v1/friends`  
**Content-Type**: `application/json`  
**인증**: JWT 토큰 필요

**Request Body**:

```json
{
  "businessName": "상호명",
  "category": "FOOD",
  "contactNumber": "010-1234-5678",
  "city": "경상남도",
  "district": "김해시",
  "roadAddress": "공항로 123",
  "menus": [
    {
      "menuName": "대표 메뉴명",
      "price": 10000,
      "isMain": true
    }
  ]
}
```

**Multipart 파라미터 구성**:

| 필드명          | 타입          | 필수 | 설명 |
|--------------|-------------|----|------|
| request      | JSON (Blob) | ✅ | 아래 `request 객체 상세` 구조를 담은 데이터 |
| mainImage    | File        | ✅ | 매장 대표 이미지 파일 |
| detailImages | File[]      | ❌ | 매장 상세 이미지 파일 리스트 |
| menuImages   | File[]      | ❌ | 메뉴별 이미지 파일 리스트 |

**프렌즈 정보(request 객체) 상세 (JSON)**:

| 필드명              | 타입      | 필수 | 설명                                       |
|:-----------------|:--------|:---:|:-----------------------------------------|
| category         | String  | ✅ | 업종 (FOOD, RETAIL, SERVICE, MEDICAL, EDU) |
| businessName     | String  | ✅ | 상호명                                      |
| storeTagline     | String  | ❌ | 매장 한 줄 설명                                |
| contactNumber    | String  | ✅ | 연락처 (0551234567 형식)                      |
| businessHours    | String  | ✅ | 영업시간 (09001800 형식)                       |
| breakTime        | String  | ❌| 쉬는시간 (09001800 형식)                       |
| offDays          | String  | ❌| 휴무일                                      |
| city             | String  | ✅ | 시/도 (예: 경상남도)                            |
| district         | String  | ✅ | 구/군 (예: 김해시)                             |
| roadAddress      | String  | ✅ | 도로명 주소                                   |
| detailAddress    | String  | ❌ | 상세 주소                                    |
| subwayInfo       | String  | ❌ | 지하철 안내 정보                                |
| busInfo          | String  | ❌ | 버스 안내 정보                                 |
| parkingInfo      | String  | ❌ | 주차 안내 정보                                 |
| benefit          | String  | ❌ | 마이콧 회원 혜택 상세 내용                          |
| menus            | Array   | ✅ | 메뉴/서비스 항목 리스트 (아래 별도 표 참고)               |
| deletedPhotoIds| Array   | ❌ | (수정 시) 삭제할 상세 이미지 고유 ID 리스트              |

**menus 객체 상세 데이터**:

| 필드명             | 타입      | 필수 | 설명                            |
|:----------------|:--------|:--:|:------------------------------|
| menuId          |Long| ✅  | 메뉴 고유 ID                      |
| menuName        |String| ✅  | 메뉴/항목 명칭                      |
| price           |Number| ✅  | 가격 또는 수량                      |
| menuDescription |Boolean| ❌  | 상세 설명                         |
| isMain          |Boolean|  ❌  | 대표 메뉴 여부 (FOOD 카테고리만 해당)      |
| isHalal         |Boolean| ❌  | 할랄 여부 (FOOD 카테고리만 해당)         |
| isVeagan        |Boolean| ❌  | 비건 여부 (FOOD 카테고리만 해당)         |
| spicyLevel      |Boolean| ❌  | 맵기 단계 (0~3)                   |
| isPhotoDeleted  |Boolean|❌| (수정 시) 기존 메뉴 사진 삭제 여부         |
|hasNewPhoto|Boolean|❌| (수정 시) 새로운 메뉴 사진 업로드 여부       |
### 응답

**성공 응답 (201 Created)**:

```json
{
  "resultCode": "201",
  "msg": "마이콧 프렌즈 정보가 등록되었습니다.",
  "data": {
    "id": 1,
    "businessName": "상호명",
    "category": "FOOD",
    "roadAddress": "도로명 주소",
    "status": "pending",
    "createdAt": "2026-01-15T14:29:18"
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

## 2. 프랜즈 목록 조회

승인된 모든 프렌즈 정보를 조회합니다. Status가 APPROVED인 프렌즈만 조회됩니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/friends`  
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
      "category": "카테고리",
      "roadAddress": "주소",
      "photo": "매장 대표 사진",
      "storeTagline": "매장 설명",
      "status": "APPROVED"
    }
  ]
}
```

---

## 3. 프렌즈 상세 조회

특정 프렌즈의 상세 정보를 조회합니다. Status에 상관없이 모든 상태의 프렌즈를 조회할 수 있습니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/friends/{partnerId}`  
**인증**: 불필요

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| partnerId | Long | ✅ | 프랜즈 ID |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "베네핏 파트너 정보를 조회했습니다.",
  "data": {
    "id": 1,
    "userId": 1,
    "businessName": "상호명",
    "storeTagline": "매장 설명",
    "category": "카테고리",
    "contactNumber": "매장 번호",
    "businessHours": "영업 시간",
    "breakTime": "쉬는 시간",
    "offDays": "휴무일",
    "city": "시/도",
    "district": "구/군",
    "roadAddress": "도로명 주소",
    "detailAddress": "상세 주소",
    "subwayInfo": "지하철 안내 정보",
    "busInfo": "버스 안내 정보",
    "parkingInfo": "주차 안내 정보",
    "benefit": "마이콧 회원 혜택 정보",
    "photo": "매장 대표 이미지",
    "images": [
      {
        "id": 1,
        "imagePath": "매장 상세 이미지"
      }
    ],
    "menus": [
      {
        "id": 1,
        "menuName": "메뉴/서비스명",
        "price": "가격/수량",
        "menuDescription": "상세 설명",
        "photo": "메뉴 이미지",
        "main": "대표 메뉴",
        "halal": "할랄 메뉴",
        "vegan": "비건 메뉴",
        "spicyLevel": "맵기 단계"
      }
    ],
    "rating": "평균 별점",
    "status": "approved",
    "rejectionReason": "반려 메시지",
    "googleRating": "구글 리뷰 별점",
    "googleReviewCount": "구글 리뷰 갯수",
    "createdAt": "2026-01-15T14:00:38.985511"
  }
}
```

**에러 응답**:

- **404 Not Found**:
```json
{
  "resultCode": "404",
  "msg": "프랜즈 정보를 찾을 수 없습니다."
}
```

---

## 4. 프렌즈 정보 수정

기존 프렌즈 정보의 내용을 수정합니다. 작성자만 수정 가능하며, Status에 상관없이 모든 상태의 프렌즈를 수정할 수 있습니다.

### 요청

**HTTP Method**: `PUT`  
**URL**: `/api/v1/friends/{partnerId}`  
**Content-Type**: `multipart/form-data`  
**인증**: JWT 토큰 필요 (작성자 확인)

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| partnerId | Long | ✅ | 프랜즈 ID |

**Request Body**:

```json
{
  "businessName": "수정된 상호명",
  "category": "카테고리",
  "address": "주소",
  "phone": "010-1234-5678",
  "description": "설명"
}
```

모든 필드는 선택사항입니다.

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "정보가 성공적으로 수정되었습니다.",
  "data": {
    "id": 2,
    "businessName": "수정된 상호명",
    "category": "카테고리",
    "status": "approved",
    "modifiedAt": "2026-01-15T15:30:00"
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
  "msg": "프랜즈 정보를 찾을 수 없습니다."
}
```

---

## 5. 베네핏 파트너 정보 삭제

기존 베네핏 파트너 정보를 삭제합니다. 작성자만 삭제 가능합니다.

### 요청

**HTTP Method**: `DELETE`  
**URL**: `/api/v1/friends/{partnerId}`  
**인증**: JWT 토큰 필요 (작성자 확인)

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| partnerId | Long | ✅ | 프랜즈 ID |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "프랜즈 정보가 삭제되었습니다.",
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
  "msg": "프랜즈 정보를 찾을 수 없습니다."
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

1. **인증**: 프렌즈 정보 생성, 수정, 삭제는 JWT 토큰이 필요합니다.

2. **권한**: 프렌즈 정보 수정 및 삭제는 작성자만 가능합니다.

3. **상태 관리**: 프렌즈 정보는 생성 시 `PENDING` 상태로 등록되며, 관리자 승인 후 `APPROVED` 상태가 됩니다.

4. **목록 조회**: 목록 조회 API는 `APPROVED` 상태인 프렌즈만 반환합니다.

5. **상세 조회**: 상세 조회 API는 모든 상태의 프렌즈를 조회할 수 있습니다.

