package com.svyter.spring.swimingbysvyter.controller;

import com.svyter.spring.swimingbysvyter.service.QuestionerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Questioner (Admin)", description = "Controller for questioner by Admin")
@RestController
@RequestMapping("/admin/questioner")
public class AdminQuestionerController {
    private QuestionerService questionerService;

    @Autowired
    public AdminQuestionerController(QuestionerService questionerService) {
        this.questionerService = questionerService;
    }

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<?> delQuestioner(@PathVariable Long id) {
        questionerService.delQuestioner(id);
        return ResponseEntity.ok().body(HttpStatus.OK);
    }
}
