package com.mrpd.server.domain.popup.service;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.popup.entity.Popup;
import com.mrpd.server.domain.popup.repository.PopupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PopupService {
    private final PopupRepository popupRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public Popup createPopup(String title, String linkUrl, int order, boolean active, MultipartFile image) {
        String savedPath = fileStorageService.savePopupImage(image);
        
        Popup popup = Popup.builder()
                .title(title)
                .linkUrl(linkUrl)
                .displayOrder(order)
                .isActive(active)
                .imageUrl(savedPath)
                .build();
        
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