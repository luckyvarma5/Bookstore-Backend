package com.bookstore.service;

import com.bookstore.dto.OrderRequest;
import com.bookstore.dto.SalesReportResponse;
import com.bookstore.exception.BadRequestException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.model.*;
import com.bookstore.repository.CartItemRepository;
import com.bookstore.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;

    public OrderService(OrderRepository orderRepository, CartItemRepository cartItemRepository) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Transactional
    public Order placeOrder(User user, OrderRequest request) {
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        if (cartItems.isEmpty()) {
            throw new BadRequestException("Your cart is empty");
        }

        for (CartItem ci : cartItems) {
            if (ci.getBook().getStockQuantity() < ci.getQuantity()) {
                throw new BadRequestException("Not enough stock for: " + ci.getBook().getTitle());
            }
        }

        BigDecimal total = cartItems.stream()
                .map(ci -> ci.getBook().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PENDING)
                .totalAmount(total)
                .shippingAddress(request.getShippingAddress())
                .build();

        for (CartItem ci : cartItems) {
            OrderItem item = OrderItem.builder()
                    .order(order)
                    .book(ci.getBook())
                    .quantity(ci.getQuantity())
                    .priceAtPurchase(ci.getBook().getPrice())
                    .build();
            order.getItems().add(item);

            Book book = ci.getBook();
            book.setStockQuantity(book.getStockQuantity() - ci.getQuantity());
        }

        Order saved = orderRepository.save(order);
        cartItemRepository.deleteByUser(user);
        return saved;
    }

    public List<Order> getOrderHistory(User user) {
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByOrderDateDesc();
    }

    public Order updateStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        order.setStatus(status);
        return orderRepository.save(order);
    }

    public SalesReportResponse generateSalesReport() {
        List<Order> orders = orderRepository.findAll();

        BigDecimal totalRevenue = orders.stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalOrders = orders.size();

        List<OrderItem> allItems = orders.stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.toList());

        long totalBooksSold = allItems.stream().mapToLong(OrderItem::getQuantity).sum();

        Map<String, long[]> qtyByTitle = new LinkedHashMap<>();
        Map<String, BigDecimal> revenueByTitle = new LinkedHashMap<>();
        for (OrderItem item : allItems) {
            String title = item.getBook().getTitle();
            qtyByTitle.merge(title, new long[]{item.getQuantity()}, (a, b) -> new long[]{a[0] + b[0]});
            BigDecimal rev = item.getPriceAtPurchase().multiply(BigDecimal.valueOf(item.getQuantity()));
            revenueByTitle.merge(title, rev, BigDecimal::add);
        }

        List<SalesReportResponse.TopBook> topBooks = qtyByTitle.entrySet().stream()
                .map(e -> new SalesReportResponse.TopBook(e.getKey(), e.getValue()[0], revenueByTitle.get(e.getKey())))
                .sorted(Comparator.comparingLong(SalesReportResponse.TopBook::getQuantitySold).reversed())
                .limit(10)
                .collect(Collectors.toList());

        return new SalesReportResponse(totalRevenue, totalOrders, totalBooksSold, topBooks);
    }
}
