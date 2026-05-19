package com.svyter.spring.swimingbysvyter.dto.kafka;

import com.svyter.spring.swimingbysvyter.dto.ComplexityDTO;
import com.svyter.spring.swimingbysvyter.dto.InventoriesDTO;
import com.svyter.spring.swimingbysvyter.dto.InventoryDto;
import com.svyter.spring.swimingbysvyter.dto.TrainingsDTO;

import java.util.List;

public record QuestionerKafkaDTO(int lengthPool,
                                 String gender,
                                 int age,
                                 ComplexityDTO complexity,
                                 int timeTrain,
                                 int trainingsCount,
                                 List<InventoryDto> inventories,
                                 List<TrainingsDTO> previousWorkouts){
}
