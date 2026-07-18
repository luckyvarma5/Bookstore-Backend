package com.bookstore.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
public class SalesReportResponse {
    private BigDecimal totalRevenue;
    private long totalOrders;
    private long totalBooksSold;
    private List<TopBook> topSellingBooks;

    @Data
    @AllArgsConstructor
    public static class TopBook {
        private String title;
        private long quantitySold;
        private BigDecimal revenue;
    }
}
