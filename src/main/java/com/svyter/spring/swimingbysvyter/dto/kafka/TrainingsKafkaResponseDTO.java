package com.svyter.spring.swimingbysvyter.dto.kafka;

import com.svyter.spring.swimingbysvyter.dto.base.DTO;
import com.svyter.spring.swimingbysvyter.helpers.RequestStatuses;

import java.time.LocalDateTime;
import java.util.List;

public record TrainingsKafkaResponseDTO(Long requestId, Long customerId, List<GenerationTraining> data,
                                        LocalDateTime dateTime, RequestStatuses status) implements DTO {
}
