package com.mrpd.server.domain.supporter.service;

import com.mrpd.server.domain.supporter.repository.LicenseMasterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component("supporterDataInitializer")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final SupporterService supporterService;
    private final LicenseMasterRepository licenseMasterRepository;

    @Override
    public void run(String... args) {
        if (licenseMasterRepository.count() == 0) {
            supporterService.syncLicenseMaster();
        }
    }
}
