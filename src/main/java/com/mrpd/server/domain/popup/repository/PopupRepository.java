package com.mrpd.server.domain.popup.repository;

import com.mrpd.server.domain.popup.entity.Popup;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PopupRepository extends JpaRepository<Popup, Long> {
    List<Popup> findAllByIsActiveTrueOrderByDisplayOrderAsc();
}