package org.example.hackathon_de07.repository;

import org.example.hackathon_de07.model.entity.FoodItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {

    @Query("SELECT f FROM FoodItem f WHERE LOWER(f.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<FoodItem> findByNameContainingIgnoreCase(@Param("keyword") String keyword);

    @Query("SELECT f FROM FoodItem f WHERE LOWER(f.foodFoodCategory.name) = LOWER(:categoryName)")
    List<FoodItem> findByCategoryNameIgnoreCase(@Param("categoryName") String categoryName);

    @Query("SELECT f FROM FoodItem f WHERE f.stock > 0")
    List<FoodItem> findAllInStock();
}
