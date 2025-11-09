package com.hcmute.clothingstore.service.impl;

import com.hcmute.clothingstore.dto.request.CartItemAddedDTO;
import com.hcmute.clothingstore.dto.response.CartItemResponse;
import com.hcmute.clothingstore.entity.*;
import com.hcmute.clothingstore.exception.APIException;
import com.hcmute.clothingstore.exception.BadRequestException;
import com.hcmute.clothingstore.exception.ResourceNotFoundException;
import com.hcmute.clothingstore.jwt.JwtUtil;
import com.hcmute.clothingstore.repository.CartRepository;
import com.hcmute.clothingstore.repository.ProductVariantRepository;
import com.hcmute.clothingstore.repository.UserRepository;
import com.hcmute.clothingstore.service.interfaces.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {


    @Autowired
    private UserRepository userRepository;


    @Autowired
    private PromotionServiceImpl promotionService;

    @Autowired
    private ProductVariantRepository productVariantRepository;

    @Autowired
    private CartRepository cartRepository;

    @Override
    public void addToCart(CartItemAddedDTO cartItemAddedDTO) {
        String email =JwtUtil.getCurrentUserLogin().orElseThrow(() -> new BadRequestException("User is not logged in"));
        Long id = cartItemAddedDTO.getProductVariantId();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User","Email",email));
        ProductVariant productVariant = productVariantRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Cart Item","id",id));


        if(productVariant.getQuantity() < cartItemAddedDTO.getQuantity()){
            throw new BadRequestException("The quantity of product is not enough");
        }

        Cart cart= user.getCustomerAccount().getCart();

        if(cart == null){
            cart= new Cart();
            CustomerAccount customerAccount = user.getCustomerAccount();
            cart.setCustomer(customerAccount);
            cart.setCartItems(new ArrayList<>());
            customerAccount.setCart(cart);
        }

        Optional<CartItem> existingCartItem = cart.getCartItems().stream()
                .filter(item -> item.getProductVariant().getId().equals(cartItemAddedDTO.getProductVariantId())).findFirst();

        if(existingCartItem != null){
            CartItem cartItem = existingCartItem.get();
            int newQuantity = cartItem.getQuantity() + cartItemAddedDTO.getQuantity();
            if(newQuantity > productVariant.getQuantity()){
                throw new BadRequestException("The quantity of product is not enough");
            }
            cartItem.setQuantity(newQuantity);
        }else{
            CartItem cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setQuantity(cartItemAddedDTO.getQuantity());
            cartItem.setProductVariant(productVariant);
            cart.getCartItems().add(cartItem);

        }
        cartRepository.save(cart);
    }

    @Override
    public List<CartItemResponse> getCartItems() {
        String email = JwtUtil.getCurrentUserLogin().orElseThrow(() -> new BadRequestException("User is not login"));

        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User","email",email));

        Cart cart = user.getCustomerAccount().getCart();
        if(cart == null || cart.getCartItems().isEmpty()){
            return new ArrayList<>();
        }

        return cart.getCartItems().stream().filter(cartItem -> !cartItem.getProductVariant().isDeleted()).map(cartItem-> {
            ProductVariant variant = cartItem.getProductVariant();
            Product product = variant.getProduct();
            Double originalPrice = product.getPrice() + (variant.getDifferentPrice() != null ? variant.getDifferentPrice() : 0.0);
            Double discountRate =promotionService.calculateDiscountRate(product);

            Double finalPrice = originalPrice *(1-discountRate);

            return CartItemResponse.builder().cartItemId(cartItem.getId()).productId(product.getId()).
                    slug(product.getSlug()).productName(product.getName())
                    .productVariantDTO(CartItemResponse.ProductVariantDTO.builder().id(variant.getId()).
                            color(variant.getColor().toString()).size(variant.getSize().toString()).build()).price(originalPrice).discountRate(discountRate)
                    .finalPrice(finalPrice).quantity(cartItem.getQuantity()).inStock(variant.getQuantity()).build();
        }).toList();

    }

    @Override
    public void updateCartItem(CartItemResponse cartItemResponse) {
        String email = JwtUtil.getCurrentUserLogin().orElseThrow(() -> new BadRequestException("User are not logged in"));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User","Email",email));


        Cart cart = user.getCustomerAccount().getCart();
        if(cart == null){
            throw new APIException("Cart is null");
        }
        Long cartId = cartItemResponse.getCartItemId();
        CartItem cartItem =cart.getCartItems().stream().filter(item ->
                item.getId().equals(cartId)).findFirst().orElseThrow(() -> new ResourceNotFoundException("CartItem","Id",cartId));

        ProductVariant productVariant = cartItem.getProductVariant();
        if(productVariant.getQuantity() < cartItemResponse.getQuantity()){
            throw new BadRequestException("Your quantity is not enough!");
        }

        if(cartItemResponse.getQuantity() <0){
            cart.getCartItems().remove(cartItem);
        }else{
            cartItem.setQuantity(cartItemResponse.getQuantity());
        }

        cartRepository.save(cart);
    }

    @Override
    public void deleteCartItem(Long cartItemId) {
        String email = JwtUtil.getCurrentUserLogin().orElseThrow(() -> new BadRequestException(("You are not logged in!")));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User","Email",email));

        Cart cart = user.getCustomerAccount().getCart();
        if(cart == null){
            throw new APIException("Your cart is not found");
        }

        CartItem cartItemRemoved = cart.getCartItems().stream().filter(item -> item.getId().equals(cartItemId)).findFirst().orElseThrow(() ->new ResourceNotFoundException("CartItem","id",cartItemId));
        cart.getCartItems().remove(cartItemRemoved);
        cartRepository.save(cart);
    }

    @Override
    public Long getCartItemCount() {
        String email =JwtUtil.getCurrentUserLogin().orElseThrow(() -> new BadRequestException("User is not logged in"));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User","Email",email));
        Cart cart = user.getCustomerAccount().getCart();
        if(cart == null){
            return 0L;
        }

        return Long.valueOf(cart.getCartItems().stream().filter(item -> !item.getProductVariant().isDeleted()).count());
    }
}
