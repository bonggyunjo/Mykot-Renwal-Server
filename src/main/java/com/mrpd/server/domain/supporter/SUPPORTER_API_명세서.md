# 서포터즈 및 로컬 메이트 API 명세서 (SUPPORTER API)

## 1. 개요
본 도메인은 사용자의 **로컬 메이트(Local Mate)** 등록 및 **공식 서포터즈(Official Supporter)** 신청, 그리고 관리자의 **심사 및 목록 관리** 기능을 담당합니다. 모든 신청 데이터는 `PENDING` 상태로 생성되며, 관리자의 승인(`APPROVED`) 후 서비스 목록에 노출됩니다.

---

## 2. 사용자 API (User API)

### 2.1. 로컬 메이트 및 서포터즈 신청
- **URL:** `POST /api/v1/supporters/apply`
- **권한:** 로그인된 사용자 (`ROLE_USER`)
- **설명:** 사용자가 로컬 메이트 프로필 정보를 입력하고 신청을 완료합니다.

#### 요청 파라미터 (Request Body)
| 필드명 | 타입 | 필수 | 설명 |
| :--- | :--- | :---: | :--- |
| `name` | String | O | 신청자 성명 |
| `isApplyingForSupporter`| Boolean | O | 공식 서포터즈 신청 여부 (`true`/`false`) |
| `categoryIds` | List<Long> | O | 관심 카테고리 ID 리스트 |
| `motivation` | String | O | 지원 동기 및 포부 |
| (기타 프로필 정보) | - | O | 국적, 대학교, SNS 정보 등 (`SupporterRequest` 참조) |

---

### 2.2. 승인된 로컬 메이트 목록 조회
- **URL:** `GET /api/v1/supporters/mates`
- **권한:** 전체 공개 (로그인 불필요)
- **설명:** 상태가 `APPROVED`인 로컬 메이트 목록을 조회하며, 검색어 필터링을 지원합니다.

#### 쿼리 파라미터 (Query Params)
| 필드명 | 타입 | 필수 | 설명 |
| :--- | :--- | :---: | :--- |
| `search` | String | X | 이름 또는 국적 검색어 |

---

### 2.3. 전체 카테고리 목록 조회
- **URL:** `GET /api/v1/supporters/categories`
- **권한:** 전체 공개
- **설명:** 등록 폼이나 필터 바에서 사용할 전체 카테고리 목록을 조회합니다.

---

## 3. 관리자 API (Admin API)

### 3.1. 전체 서포터즈 신청 목록 조회
- **URL:** `GET /api/v1/admin/supporters`
- **권한:** 관리자 전용 (`ROLE_ADMIN`)
- **설명:** 모든 사용자의 서포터즈 신청 목록을 조회하며, 상태별 필터링이 가능합니다.

#### 쿼리 파라미터 (Query Params)
| 필드명 | 타입 | 필수 | 설명 |
| :--- | :--- | :---: | :--- |
| `status` | Status | X | 신청 상태 필터 (`PENDING`, `APPROVED`, `REJECTED`) |

---

### 3.2. 서포터즈 신청 심사 (승인/거절)
- **URL:** `PATCH /api/v1/admin/supporters/{id}/evaluate`
- **권한:** 관리자 전용 (`ROLE_ADMIN`)
- **설명:** 특정 신청 건에 대해 승인 또는 거절 처리를 하고 관리자 코멘트를 남깁니다.

#### 요청 파라미터 (Request Body)
| 필드명 | 타입 | 필수 | 설명 |
| :--- | :--- | :---: | :--- |
| `status` | Status | O | 변경할 상태 (`APPROVED` 또는 `REJECTED`) |
| `comment` | String | X | 심사 사유 또는 관리자 코멘트 |

---

## 4. 공통 응답 구조 (RsData)
```json
{
  "resultCode": "200",
  "msg": "성공 메시지",
  "data": { ... }
}