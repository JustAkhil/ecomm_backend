package com.ecommerce.sb_ecomm.Repository;

import com.ecommerce.sb_ecomm.Models.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CartRepository extends JpaRepository<Cart,Long> {

    Cart findByUserEmail(String email);

    Cart findByCartIdAndUserEmail(Long cartId, String emailId);
}
