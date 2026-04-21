package com.example.demo.service;

import com.example.demo.model.CartSummary;

public interface CartService {
     CartSummary addtoCart(String productId, int quantity,CartSummary summary) ;
}
