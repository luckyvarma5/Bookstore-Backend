package com.bookstore.controller;

import com.bookstore.dto.CartItemRequest;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.model.CartItem;
import com.bookstore.model.User;
import com.bookstore.repository.UserRepository;
import com.bookstore.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;

    public CartController(CartService cartService, UserRepository userRepository) {
        this.cartService = cartService;
        this.userRepository = userRepository;
    }

    private User currentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @GetMapping
    public ResponseEntity<List<CartItem>> getCart(Authentication auth) {
        return ResponseEntity.ok(cartService.getCart(currentUser(auth)));
    }

    @PostMapping
    public ResponseEntity<CartItem> addToCart(Authentication auth, @Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(cartService.addToCart(currentUser(auth), request));
    }

    @PatchMapping("/{cartItemId}")
    public ResponseEntity<CartItem> updateQuantity(Authentication auth, @PathVariable Long cartItemId,
                                                     @RequestBody Map<String, Integer> body) {
        int quantity = body.getOrDefault("quantity", 1);
        return ResponseEntity.ok(cartService.updateQuantity(currentUser(auth), cartItemId, quantity));
    }

    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<Void> removeFromCart(Authentication auth, @PathVariable Long cartItemId) {
        cartService.removeFromCart(currentUser(auth), cartItemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(Authentication auth) {
        cartService.clearCart(currentUser(auth));
        return ResponseEntity.noContent().build();
    }
}
