package com.ecommerce.sb_ecomm.Repository;

import com.ecommerce.sb_ecomm.Models.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem,Long> {
    CartItem findByCart_CartIdAndProduct_ProductId(Long cartId, Long productId);
}
