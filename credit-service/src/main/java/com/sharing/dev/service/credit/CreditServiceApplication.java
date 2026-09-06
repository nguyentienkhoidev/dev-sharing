package com.sharing.dev.service.credit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import com.sharing.dev.common.api.swagger.EnableCommonOpenAPI;

@SpringBootApplication
@EnableDiscoveryClient
@EnableCommonOpenAPI
public class CreditServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(CreditServiceApplication.class, args);
  }

}
