package com.dev.sharing.orderservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

  @GetMapping
  public ResponseEntity<String> getOrders() {
    return ResponseEntity.ok().body("orders list");
  }
}
