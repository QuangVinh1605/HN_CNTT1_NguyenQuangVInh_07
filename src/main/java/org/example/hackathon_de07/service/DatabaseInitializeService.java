package org.example.hackathon_de07.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hackathon_de07.model.entity.*;
import org.example.hackathon_de07.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DatabaseInitializeService {

    private final FoodCategoryRepository foodCategoryRepository;
    private final FoodItemRepository foodItemRepository;
    private final DinerRepository dinerRepository;

    @PostConstruct
    public void initializeDatabase() {
        if (foodCategoryRepository.count() == 0) {
            System.out.println("Initializing FoodHub menu data...");
            FoodCategory c1 = foodCategoryRepository.save(new FoodCategory(null, "Khai vị", "Các món khai vị nhẹ nhàng, kích thích vị giác"));
            FoodCategory c2 = foodCategoryRepository.save(new FoodCategory(null, "Món chính", "Các món ăn chính đậm đà, hương vị truyền thống"));
            FoodCategory c3 = foodCategoryRepository.save(new FoodCategory(null, "Đồ uống", "Thức uống giải khát và tráng miệng"));

            foodItemRepository.saveAll(List.of(
                new FoodItem(null, "Gỏi cuốn", "Gỏi cuốn tôm thịt tươi ngon kèm mắm nêm", new BigDecimal("35000"), 30, null, c1),
                new FoodItem(null, "Chả giò hải sản", "Chả giò hải sản chiên giòn rụm", new BigDecimal("45000"), 25, null, c1),
                new FoodItem(null, "Phở bò", "Phở bò gia truyền Hà Nội với nước dùng đậm đà", new BigDecimal("55000"), 20, null, c2),
                new FoodItem(null, "Bún chả", "Bún chả nướng than hoa Hà Nội kèm nước chấm đậm đà", new BigDecimal("50000"), 15, null, c2),
                new FoodItem(null, "Trà đá", "Trà đá mát lạnh giải khát", new BigDecimal("5000"), 100, null, c3),
                new FoodItem(null, "Cà phê sữa đá", "Cà phê pha phin truyền thống chuẩn vị", new BigDecimal("25000"), 50, null, c3)
            ));

            dinerRepository.saveAll(List.of(
                new Diner(null, "Nguyễn Văn A", "0901234567", "a@example.com", "Hà Nội"),
                new Diner(null, "Trần Thị B", "0912345678", "b@example.com", "TP. Hồ Chí Minh")
            ));
        }
    }
}
