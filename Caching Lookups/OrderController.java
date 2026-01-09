package com.example.config.controller;

import com.example.config.service.ConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private ConfigurationService configurationService;

    @PostMapping("/calculate")
    public ResponseEntity<Map<String, Object>> calculateOrderTotal(
            @RequestParam double amount) {
        
        // These config lookups should be fast with caching
        String maxOrderAmountStr = configurationService.getConfig("max_order_amount");
        String taxRateStr = configurationService.getConfig("tax_rate");
        String shippingCostStr = configurationService.getConfig("shipping_cost");
        
        double maxOrderAmount = Double.parseDouble(maxOrderAmountStr);
        double taxRate = Double.parseDouble(taxRateStr);
        double shippingCost = Double.parseDouble(shippingCostStr);
        
        if (amount > maxOrderAmount) {
            return ResponseEntity.badRequest().body(
                Map.of("error", "Order amount exceeds maximum allowed")
            );
        }
        
        double tax = amount * taxRate;
        double total = amount + tax + shippingCost;
        
        return ResponseEntity.ok(Map.of(
            "subtotal", amount,
            "tax", tax,
            "shipping", shippingCost,
            "total", total
        ));
    }

    @GetMapping("/config/{key}")
    public ResponseEntity<String> getConfig(@PathVariable String key) {
        String value = configurationService.getConfig(key);
        if (value == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(value);
    }
}