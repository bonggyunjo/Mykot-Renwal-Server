package com.mrpd.server.domain.popup.repository;

import com.mrpd.server.domain.popup.entity.Popup;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PopupRepository extends JpaRepository<Popup, Long> {
    List<Popup> findAllByIsActiveTrueOrderByDisplayOrderAsc();
}
