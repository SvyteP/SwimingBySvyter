package com.svyter.spring.swimingbysvyter.controller;

import com.svyter.spring.swimingbysvyter.dto.ComplexityDTO;
import com.svyter.spring.swimingbysvyter.service.ComplexityService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Complexity", description = "Controller for complexity")
@RestController
@Validated
@RequestMapping("/compl")
public class ComplexityController {
    private final ComplexityService complexityService;

    @Autowired
    public ComplexityController(ComplexityService complexityService) {
        this.complexityService = complexityService;
    }


    @GetMapping("/get")
    public ResponseEntity getComplexities() {
        return ResponseEntity.ok().body(complexityService.readComplexities());
    }

    @GetMapping("{id}")
    public ResponseEntity getComplexity(@PathVariable Long id) {
        return ResponseEntity.ok().body(complexityService.readComplexity(id));
    }
}

