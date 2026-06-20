package com.svyter.spring.swimingbysvyter.dto.kafka;

import com.svyter.spring.swimingbysvyter.dto.base.ResponseDTO;
import com.svyter.spring.swimingbysvyter.helpers.RequestStatuses;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ResponseForMobileKafkaDTO<T> extends ResponseDTO<T> {
    // Статус запроса в кафку - поможет понять мобилке стоит ли пулить запросы или данных уже не будет.
    // Такое возможно если статус будет failed.
    private RequestStatuses msgRequestStatus;

    public ResponseForMobileKafkaDTO(T data) {
        super(data);
    }

    public ResponseForMobileKafkaDTO(T data, RequestStatuses msgRequestStatus) {
        super(data);
        this.msgRequestStatus = msgRequestStatus;
    }
}
