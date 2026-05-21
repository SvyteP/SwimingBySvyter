package com.svyter.spring.swimingbysvyter.helpers;

import lombok.Getter;

@Getter
public enum RequestStatuses {
    CREATED("CREATED"),
    ACCEPTED("ACCEPTED"),
    SUCCESSED("SUCCESSED"),
    FAILED("FAILED");


    private final String name;

    RequestStatuses(String name) {
        this.name = name;
    }
}
