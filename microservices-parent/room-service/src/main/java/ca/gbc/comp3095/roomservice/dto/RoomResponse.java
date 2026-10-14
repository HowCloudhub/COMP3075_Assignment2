package ca.gbc.comp3095.roomservice.dto;

import ca.gbc.comp3095.roomservice.model.RoomFeature;
import ca.gbc.comp3095.roomservice.model.RoomType;

import java.util.Set;

public record RoomResponse(
        Long id,
        String code,
        String name,
        Integer capacity,
        Enum<RoomType> type,
        Boolean accessible,
        Set<RoomFeature> features,
        Boolean active) { }
