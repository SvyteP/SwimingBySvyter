package com.svyter.spring.swimingbysvyter.kafka.consumer;

import com.svyter.spring.swimingbysvyter.dto.base.DTO;

public interface KafkaListeners<T extends DTO> {
    void listen(T dto);
}
