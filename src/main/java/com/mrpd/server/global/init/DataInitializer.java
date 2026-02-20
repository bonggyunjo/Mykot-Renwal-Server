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
            List<Category> categories = List.of(
                Category.builder()
                        .code("FOOD_CAFE")
                        .name("맛집/카페")
                        .icon("🍱")
                        .sortOrder(1)
                        .build(),
                Category.builder()
                        .code("SHOPPING")
                        .name("쇼핑")
                        .icon("🛍️")
                        .sortOrder(2)
                        .build(),
                Category.builder()
                        .code("ACCOMMODATION")
                        .name("숙박")
                        .icon("🏨")
                        .sortOrder(3)
                        .build(),
                Category.builder()
                        .code("BEAUTY_WELLNESS")
                        .name("뷰티/웰니스")
                        .icon("💆")
                        .sortOrder(4)
                        .build()
            );

            categoryRepository.saveAll(categories);
            System.out.println("새로운 카테고리 데이터(4종)가 생성되었습니다.");
        }
    }
}
