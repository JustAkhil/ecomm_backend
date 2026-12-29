package com.ecommerce.sb_ecomm.Services;

import com.ecommerce.sb_ecomm.Exceptions.ApiException;
import com.ecommerce.sb_ecomm.Exceptions.ResourceNotFoundException;
import com.ecommerce.sb_ecomm.Models.Cart;
import com.ecommerce.sb_ecomm.Models.CartItem;
import com.ecommerce.sb_ecomm.Models.Product;
import com.ecommerce.sb_ecomm.Repository.CartItemRepository;
import com.ecommerce.sb_ecomm.Repository.CartRepository;
import com.ecommerce.sb_ecomm.Repository.ProductRepository;
import com.ecommerce.sb_ecomm.payload.CartDTO;
import com.ecommerce.sb_ecomm.payload.ProductDTO;
import com.ecommerce.sb_ecomm.utils.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService{

    private final CartRepository cartRepository;
    private final AuthUtil authUtil;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;
    private final ModelMapper modelMapper;



    @Override
    public CartDTO addProductToCart(Long productId, Integer quantity) {
        Cart cart=createCart();
        Product product=productRepository.findById(productId)
                .orElseThrow(()->
                        new ResourceNotFoundException("Product","productId",productId));

        CartItem cartItem=cartItemRepository.findByCart_CartIdAndProduct_ProductId(
                cart.getCartId(),
                product.getProductId()
        );
        if(cartItem !=null){
            throw new ApiException("Product "+product.getProductName()+" already exists in the cart");
        }
        if(product.getQuantity()==0){
            throw new ApiException(product.getProductName()+" is not available");
        }
        if(product.getQuantity()<quantity) {
            throw new ApiException("Please make an order of the " + product.getProductName() + " " +
                    " less than or equal to the quantity " + product.getQuantity() + ".");
        }
            CartItem newCartItem=new CartItem();
            newCartItem.setProduct(product);
            newCartItem.setCart(cart);
            newCartItem.setProductPrice(product.getPrice());
            newCartItem.setDiscount(product.getDiscount());
            newCartItem.setQuantity(quantity);
            cartItemRepository.save(newCartItem);
            product.setQuantity(product.getQuantity());
            cart.setTotalPrice(cart.getTotalPrice()+product.getSpecialPrice()*quantity);
            cartRepository.save(cart);
            CartDTO cartDTO=modelMapper.map(cart,CartDTO.class);
            List<CartItem> cartItemList=cart.getCartItems();
            List<ProductDTO>productDTOStream=cartItemList
                    .stream()
                    .map(item->{
                        ProductDTO map=modelMapper.map(item.getProduct(), ProductDTO.class);
                        map.setQuantity(item.getQuantity());
                        return map;
                    }).toList();
            cartDTO.setProducts(productDTOStream);
            return cartDTO;
    }

    private Cart createCart(){
        Cart userCart=cartRepository.findByUserEmail((authUtil.loggedInEmail()));
        if(userCart !=null){
            return userCart;
        }
        Cart cart=new Cart();
        cart.setTotalPrice(0.0);
        cart.setUser(authUtil.loggedInUser());
        return cartRepository.save(cart);
    }
}
