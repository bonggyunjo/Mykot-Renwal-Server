# 사용자(User) API 명세서

## 개요

사용자 관리 API입니다. 사용자 회원가입, 로그인, 로그아웃, 정보 수정, 아이디 찾기 기능을 제공합니다.

**Base URL**: `/api/v1/users`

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

## 1. 회원가입

새로운 사용자를 등록합니다. 프로필 이미지를 함께 업로드할 수 있습니다.

### 요청

**HTTP Method**: `POST`  
**URL**: `/api/v1/users/signup`  
**Content-Type**: `multipart/form-data`  
**인증**: 불필요

**Request Body** (multipart/form-data):

| 필드명          | 타입     | 필수 | 설명                     |
|--------------|--------|------|------------------------|
| accountId    | String | ✅ | 계정 ID (이메일 형식)         |
| password     | String | ✅ | 비밀번호                   |
| nickname     | String | ✅ | 닉네임                    |
| phone        | String | ✅ | 전화번호 (예:010-1234-1234) |
| language     | String | ❌ | 선호 언어 (예: "ko", "zh-CN", "en"). 기본값: "ko" |
| profileImage | File   | ❌ | 프로필 이미지 파일             |

**요청 예시** (multipart/form-data):
- `accountId`: "user@example.com"
- `password`: "password123"
- `nickname`: "사용자닉네임"
- `phone`: "010-1234-1234"
- `language`: "zh-CN"
- `profileImage`: [파일.jpg]

### 응답

**성공 응답 (201 Created)**:

```json
{
  "resultCode": "201",
  "msg": "회원가입이 완료되었습니다.",
  "data": {
    "id": 1,
    "accountId": "user@example.com",
    "nickname": "사용자닉네임",
    "language": "zh-CN",
    "profileImageUrl": "http://localhost:8090/api/v1/files/user/profile/user@example.com.jpg"
  }
}
```

**에러 응답**:

- **409 Conflict** (중복된 계정 ID):
```json
{
  "resultCode": "409",
  "msg": "이미 존재하는 계정 ID입니다."
}
```

- **409 Conflict** (중복된 이메일):
```json
{
  "resultCode": "409",
  "msg": "이미 가입된 이메일입니다."
}
```

- **400 Bad Request** (잘못된 요청 데이터):
```json
{
  "resultCode": "400",
  "msg": "잘못된 요청 데이터"
}
```

---

## 2. 로그인

사용자 인증을 수행하고 JWT 토큰을 발급합니다. 로그인 성공 시 쿠키에 토큰이 저장됩니다.

### 요청

**HTTP Method**: `POST`  
**URL**: `/api/v1/users/login`  
**Content-Type**: `application/json`  
**인증**: 불필요

**Request Body**:

```json
{
  "accountId": "user@example.com",
  "password": "password123"
}
```

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| accountId | String | ✅ | 계정 ID |
| password | String | ✅ | 비밀번호 |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "로그인에 성공했습니다.",
  "data": {
    "id": 1,
    "accountId": "user@example.com",
    "nickname": "사용자닉네임",
    "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ..."
  }
}
```
**참고**:accessToken 필드는 프론트엔드에서 토큰 만료 시간을 계산(자동 로그아웃 타이머 설정)하기 위해 제공됩니다. 실제 인증 요청 시에는 쿠키(httpOnly)를 통해 토큰이 전달됩니다.

**에러 응답**:

- **401 Unauthorized** (인증 실패):
```json
{
  "resultCode": "401",
  "msg": "계정 ID 또는 비밀번호가 올바르지 않습니다."
}
```

---

## 3. 로그아웃

로그인 상태를 종료하고 토큰 쿠키를 제거합니다.

### 요청

**HTTP Method**: `POST`  
**URL**: `/api/v1/users/logout`  
**인증**: JWT 토큰 필요

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "로그아웃되었습니다.",
  "data": null
}
```

---

## 4. 회원정보 수정

사용자 정보를 수정합니다. 프로필 이미지도 함께 수정할 수 있습니다.

### 요청

**HTTP Method**: `PATCH`  
**URL**: `/api/v1/users/me`  
**Content-Type**: `multipart/form-data`  
**인증**: JWT 토큰 필요

**Request Body** (multipart/form-data):

| 필드명          | 타입     | 필수 | 설명        |
|--------------|--------|------|-----------|
| nickname     | String | ❌ | 닉네임       |
| profileImage | File   | ❌ | 프로필 이미지 파일 |
| email        | String | ❌ | 변경할 이메일   |
| phone        | Strng  | ❌ | 변경할 전화번호  |
| language     | String | ❌ | 변경할 선호 언어 |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "회원정보가 수정되었습니다.",
  "data": {
    "id": 1,
    "accountId": "user1234",
    "nickname": "수정된닉네임",
    "email": "changed@test.com",
    "language": "zh-CN",
    "profile": "http://localhost:8090/api/v1/files/user/profile/user1234.jpg"
  }
}
```

**에러 응답**:

- **401 Unauthorized** (인증 실패):
```json
{
  "resultCode": "401",
  "msg": "인증에 실패했습니다."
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

## 5. 아이디 찾기

아이디 찾기는 다음 두 단계로 진행됩니다.
1. `/api/v1/auth/request-code`로 인증 코드를 발송합니다. (이때, **가입된 이메일인지 먼저 확인**합니다.)
2. `/api/v1/users/find-account-id`로 인증 코드를 검증하고 아이디를 조회합니다.

---

### 5-1. 인증 코드 발송

입력한 이메일로 6자리 인증 코드를 발송합니다. **단, 가입되지 않은 이메일인 경우 발송하지 않고 에러를 반환합니다.**

#### 요청

**HTTP Method**: `POST`  
**URL**: `/api/v1/auth/request-code`  
**Content-Type**: `application/json`  
**인증**: 불필요

**Request Body**:

```json
{
  "email": "user@example.com"
} 
```

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| email | String | ✅ | 이메일 주소 |

#### 응답

**성공 응답 (200 OK)**:
```json
{
  "resultCode": "200",
  "msg": "인증 메일이 발송되었습니다.",
  "data": null
}
```
**에러 응답**:

- 404 Not Found (가입되지 않은 이메일):
- Note: 불필요한 메일 발송을 방지하고 사용자에게 가입 여부를 알리기 위해, 등록되지 않은 이메일 요청 시 404 에러를 반환합니다.

```json
{
  "resultCode": "404",
  "msg": "해당 이메일로 등록된 사용자를 찾을 수 없습니다."
}
```

### 5-2. 아이디 조회 (코드 검증)
이메일로 받은 인증 코드를 검증하고, 일치할 경우 해당 회원의 아이디를 반환합니다.

#### 요청

**HTTP Method**: `POST`  
**URL**: `/api/v1/users/find-account-id`  
**Content-Type**: `application/json`  
**인증**: 불필요

**Request Body**
```json
{
"email": "user@example.com",
"code": "123456"
}
```
| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| email | String | ✅ | 이메일 주소 |
| code | String | ✅ | 인증 코드 |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "아이디를 찾았습니다.",
  "data": {
    "accountId": "userId"
  }
}
```

**에러 응답**:

- **400 Bad Request** (인증 코드 불일치 또는 만료):
```json
{
  "resultCode": "400",
  "msg": "인증 코드가 일치하지 않습니다."
}
```

- **404 Not Found** (사용자를 찾을 수 없음):
```json
{
  "resultCode": "404",
  "msg": "해당 이메일로 등록된 사용자를 찾을 수 없습니다."
}
```
## 6. 비밀번호 변경
로그인한 사용자의 비밀번호를 변경합니다. 현재 비밀번호를 검증한 후 일치하면 새 비밀번호로 업데이트합니다.

### 요청
**HTTP Method**: `PATCH`  
**URL**: `/api/v1/users/password`  
**Content-Type**: `application/json`  
**인증**: JWT 토큰 필요

**Request Body**:

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|------|------|
| currentPassword | String | ✅ | 현재 비밀번호 |
| newPassword | String | ✅ | 변경할 새 비밀번호 (영문, 숫자, 특수문자 포함 8~20자) |

### 응답
**성공 응답 (200 OK)**:
```json
{
  "resultCode": "200",
  "msg": "비밀번호가 성공적으로 변경되었습니다.",
  "data": null
}
```
**에러 응답**:
**400 Bad Request** (현재 비밀번호 불일치):
```json
{
  "resultCode": "400",
  "msg": "비밀번호가 일치하지 않습니다."
}
```

**400 Bad Request** (유효성 검사 실패):
```json
{
  "resultCode": "400",
  "msg": "비밀번호는 영문, 숫자, 특수문자를 포함하여 8~20자여야 합니다."
}
```
---

## 7. 중복 확인

회원가입 및 정보 수정 시 사용되는 고유 정보(아이디, 닉네임, 이메일)의 중복 여부를 확인합니다.

### 7-1. 아이디 중복 확인

**HTTP Method**: `GET`  
**URL**: `/api/v1/users/check-id`  
**인증**: 불필요

**Query Parameters**:

| 파라미터명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| accountId | String | ✅ | 확인할 아이디 |

**응답 (Body)**:
```json
{
  "resultCode": "200",
  "msg": "사용 가능한 아이디입니다.",
  "data": true
}
```

---

### 7-2. 닉네임 중복 확인

**HTTP Method**: `GET`  
**URL**: `/api/v1/users/check-nickname`  
**인증**: 불필요

**Query Parameters**:

| 파라미터명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| nickname | String | ✅ | 확인할 닉네임 |

**응답 (Body)**:
```json
{
  "resultCode": "200",
  "msg": "사용 가능한 닉네임입니다.",
  "data": true
}
```

---

### 7-3. 이메일 중복 확인

**HTTP Method**: `GET`  
**URL**: `/api/v1/users/check-email`  
**인증**: 불필요

**Query Parameters**:

| 파라미터명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| email | String | ✅ | 확인할 이메일 |

**응답 (Body)**:
```json
{
  "resultCode": "200",
  "msg": "사용 가능한 이메일입니다.",
  "data": true
}
```

---

## 8. 회원탈퇴

서비스 이용을 중단하고 회원을 탈퇴합니다. 사용자의 모든 정보가 삭제됩니다. (보안을 위해 현재 비밀번호 확인이 필요합니다.)

### 요청

**HTTP Method**: `DELETE`  
**URL**: `/api/v1/users/withdrawal`  
**Content-Type**: `application/json`  
**인증**: JWT 토큰 필요

**Request Body**:

| 필드명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| currentPassword | String | ✅ | 본인 확인을 위한 현재 비밀번호 |

**요청 예시**:
```json
{
  "currentPassword": "password123"
}
```
### 응답
**성공 응답 (200 OK)**:
```json
{
  "resultCode": "200",
  "msg": "회원탈퇴가 완료되었습니다.",
  "data": null
}
```
**에러 응답 (비밀번호 불일치)**:
```json
{
  "resultCode": "400",
  "msg": "비밀번호가 일치하지 않습니다."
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
| 404 | Not Found | 리소스를 찾을 수 없음 |

---

## 참고사항

1. **인증**: 로그인, 로그아웃, 회원정보 수정은 JWT 토큰이 필요합니다. 로그인 성공 시 쿠키에 토큰이 저장됩니다.

2. **아이디 찾기**: 아이디 찾기는 다음 단계로 진행됩니다:
   - `/api/v1/auth/request-code`로 인증 코드 발송 요청 (가입 여부 확인 포함)
   - 이메일로 받은 인증 코드 확인
   - `/api/v1/users/find-account-id`로 아이디 찾기 요청

3. **프로필 이미지**: 프로필 이미지는 `account_id.확장자` 형식으로 저장되며, URL 형식은 `/api/v1/files/user/profile/{filename}`입니다.

4. **로그인 이력**: 로그인 시도 시 로그인 이력이 자동으로 기록됩니다. (성공/실패 여부, IP 주소, User-Agent 등)

