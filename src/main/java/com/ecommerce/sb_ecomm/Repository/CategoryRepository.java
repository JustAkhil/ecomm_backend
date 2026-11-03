package com.ecommerce.sb_ecomm.Repository;

import com.ecommerce.sb_ecomm.Models.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByCategoryName(String categoryName);
}
