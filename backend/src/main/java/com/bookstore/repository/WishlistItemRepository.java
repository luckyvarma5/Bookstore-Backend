package com.bookstore.repository;

import com.bookstore.model.User;
import com.bookstore.model.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findByUser(User user);
    Optional<WishlistItem> findByUserAndBookId(User user, Long bookId);
    void deleteByUserAndBookId(User user, Long bookId);
}
