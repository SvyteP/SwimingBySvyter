package com.svyter.spring.swimingbysvyter.kafka.consumers;

import lombok.AllArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class MsgSender<T> {
    private final KafkaTemplate<String, T> kafkaTemplate;
    //TODO ДОБАВИТЬ ВОЗВРАТ РЕЗУЛЬТАТА
    public void send(String topic, T msg) {
        kafkaTemplate.send(topic, msg);
    }
}
