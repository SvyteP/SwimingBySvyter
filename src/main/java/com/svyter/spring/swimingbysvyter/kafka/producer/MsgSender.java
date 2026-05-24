package com.svyter.spring.swimingbysvyter.kafka.producer;

import com.svyter.spring.swimingbysvyter.helpers.RequestStatuses;
import lombok.AllArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static com.svyter.spring.swimingbysvyter.helpers.RequestStatuses.ACCEPTED;
import static com.svyter.spring.swimingbysvyter.helpers.RequestStatuses.FAILED;

@Service
@AllArgsConstructor
public class MsgSender<T> {
    private final KafkaTemplate<String, T> kafkaTemplate;

    public RequestStatuses send(String topic, T msg) {
        try {
            kafkaTemplate.send(topic, msg).get(10, TimeUnit.SECONDS);
            return ACCEPTED;
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            Thread.currentThread().interrupt(); // хз зачем ИИ сказал так будет лучше :)
            return FAILED;
        }
    }
}
