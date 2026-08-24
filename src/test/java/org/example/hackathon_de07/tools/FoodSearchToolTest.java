package org.example.hackathon_de07.tools;

import org.example.hackathon_de07.model.entity.FoodCategory;
import org.example.hackathon_de07.model.entity.FoodItem;
import org.example.hackathon_de07.repository.FoodCategoryRepository;
import org.example.hackathon_de07.repository.FoodItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class FoodSearchToolTest {

    private FoodItemRepository foodItemRepository;
    private FoodCategoryRepository foodCategoryRepository;
    private FoodSearchTool foodSearchTool;

    @BeforeEach
    void setUp() {
        foodItemRepository = Mockito.mock(FoodItemRepository.class);
        foodCategoryRepository = Mockito.mock(FoodCategoryRepository.class);
        foodSearchTool = new FoodSearchTool(foodItemRepository, foodCategoryRepository);
    }

    @Test
    void searchFoodByName_ReturnsMatchingFoodItems() {
        FoodCategory category = new FoodCategory(1L, "Món chính", "Desc");
        FoodItem item = new FoodItem(1L, "Phở bò", "Ngon", new BigDecimal("55000"), 20, null, category);

        when(foodItemRepository.findByNameContainingIgnoreCase("Phở")).thenReturn(List.of(item));

        List<FoodSearchTool.FoodItemInfo> result = foodSearchTool.searchFoodByName("Phở");

        assertEquals(1, result.size());
        assertEquals("Phở bò", result.get(0).name());
        assertEquals(new BigDecimal("55000"), result.get(0).price());
        assertEquals(20, result.get(0).stock());
        assertEquals("Món chính", result.get(0).category());
    }

    @Test
    void searchFoodByCategory_ReturnsCategoryFoodItems() {
        FoodCategory category = new FoodCategory(1L, "Khai vị", "Desc");
        FoodItem item = new FoodItem(2L, "Gỏi cuốn", "Tươi ngon", new BigDecimal("35000"), 30, null, category);

        when(foodItemRepository.findByCategoryNameIgnoreCase("Khai vị")).thenReturn(List.of(item));

        List<FoodSearchTool.FoodItemInfo> result = foodSearchTool.searchFoodByCategory("Khai vị");

        assertEquals(1, result.size());
        assertEquals("Gỏi cuốn", result.get(0).name());
        assertEquals("Khai vị", result.get(0).category());
    }
}
