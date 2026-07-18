package com.bookstore.controller;

import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.model.User;
import com.bookstore.model.WishlistItem;
import com.bookstore.repository.UserRepository;
import com.bookstore.service.WishlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;
    private final UserRepository userRepository;

    public WishlistController(WishlistService wishlistService, UserRepository userRepository) {
        this.wishlistService = wishlistService;
        this.userRepository = userRepository;
    }

    private User currentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @GetMapping
    public ResponseEntity<List<WishlistItem>> getWishlist(Authentication auth) {
        return ResponseEntity.ok(wishlistService.getWishlist(currentUser(auth)));
    }

    @PostMapping
    public ResponseEntity<WishlistItem> addToWishlist(Authentication auth, @RequestBody Map<String, Long> body) {
        return ResponseEntity.ok(wishlistService.addToWishlist(currentUser(auth), body.get("bookId")));
    }

    @DeleteMapping("/{bookId}")
    public ResponseEntity<Void> removeFromWishlist(Authentication auth, @PathVariable Long bookId) {
        wishlistService.removeFromWishlist(currentUser(auth), bookId);
        return ResponseEntity.noContent().build();
    }
}
