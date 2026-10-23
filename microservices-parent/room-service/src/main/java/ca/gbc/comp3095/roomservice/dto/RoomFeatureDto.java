package ca.gbc.comp3095.roomservice.dto;

import ca.gbc.comp3095.roomservice.model.RoomFeatureEnum;

import java.math.BigDecimal;

public record RoomFeatureDto(
        Long id,
        Long roomId,
        RoomFeatureEnum feature
) {

}

