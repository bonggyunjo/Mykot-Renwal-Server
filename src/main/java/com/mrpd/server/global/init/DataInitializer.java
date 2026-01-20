package com.mrpd.server.global.init;

import com.mrpd.server.domain.supporter.entity.Category;
import com.mrpd.server.domain.supporter.repository.CategoryRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    @Override
    public void run(String... args) throws Exception {
        if (categoryRepository.count() == 0) {
            List<Category> categories =
                    List.of(
                            Category.builder()
                                    .code("FOOD")
                                    .name("맛집/탐방")
                                    .icon("🍱")
                                    .sortOrder(1)
                                    .build(),
                            Category.builder()
                                    .code("ADMIN")
                                    .name("행정/의료")
                                    .icon("🏥")
                                    .sortOrder(2)
                                    .build(),
                            Category.builder()
                                    .code("CAMPUS")
                                    .name("대학교 투어")
                                    .icon("🎓")
                                    .sortOrder(3)
                                    .build(),
                            Category.builder()
                                    .code("CULTURE")
                                    .name("문화/레저")
                                    .icon("💃")
                                    .sortOrder(4)
                                    .build());

            categoryRepository.saveAll(categories);
            System.out.println("초기 카테고리 데이터가 생성되었습니다.");
        } else {
            System.out.println("ℹ카테고리 데이터가 이미 존재하여 초기화를 건너뜁니다.");
        }
    }
}
