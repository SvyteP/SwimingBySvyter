package com.svyter.spring.swimingbysvyter.dto.kafka;

import com.svyter.spring.swimingbysvyter.dto.base.DTO;

import java.time.LocalDateTime;
import java.util.List;

public record TrainingsKafkaResponseDTO(Long requestId, Long customerId, List<GenerationTraining> data,
                                        LocalDateTime dateTime) implements DTO {
}
