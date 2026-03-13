package com.mrpd.server.domain.popup.service;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.popup.entity.Popup;
import com.mrpd.server.domain.popup.repository.PopupRepository;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PopupService {
    private final PopupRepository popupRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public Popup createPopup(
            String title, String linkUrl, int order, boolean active, MultipartFile image) {
        String savedPath = fileStorageService.savePopupImage(image);

        Popup popup =
                Popup.builder()
                        .title(title)
                        .linkUrl(linkUrl)
                        .displayOrder(order)
                        .isActive(active)
                        .imageUrl(savedPath)
                        .build();

        return popupRepository.save(popup);
    }

    @Transactional
    public Popup updatePopup(
            Long id, String title, String linkUrl, int order, boolean active, MultipartFile image) {
        Popup popup =
                popupRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.POPUP_NOT_FOUND));

        if (image != null && !image.isEmpty()) {
            if (popup.getImageUrl() != null) {
                fileStorageService.deletePopupImage(popup.getImageUrl());
            }
            String savedPath = fileStorageService.savePopupImage(image);
            popup.setImageUrl(savedPath);
        }

        popup.setTitle(title);
        popup.setLinkUrl(linkUrl);
        popup.setDisplayOrder(order);
        popup.setActive(active);

        return popupRepository.save(popup);
    }

    public List<Popup> getActivePopups() {
        List<Popup> popups = popupRepository.findAllByIsActiveTrueOrderByDisplayOrderAsc();
        return popups;
    }

    @Transactional
    public void deletePopup(Long id) {
        Popup popup = popupRepository.findById(id).orElseThrow();
        fileStorageService.deletePopupImage(popup.getImageUrl());
        popupRepository.delete(popup);
    }

    public List<Popup> getAllPopups() {
        return popupRepository.findAll();
    }
}
