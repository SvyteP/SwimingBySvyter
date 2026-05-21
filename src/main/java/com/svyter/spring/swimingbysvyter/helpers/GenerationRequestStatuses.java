package com.svyter.spring.swimingbysvyter.helpers;

import lombok.Getter;

@Getter
public enum GenerationRequestStatuses {
    CREATED("CREATED"),
    ACCEPTED("ACCEPTED"),
    SUCCESSED("SUCCESSED"),
    FAILED("FAILED");


    private final String name;

    GenerationRequestStatuses(String name) {
        this.name = name;
    }
}
