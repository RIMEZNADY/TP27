package com.example.pricing;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pricing")
public class PricingController {

    @GetMapping("/book/{bookId}")
    public PriceResponse getPrice(@PathVariable Long bookId) {
        // Prix fixe pour la démo (en production, calculer selon logique métier)
        double price = 29.99;
        return new PriceResponse(bookId, price);
    }

    public static class PriceResponse {
        private Long bookId;
        private double price;

        public PriceResponse() {}

        public PriceResponse(Long bookId, double price) {
            this.bookId = bookId;
            this.price = price;
        }

        public Long getBookId() {
            return bookId;
        }

        public void setBookId(Long bookId) {
            this.bookId = bookId;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }
    }
}
