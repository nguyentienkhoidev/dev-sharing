package com.sharing.dev.service.credit.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/credits")
public class CreditController {

  @GetMapping
  public ResponseEntity<String> getCredits() {
    return ResponseEntity.ok().body("credits list");
  }
}
