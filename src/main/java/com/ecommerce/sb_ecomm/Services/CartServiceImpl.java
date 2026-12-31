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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final AuthUtil authUtil;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;
    private final ModelMapper modelMapper;


    @Override
    public CartDTO addProductToCart(Long productId, Integer quantity) {
        Cart cart = createCart();
        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product", "productId", productId));

        CartItem cartItem = cartItemRepository.findByCart_CartIdAndProduct_ProductId(
                cart.getCartId(),
                product.getProductId()
        );
        if (cartItem != null) {
            throw new ApiException("Product " + product.getProductName() + " already exists in the cart");
        }
        if (product.getQuantity() == 0) {
            throw new ApiException(product.getProductName() + " is not available");
        }
        if (product.getQuantity() < quantity) {
            throw new ApiException("Please make an order of the " + product.getProductName() + " " +
                    " less than or equal to the quantity " + product.getQuantity() + ".");
        }
        CartItem newCartItem = new CartItem();
        newCartItem.setProduct(product);
        newCartItem.setCart(cart);
        newCartItem.setProductPrice(product.getPrice());
        newCartItem.setDiscount(product.getDiscount());
        newCartItem.setQuantity(quantity);
        cartItemRepository.save(newCartItem);
        cart.getCartItems().add(newCartItem);
        product.setQuantity(product.getQuantity());
        cart.setTotalPrice(cart.getTotalPrice() + product.getSpecialPrice() * quantity);
        cartRepository.save(cart);
        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
        List<CartItem> cartItemList = cart.getCartItems();
        List<ProductDTO> productDTOStream = cartItemList
                .stream()
                .map(item -> {
                    ProductDTO map = modelMapper.map(item.getProduct(), ProductDTO.class);
                    map.setQuantity(item.getQuantity());
                    return map;
                }).toList();
        cartDTO.setProducts(productDTOStream);
        return cartDTO;
    }

    @Override
    public List<CartDTO> getAllCarts() {
        List<Cart> carts = cartRepository.findAll();
        if (carts.isEmpty()) {
            throw new ApiException("No cart exist");
        }
        List<CartDTO> cartDTOS = carts.stream()
                .map(cart -> {
                    CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
                    List<ProductDTO> productDTOS = cart.getCartItems()
                            .stream()
                            .map(cartItem ->
                            {
                                ProductDTO productDTO=modelMapper
                                        .map(cartItem.getProduct(),ProductDTO.class);
                                productDTO.setQuantity(cartItem.getQuantity());
                                return productDTO;
                            })
                            .toList();
                    cartDTO.setProducts(productDTOS);
                    return cartDTO;
                }).toList();
        return cartDTOS;
    }

    @Override
    public CartDTO getUserCart(String emailId, Long cartId) {

        Cart cart = cartRepository.findByCartIdAndUserEmail(cartId, emailId);

        if (cart == null) {
            throw new ResourceNotFoundException(
                    "Cart",
                    "cartId",
                    cartId
            );
        }

        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

        List<ProductDTO> productDTO = cart.getCartItems()
                .stream()
                .map(cartItem -> {
                    ProductDTO product = modelMapper.map(
                            cartItem.getProduct(),
                            ProductDTO.class
                    );

                    product.setQuantity(cartItem.getQuantity());

                    return product;
                })
                .toList();

        cartDTO.setProducts(productDTO);

        return cartDTO;
    }

    @Transactional
    @Override
    public CartDTO updateProductQuantityInCart(Long productId, Integer quantity) {

        String email = authUtil.loggedInEmail();

        Cart cart = cartRepository.findByUserEmail(email);

        if (cart == null) {
            throw new ResourceNotFoundException("Cart", "email", email);
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product", "productId", productId));

        CartItem cartItem = cartItemRepository
                .findByCart_CartIdAndProduct_ProductId(cart.getCartId(), productId);

        if (cartItem == null) {
            throw new ApiException("Product " + product.getProductName()
                    + " not available in the cart");
        }

        Integer newQuantity = cartItem.getQuantity() + quantity;

        if (newQuantity <= 0) {

            deleteProductFromCart(cart.getCartId(),productId);

        } else {
            if (product.getQuantity() < newQuantity) {
                throw new ApiException("Insufficient product stock");
            }

            cartItem.setProductPrice(product.getSpecialPrice());
            cartItem.setQuantity(newQuantity);
            cartItem.setDiscount(product.getDiscount());

            cart.setTotalPrice(
                    cart.getTotalPrice() +
                            (product.getSpecialPrice() * quantity)
            );

            cartItemRepository.save(cartItem);
        }

        cartRepository.save(cart);

        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

        List<ProductDTO> productDTOS = cart.getCartItems()
                .stream()
                .map(item -> {
                    ProductDTO productDTO = modelMapper.map(
                            item.getProduct(), ProductDTO.class
                    );

                    productDTO.setQuantity(item.getQuantity());

                    return productDTO;
                })
                .toList();

        cartDTO.setProducts(productDTOS);

        return cartDTO;
    }

    @Transactional
    @Override
    public String deleteProductFromCart(Long cartId, Long productId) {
        Cart cart=cartRepository.findById(cartId)
                .orElseThrow(()->
                        new ResourceNotFoundException("Cart","cartId",cartId));
        CartItem cartItem=cartItemRepository.findByCart_CartIdAndProduct_ProductId(cartId,productId);
        if(cartItem==null)
            throw new ResourceNotFoundException("Product","productId",productId);
        double itemTotal = cartItem.getProductPrice() * cartItem.getQuantity();
        cart.setTotalPrice(Math.max(0, cart.getTotalPrice() - itemTotal));
        cartItemRepository.deleteCartItemByProductIdAndCartId(cartId,productId);
        return "Product removed from cart successfully";
    }

    @Transactional
    @Override
    public void updateProductInCarts(Long cartId, Long productId) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart", "cartId", cartId));

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product", "productId", productId));

        CartItem cartItem = cartItemRepository
                .findByCart_CartIdAndProduct_ProductId(cartId, productId);

        if (cartItem == null) {
            throw new ApiException(
                    "Product " + product.getProductName() + " not available in the cart");
        }

        double oldSpecialPrice = cartItem.getProductPrice()
                - (cartItem.getProductPrice() * cartItem.getDiscount() / 100.0);

        double oldTotal = oldSpecialPrice * cartItem.getQuantity();

        cartItem.setProductPrice(product.getPrice());
        cartItem.setDiscount(product.getDiscount());

        double newTotal = product.getSpecialPrice() * cartItem.getQuantity();

        cart.setTotalPrice(cart.getTotalPrice() - oldTotal + newTotal);

        cartItemRepository.save(cartItem);
        cartRepository.save(cart);
    }

    private Cart createCart() {
        Cart userCart = cartRepository.findByUserEmail((authUtil.loggedInEmail()));
        if (userCart != null) {
            return userCart;
        }
        Cart cart = new Cart();
        cart.setTotalPrice(0.0);
        cart.setUser(authUtil.loggedInUser());
        return cartRepository.save(cart);
    }
}
