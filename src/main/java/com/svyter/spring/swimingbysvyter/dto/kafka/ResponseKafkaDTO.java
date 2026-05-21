package com.svyter.spring.swimingbysvyter.dto.kafka;

import com.svyter.spring.swimingbysvyter.dto.base.ResponseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ResponseKafkaDTO<T> extends ResponseDTO<T> {
    // Статус запроса в кафку - поможет понять мобилке стоит ли пулить запросы или данных уже не будет.
    // Такое возможно если статус будет failed.
    private String msgRequestStatus;

    public ResponseKafkaDTO(T data) {
        super(data);
    }

    public ResponseKafkaDTO(T data, String msgRequestStatus) {
        super(data);
        this.msgRequestStatus = msgRequestStatus;
    }
}
