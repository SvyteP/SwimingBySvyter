package com.svyter.spring.swimingbysvyter.controller;

import com.svyter.spring.swimingbysvyter.dto.ComplexityDTO;
import com.svyter.spring.swimingbysvyter.service.ComplexityService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Complexity (Admin)", description = "Controller for complexity by Admin")
@RestController
@RequestMapping("/admin/complexity")
public class AdminComplexityController {
    private final ComplexityService complexityService;

    @Autowired
    public AdminComplexityController(ComplexityService complexityService) {
        this.complexityService = complexityService;
    }

    @PostMapping("")
    public ResponseEntity<?> createComplexity(@RequestBody ComplexityDTO complexityDTO) {
        complexityService.createComplexity(complexityDTO);
        return ResponseEntity.ok().body(HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity updateComplexity(@RequestBody ComplexityDTO complexityDTO,
                                           @PathVariable Long id) {

        complexityService.editComplexity(complexityDTO, id);
        return ResponseEntity.ok().body(HttpStatus.OK);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity delComplexity(@PathVariable Long id) {
        complexityService.delComplexity(id);
        return ResponseEntity.ok().body(HttpStatus.OK);
    }
}
