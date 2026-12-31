package com.ecommerce.sb_ecomm.Repository;

import com.ecommerce.sb_ecomm.Models.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CartRepository extends JpaRepository<Cart,Long> {

    Cart findByUserEmail(String email);

    Cart findByCartIdAndUserEmail(Long cartId, String emailId);

    @Query("SELECT c FROM Cart c JOIN FETCH c.cartItems ci JOIN FETCH ci.product p WHERE p.productId = ?1")
    List<Cart> findAllCartsByProductId(Long productId);
}
