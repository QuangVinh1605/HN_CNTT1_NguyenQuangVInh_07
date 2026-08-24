package org.example.hackathon_de07.tools;

import org.example.hackathon_de07.model.entity.FoodItem;
import org.example.hackathon_de07.repository.FoodCategoryRepository;
import org.example.hackathon_de07.repository.FoodItemRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class FoodSearchTool {

    private final FoodItemRepository foodItemRepository;
    private final FoodCategoryRepository foodCategoryRepository;

    public FoodSearchTool(FoodItemRepository foodItemRepository, FoodCategoryRepository foodCategoryRepository) {
        this.foodItemRepository = foodItemRepository;
        this.foodCategoryRepository = foodCategoryRepository;
    }

    @Tool(name = "searchFoodByName", description = "Dùng khi khách hỏi về một món ăn cụ thể hoặc tên/từ khóa món ăn, bao gồm hỏi món đó có bán hay không, giá bao nhiêu hoặc còn tồn kho hay không.")
    public List<FoodItemInfo> searchFoodByName(@ToolParam(description = "Từ khóa tên món ăn cần tìm kiếm (ví dụ: Phở, Bún chả)") String keyword) {
        if (keyword == null || keyword.trim().isEmpty() || keyword.equalsIgnoreCase("tất cả") || keyword.equalsIgnoreCase("all")) {
            return foodItemRepository.findAll().stream().map(this::toFoodItemInfo).collect(Collectors.toList());
        }
        List<FoodItem> items = foodItemRepository.findByNameContainingIgnoreCase(keyword.trim());
        if (items.isEmpty() && (keyword.toLowerCase().contains("còn") || keyword.toLowerCase().contains("hàng") || keyword.toLowerCase().contains("tồn"))) {
            items = foodItemRepository.findAllInStock();
        }
        return items.stream()
                .map(this::toFoodItemInfo)
                .collect(Collectors.toList());
    }

    @Tool(name = "searchFoodByCategory", description = "Dùng khi khách hỏi danh sách món theo một danh mục như khai vị, món chính, đồ uống hoặc một category cụ thể.")
    public List<FoodItemInfo> searchFoodByCategory(@ToolParam(description = "Tên danh mục món ăn (ví dụ: Khai vị, Món chính, Đồ uống)") String foodCategoryName) {
        String catName = foodCategoryName != null ? foodCategoryName.trim() : "";
        List<FoodItem> items = foodItemRepository.findByCategoryNameIgnoreCase(catName);
        if (items.isEmpty()) {
            items = foodItemRepository.findAll().stream()
                    .filter(i -> i.getFoodFoodCategory() != null &&
                            i.getFoodFoodCategory().getName().toLowerCase().contains(catName.toLowerCase()))
                    .collect(Collectors.toList());
        }
        return items.stream()
                .map(this::toFoodItemInfo)
                .collect(Collectors.toList());
    }

    private FoodItemInfo toFoodItemInfo(FoodItem item) {
        return new FoodItemInfo(
                item.getName(),
                item.getPrice(),
                item.getStock(),
                item.getFoodFoodCategory() != null ? item.getFoodFoodCategory().getName() : "N/A"
        );
    }

    public record FoodItemInfo(
            String name,
            java.math.BigDecimal price,
            Integer stock,
            String category
    ) {}
}