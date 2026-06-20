package com.svyter.spring.swimingbysvyter.dto.kafka;

import com.svyter.spring.swimingbysvyter.dto.base.DTO;
import com.svyter.spring.swimingbysvyter.entity.Inventory;
import com.svyter.spring.swimingbysvyter.entity.Trainings;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class GenerationTraining implements DTO {
    @NotBlank
    private String name;
    @NotBlank
    private String warmUp;
    @NotBlank
    private String mainTraining;
    @NotBlank
    private String hitch;

    private List<Long> inventoryIds;

    @NotBlank
    private Long complexityId;


    public GenerationTraining() {
    }


    public GenerationTraining(String name, String warmUp, String mainTraining, String hitch, List<Long> inventoryIds, Long complexityId) {
        this.name = name;
        this.warmUp = warmUp;
        this.mainTraining = mainTraining;
        this.hitch = hitch;
        this.inventoryIds = inventoryIds;
        this.complexityId = complexityId;
    }

    public static GenerationTraining convertToModel(Trainings trainings) {
        GenerationTraining generationTraining = new GenerationTraining(trainings.getName(), trainings.getWarmUp(),
                trainings.getMainTraining(), trainings.getHitch()
                , trainings.getInventories().stream().
                map(Inventory::getId).toList(),
                trainings.getComplexity().getId());
        return generationTraining;
    }
}
