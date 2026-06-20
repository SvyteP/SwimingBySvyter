package com.svyter.spring.swimingbysvyter.service;

import com.svyter.spring.swimingbysvyter.dto.TrainingsDTO;
import com.svyter.spring.swimingbysvyter.dto.UserListTrainingsGetDTO;
import com.svyter.spring.swimingbysvyter.dto.base.ResponseDTO;
import com.svyter.spring.swimingbysvyter.dto.kafka.ResponseForMobileKafkaDTO;
import com.svyter.spring.swimingbysvyter.entity.Customers;
import com.svyter.spring.swimingbysvyter.entity.GenerationRequest;

import java.util.List;

public interface UserListTrainingsService {
    ResponseForMobileKafkaDTO<List<UserListTrainingsGetDTO>> createUserTraining(String token, Boolean isRelevation);

    ResponseDTO<UserListTrainingsGetDTO> getOneUserTraining(Long userTrainingId);

    ResponseDTO<List<UserListTrainingsGetDTO>> getIsCompletedUserTrainings(String token);

    ResponseDTO<List<UserListTrainingsGetDTO>> getAllUserTrainings();

    void isLikeTraining(Long userTrainingId, boolean isLike);

    void isCompliteTraining(Long userTrainingId, boolean isCompl);

    void deleteUserTraining(Long userTrainingId);

    ResponseDTO<List<TrainingsDTO>> isLikeUserTraining(String token);

    ResponseDTO<List<TrainingsDTO>> isCompletedUserTraining(String token);

    ResponseForMobileKafkaDTO<List<UserListTrainingsGetDTO>> getIsCompletedUserTrainings(String token, Boolean isCompleted);

    ResponseDTO<List<UserListTrainingsGetDTO>> getIsLikeUserTrainings(String token, Boolean isFavorite);

    void oldCreateUserTraining(Customers customers, GenerationRequest request);
}
