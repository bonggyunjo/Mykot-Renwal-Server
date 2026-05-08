package com.mrpd.server.domain.search.service;

import com.mrpd.server.domain.friends.repository.BenefitPartnerRepository;
import com.mrpd.server.domain.localroute.repository.RouteRepository;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.search.entity.IntegratedSearch;
import com.mrpd.server.domain.search.repository.IntegratedSearchRepository;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IntegratedSearchService {
    private final IntegratedSearchRepository searchRepository;
    private final PostRepository postRepository;
    private final SupporterRepository supporterRepository;
    private final RouteRepository routeRepository;
    private final BenefitPartnerRepository benefitPartnerRepository;

    @Transactional
    public void syncAllData() {
        searchRepository.deleteAllInBatch();
        List<IntegratedSearch> searchList = new ArrayList<>();

        postRepository.findAll().forEach(post -> searchList.add(IntegratedSearch.from(post)));
        routeRepository.findAll().forEach(route -> searchList.add(IntegratedSearch.from(route)));
        supporterRepository.findAll().forEach(s -> searchList.add(IntegratedSearch.from(s)));
        benefitPartnerRepository.findAll().forEach(b -> searchList.add(IntegratedSearch.from(b)));

        searchRepository.saveAll(searchList);
    }
}
