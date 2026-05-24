package com.svyter.spring.swimingbysvyter.dto.kafka;

public record TrainingsKafkaRequestDTO(Long requestId, Long customerId, QuestionerKafkaDTO data) {
}
