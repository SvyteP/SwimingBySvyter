package com.svyter.spring.swimingbysvyter.controller;

import com.svyter.spring.swimingbysvyter.service.CustomersService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Customer (Admin)", description = "Controller for customer by Admin")
@RestController
@RequestMapping("/admin/customer")
public class AdminCustomerController {
    private CustomersService customersService;

    @Autowired

    public AdminCustomerController(CustomersService customersService) {
        this.customersService = customersService;
    }

    @DeleteMapping("/{idForDel}")
    public ResponseEntity<?> delCustomers(@PathVariable Long idForDel) {
        customersService.delCustomers(idForDel);
        return ResponseEntity.ok().body(HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<?> getCustomers() {
        return ResponseEntity.ok().body(customersService.getCustomers());
    }

}
