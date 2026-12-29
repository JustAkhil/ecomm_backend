package com.ecommerce.sb_ecomm.Services;

import com.ecommerce.sb_ecomm.payload.CartDTO;
import org.springframework.stereotype.Service;

public interface CartService {
    CartDTO addProductToCart(Long productId,Integer quantity);
}
