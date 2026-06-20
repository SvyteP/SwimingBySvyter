package com.svyter.spring.swimingbysvyter.helpers;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;

@Getter
public enum RequestStatuses {
    @Enumerated(EnumType.STRING)
    CREATED,
    @Enumerated(EnumType.STRING)
    ACCEPTED,
    @Enumerated(EnumType.STRING)
    SUCCESSED,
    @Enumerated(EnumType.STRING)
    FAILED
}
