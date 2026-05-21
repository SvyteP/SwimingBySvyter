package com.svyter.spring.swimingbysvyter.dto.kafka;

public record TrainingsKafkaSenderDTO(Long requestId,Long customerId, QuestionerKafkaDTO data){
}
