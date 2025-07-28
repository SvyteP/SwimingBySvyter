package com.svyter.spring.swimingbysvyter.controller;

import com.svyter.spring.swimingbysvyter.service.UserListTrainingsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Trainings (Admin)", description = "Controller for trainings by Admin")
@RestController
@RequestMapping("/admin/customer/trainings")
public class AdminUserListTrainingsController {
    private final UserListTrainingsService userListTrainingsService;

    @Autowired
    public AdminUserListTrainingsController(UserListTrainingsService userListTrainingsService) {
        this.userListTrainingsService = userListTrainingsService;
    }

    // Вывод списка всех тренировок, которые были подобраны пользователям
    @GetMapping("/all")
    public ResponseEntity<?> getAllCustomersListTrainings() {
        return ResponseEntity.ok().body(userListTrainingsService.getAllUserTrainings());
    }
}
