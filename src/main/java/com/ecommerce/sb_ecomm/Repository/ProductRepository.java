package com.ecommerce.sb_ecomm.Repository;

import com.ecommerce.sb_ecomm.Models.Category;
import com.ecommerce.sb_ecomm.Models.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>{
    List<Product> findByCategoryOrderByPriceAsc(Category category);

    List<Product> findByProductNameLikeIgnoreCase(String keyword);
}
