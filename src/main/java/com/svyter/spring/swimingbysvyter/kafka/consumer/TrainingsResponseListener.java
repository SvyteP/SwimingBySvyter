package com.svyter.spring.swimingbysvyter.kafka.consumer;

import com.svyter.spring.swimingbysvyter.dto.kafka.TrainingsKafkaResponseDTO;
import com.svyter.spring.swimingbysvyter.entity.Customers;
import com.svyter.spring.swimingbysvyter.entity.GenerationRequest;
import com.svyter.spring.swimingbysvyter.entity.Trainings;
import com.svyter.spring.swimingbysvyter.helpers.UserTrainingsUtils;
import com.svyter.spring.swimingbysvyter.repo.*;
import com.svyter.spring.swimingbysvyter.service.UserListTrainingsService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.svyter.spring.swimingbysvyter.helpers.RequestStatuses.FAILED;
import static com.svyter.spring.swimingbysvyter.helpers.RequestStatuses.SUCCESSED;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingsResponseListener implements KafkaListeners<TrainingsKafkaResponseDTO> {
    private final GenerationRequestRepo generationRequestRepo;
    private final InventoryRepo inventoryRepo;
    private final ComplexityRepo complexityRepo;
    private final TrainingsRepo trainingsRepo;
    private final CustomersRepo customersRepo;
    private final UserTrainingsRepo userTrainingsRepo;
    private final UserListTrainingsService userListTrainingsService;

    @KafkaListener(
            topics = "${trainings.response.topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    @Override
    @Transactional
    public void listen(TrainingsKafkaResponseDTO dto) {
        GenerationRequest request = generationRequestRepo.findByIdAndCustomers_Id(dto.requestId(), dto.customerId());
        Customers customers = request.getCustomers();

        List<Trainings> trainings = dto.data().stream().map(it ->
                new Trainings(it.getName(), it.getWarmUp(), it.getMainTraining(),
                        it.getHitch(), it.getInventoryIds().stream().map(id ->
                        inventoryRepo.findById(id).orElseThrow()).toList(), complexityRepo.findById(it.getComplexityId()).orElseThrow())

        ).toList();

        trainingsRepo.saveAll(trainings);

        UserTrainingsUtils.removeNoCompletedTrainings(customers.getUserTrainings(), userTrainingsRepo);

        trainings.forEach(it ->
                UserTrainingsUtils.createUserTrainings(it, customers, userTrainingsRepo)
        );
        request.setState(dto.status());
        generationRequestRepo.save(request);

        if (request.getState() == FAILED){
            userListTrainingsService.oldCreateUserTraining(customers, request);
        }
    }
}
