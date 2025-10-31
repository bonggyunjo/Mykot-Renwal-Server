package com.mrpd.server.domain.bookmark.repository;

import com.mrpd.server.domain.bookmark.entity.BookMark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 북마크(BookMark) 엔티티에 대한 데이터베이스 접근을 처리하는 리포지토리 인터페이스
 * JPA를 통해 북마크 정보의 기본 CRUD 작업을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Repository
public interface BookMarkRepository extends JpaRepository<BookMark, Long> {
}
