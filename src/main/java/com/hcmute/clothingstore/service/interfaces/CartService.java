package com.hcmute.clothingstore.service.interfaces;

import com.hcmute.clothingstore.dto.request.CartItemAddedDTO;
import com.hcmute.clothingstore.dto.response.CartItemResponse;

import java.util.List;

public interface CartService {
    public void addToCart(CartItemAddedDTO cartItemAddedDTO);

    public List<CartItemResponse> getCartItems();


    public void updateCartItem(CartItemResponse cartItemResponse);

    public void deleteCartItem(Long cartItemId);


    Long getCartItemCount();
}
