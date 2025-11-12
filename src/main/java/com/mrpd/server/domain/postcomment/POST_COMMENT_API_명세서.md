# 게시글 댓글(PostComment) API 명세서

## 개요

게시글 댓글 관리 API입니다. 게시글 댓글의 생성, 조회, 수정, 삭제 기능을 제공하며, 작성자 확인 기능을 포함합니다.

**Base URL**: `/api/v1/post/comment`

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

## 1. 댓글 생성

새로운 댓글을 등록합니다.

### 요청

**HTTP Method**: `POST`  
**URL**: `/api/v1/post/comment/{postId}`  
**Content-Type**: `application/json`  
**인증**: JWT 토큰 필요

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| postId | Long | ✅ | 댓글을 작성할 게시글의 ID |

**Request Body**:

```json
{
  "comment": "댓글 내용"
}
```

**필드 명세**:

| 필드 | 타입 | 필수 | 설명 | 예시 |
|------|------|------|------|------|
| comment | String | ✅ | 댓글 내용 | "댓글 내용" |

### 응답

**성공 응답 (201 Created)**:

```json
{
  "resultCode": "201",
  "msg": "새로운 댓글이 생성되었습니다.",
  "data": {
    "id": 1,
    "comment": "댓글 내용",
    "author": "작성자 닉네임",
    "createdAt": "2024-01-01T10:00:00"
  }
}
```

**에러 응답**:

- **400 Bad Request** (유효성 검증 실패):
```json
{
  "resultCode": "400",
  "msg": "댓글 내용은 필수 입력 값입니다."
}
```

- **400 Bad Request** (욕설 포함):
```json
{
  "resultCode": "400",
  "msg": "댓글에 부적절한 단어가 포함되어 있습니다."
}
```

- **404 Not Found** (게시글을 찾을 수 없는 경우):
```json
{
  "resultCode": "404",
  "msg": "해당 아이디의 게시글을 찾을 수 없습니다."
}
```

---

## 2. 댓글 목록 조회

특정 게시글의 모든 댓글을 조회합니다. 최신순으로 정렬됩니다.

### 요청

**HTTP Method**: `GET`  
**URL**: `/api/v1/post/comment/{postId}`

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| postId | Long | ✅ | 조회할 게시글의 ID |

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "해당 게시글의 모든 댓글을 조회하였습니다.",
  "data": [
    {
      "id": 1,
      "comment": "댓글 내용",
      "author": "작성자 닉네임",
      "createdAt": "2024-01-01T10:00:00"
    },
    {
      "id": 2,
      "comment": "또 다른 댓글",
      "author": "다른 작성자",
      "createdAt": "2024-01-01T09:00:00"
    }
  ]
}
```

**필드 명세**:

| 필드 | 타입 | 설명 |
|------|------|------|
| id | Long | 댓글 ID |
| comment | String | 댓글 내용 |
| author | String | 작성자 닉네임 |
| createdAt | LocalDateTime | 생성 일시 |

**에러 응답 (404 Not Found)**:

```json
{
  "resultCode": "404",
  "msg": "해당 아이디의 게시글을 찾을 수 없습니다."
}
```

---

## 3. 댓글 수정

기존 댓글의 내용을 수정합니다. 작성자만 수정 가능합니다.

### 요청

**HTTP Method**: `PUT`  
**URL**: `/api/v1/post/comment/{postCommentId}`  
**Content-Type**: `application/json`  
**인증**: JWT 토큰 필요 (작성자 확인)

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| postCommentId | Long | ✅ | 수정할 댓글의 ID |

**Request Body**:

```json
{
  "comment": "수정된 댓글 내용"
}
```

### 응답

**성공 응답 (200 OK)**:

```json
{
  "resultCode": "200",
  "msg": "댓글이 업데이트 되었습니다.",
  "data": {
    "id": 1,
    "comment": "수정된 댓글 내용",
    "author": "작성자 닉네임",
    "createdAt": "2024-01-01T10:00:00"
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
  "msg": "해당 아이디의 게시글을 찾을 수 없습니다."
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

## 4. 댓글 삭제

특정 댓글을 삭제합니다. 작성자만 삭제 가능합니다.

### 요청

**HTTP Method**: `DELETE`  
**URL**: `/api/v1/post/comment/{postCommentId}`  
**인증**: JWT 토큰 필요 (작성자 확인)

**Path Parameters**:

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| postCommentId | Long | ✅ | 삭제할 댓글의 ID |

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
  "msg": "해당 아이디의 게시글을 찾을 수 없습니다."
}
```

---

## 에러 코드

| 에러 코드 | HTTP 상태 | 설명 |
|-----------|-----------|------|
| 200 | OK | 요청 성공 |
| 201 | Created | 리소스 생성 성공 |
| 204 | No Content | 삭제 성공 (응답 본문 없음) |
| 400 | Bad Request | 잘못된 요청 데이터 (유효성 검증 실패, 욕설 포함 등) |
| 401 | Unauthorized | 인증 실패 |
| 403 | Forbidden | 권한 없음 (작성자가 아님) |
| 404 | Not Found | 리소스를 찾을 수 없음 |

---

## 참고사항

1. **인증**: 댓글 생성, 수정, 삭제는 JWT 토큰이 필요합니다.
2. **권한**: 댓글 수정 및 삭제는 작성자만 가능합니다.
3. **정렬**: 댓글 목록은 최신순(createdAt DESC)으로 정렬됩니다.
4. **욕설 필터링**: 댓글 내용에 부적절한 단어가 포함되어 있으면 등록이 거부됩니다.
5. **게시글 연동**: 게시글 목록 조회 시 각 게시글의 최신 댓글 3개가 함께 반환됩니다.

