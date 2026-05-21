package com.svyter.spring.swimingbysvyter.kafka.consumers;

import com.svyter.spring.swimingbysvyter.helpers.RequestStatuses;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
@AllArgsConstructor
public class MsgSender<T> {
    private final KafkaTemplate<String, T> kafkaTemplate;

    public RequestStatuses send(String topic, T msg) {
        try {
            kafkaTemplate.send(topic, msg).get(10, TimeUnit.SECONDS);
            return RequestStatuses.ACCEPTED;
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            Thread.currentThread().interrupt(); // хз зачем ИИ сказал так будет лучше :)
            return RequestStatuses.FAILED;
        }
    }
}
