package com.r2s.controller;

import com.r2s.dto.OrderDtos.CustomerProfileResponse;
import com.r2s.dto.OrderDtos.SafeCheckoutRequest;
import com.r2s.service.CleanInventoryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inventory")
public class CleanInventoryController {

    private final CleanInventoryService inventoryService;

    public CleanInventoryController(CleanInventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/customers")
    public ResponseEntity<List<CustomerProfileResponse>> listCustomers(@RequestParam List<Long> ids) {
        return ResponseEntity.ok(inventoryService.getCustomersBatch(ids));
    }

    @PostMapping("/checkout")
    public ResponseEntity<String> checkout(@Valid @RequestBody SafeCheckoutRequest request) {
        inventoryService.decreaseStockSafely(request.productId(), request.quantity());
        return ResponseEntity.ok("Checkout succeeded");
    }
}
