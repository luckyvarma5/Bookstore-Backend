package com.bookstore.service;

import com.bookstore.exception.BadRequestException;
import com.bookstore.model.Book;
import com.bookstore.model.User;
import com.bookstore.model.WishlistItem;
import com.bookstore.repository.WishlistItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WishlistService {

    private final WishlistItemRepository wishlistItemRepository;
    private final BookService bookService;

    public WishlistService(WishlistItemRepository wishlistItemRepository, BookService bookService) {
        this.wishlistItemRepository = wishlistItemRepository;
        this.bookService = bookService;
    }

    public List<WishlistItem> getWishlist(User user) {
        return wishlistItemRepository.findByUser(user);
    }

    public WishlistItem addToWishlist(User user, Long bookId) {
        if (wishlistItemRepository.findByUserAndBookId(user, bookId).isPresent()) {
            throw new BadRequestException("Book already in wishlist");
        }
        Book book = bookService.getBookById(bookId);
        return wishlistItemRepository.save(WishlistItem.builder().user(user).book(book).build());
    }

    public void removeFromWishlist(User user, Long bookId) {
        wishlistItemRepository.deleteByUserAndBookId(user, bookId);
    }
}
