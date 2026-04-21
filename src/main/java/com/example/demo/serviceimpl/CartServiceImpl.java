package com.example.demo.serviceimpl;

import com.example.demo.model.Product;
import com.example.demo.model.CartSummary;
import com.example.demo.model.PricingResponse;
import com.example.demo.service.CartService;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CartServiceImpl implements CartService {

    @Override
    public CartSummary addtoCart(String productId, int quantity, CartSummary summary) {
        CartSummary cartSummary = (summary == null) ? new CartSummary() : summary;

        //Find Unit price of product
        PricingResponse pricingResponse = WebClient.builder().baseUrl("https://equalexperts.github.io/backend-take-home-test-data/")
                .build()
                .get()
                .uri("{productId}.json", productId)
                .retrieve()
                .bodyToMono(PricingResponse.class)
                .block();
        if (pricingResponse == null || pricingResponse.getPrice() == null) {
            return cartSummary;
        }

        final BigDecimal unitPrice = pricingResponse.getPrice();
        cartSummary.getProducts().stream().filter(product -> product.getProductId().equals(productId))
                    .findFirst()
                    .ifPresentOrElse(product -> {
                        product.setQuantity(product.getQuantity() + quantity);
                        product.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(product.getQuantity())));
                    }, () -> {
                        // If the product is not already in the cart, add it as a new entry
                        cartSummary.getProducts().add(new Product(productId, quantity, unitPrice, unitPrice.multiply(BigDecimal.valueOf(quantity))));
                    });

        BigDecimal totalPriceofcart = cartSummary.getProducts().stream()
                .map(Product::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax = totalPriceofcart.multiply(new BigDecimal("0.125")).setScale(2, RoundingMode.HALF_UP);
        cartSummary.setTotalPrice(totalPriceofcart.add(tax).setScale(2, RoundingMode.HALF_UP));
        cartSummary.setTax(tax);

        return cartSummary;
    }
}
