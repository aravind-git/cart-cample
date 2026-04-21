package com.example.demo.controller;

import com.example.demo.model.CartRequest;
import com.example.demo.model.CartSummary;
import com.example.demo.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CartController {

    @Autowired
    CartService cartService;

    public static final CartSummary summary = new CartSummary();
    @PostMapping(path="/add", consumes = "application/json", produces = "application/json")
    public CartSummary addToCart(@RequestBody CartRequest cartRequest) {
        return cartService.addtoCart(cartRequest.getProductId(), cartRequest.getQuantity(),summary);
    }
}
