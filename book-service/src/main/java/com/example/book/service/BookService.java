package com.example.book.service;

import com.example.book.dto.BorrowResponse;
import com.example.book.entity.Book;
import com.example.book.repository.BookRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookService {
    
    private final BookRepository bookRepository;
    private final PricingService pricingService;

    public BookService(BookRepository bookRepository, PricingService pricingService) {
        this.bookRepository = bookRepository;
        this.pricingService = pricingService;
    }

    @Transactional
    public BorrowResponse borrowBook(Long bookId) {
        // Utiliser findByIdForUpdate pour mettre un verrou pessimiste
        Book book = bookRepository.findByIdForUpdate(bookId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));

        if (book.getStock() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock exhausted");
        }

        book.decrementStock();
        bookRepository.save(book);

        // Appel au pricing-service avec CircuitBreaker et Retry
        Double price = getPriceWithResilience(bookId);

        return new BorrowResponse(
            book.getId(),
            book.getTitle(),
            book.getStock(),
            price
        );
    }

    @CircuitBreaker(name = "pricingService", fallbackMethod = "getPriceFallback")
    @Retry(name = "pricingService")
    private Double getPriceWithResilience(Long bookId) {
        return pricingService.getPrice(bookId);
    }

    private Double getPriceFallback(Long bookId, Exception ex) {
        return pricingService.getPriceFallback(bookId, ex);
    }
}
