package ca.gbc.comp3095.roomservice.service;

import ca.gbc.comp3095.roomservice.dto.RoomFeatureDto;
import ca.gbc.comp3095.roomservice.dto.RoomRequest;
import ca.gbc.comp3095.roomservice.dto.RoomResponse;
import ca.gbc.comp3095.roomservice.model.Room;

import ca.gbc.comp3095.roomservice.model.RoomFeature;
import ca.gbc.comp3095.roomservice.model.RoomFeatureEnum;
import ca.gbc.comp3095.roomservice.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements  RoomService {

    private final RoomRepository roomRepository;

    // mapper
    private RoomResponse maptoRoomResponse(Room room) {

        Set<RoomFeatureDto> featureDtos = room.getFeatures().stream()
                .map(feature -> new RoomFeatureDto(
                        feature.getId(),
                        feature.getRoom().getId(),
                        feature.getFeature())
                )
                .collect(Collectors.toSet());

        return new RoomResponse(room.getCode(), room.getName(), room.getBuilding(), room.getCapacity(),
                room.getType(), room.getAccessible(), featureDtos, room.getActive());
    }

    @Override
    public RoomResponse createRoom(RoomRequest roomRequest) {
        log.info("Creating new room {}", roomRequest);

        Room room = Room.builder()
                .code(roomRequest.code())
                .name(roomRequest.name())
                .building(roomRequest.building())
                .capacity(roomRequest.capacity())
                .type(roomRequest.type())
                .accessible(roomRequest.accessible())
                .active(roomRequest.active())
                .build();


        Set<RoomFeature> features = roomRequest.features().stream()
                .map( dto -> RoomFeature.builder()
                        .feature(dto.feature())
                        .room(room)
                        .build())
                .collect(Collectors.toSet());

        room.setFeatures(features);
        roomRepository.save(room);

        Set<RoomFeatureDto> featureDtos = room.getFeatures().stream()
                .map(feature -> new RoomFeatureDto(
                        feature.getId(),
                        feature.getRoom().getId(),
                        feature.getFeature())
                )
                .collect(Collectors.toSet());

        return new RoomResponse(room.getCode(), room.getName(), room.getBuilding(), room.getCapacity(),
                room.getType(), room.getAccessible(), featureDtos, room.getActive());

    }

    @Override
    public List<RoomResponse> getAllRooms() {
        log.info("Return a List of all rooms");
        List<Room> rooms = roomRepository.findAll();


        return rooms.stream()
                .map(this::maptoRoomResponse).toList();
    }

    @Override
    public RoomResponse getRoomById(Long roomId) {
        log.info("Returning room {}", roomId);

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        return maptoRoomResponse(room);
    }

    @Override
    public Long updateRoom(Long roomId, RoomRequest roomRequest) {
        log.info("Updating room {}", roomId);

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        room.setCode(roomRequest.code());
        room.setName(roomRequest.name());
        room.setBuilding(roomRequest.building());
        room.setCapacity(roomRequest.capacity());
        room.setType(roomRequest.type());
        room.setAccessible(roomRequest.accessible());
        room.setActive(roomRequest.active());

        Set<RoomFeature> features = roomRequest.features().stream()
                .map(dto -> RoomFeature.builder()
                        .feature(dto.feature())
                        .room(room)
                        .build())
                .collect(Collectors.toSet());


        room.getFeatures().clear();
        room.getFeatures().addAll(features);

        return roomRepository.save(room).getId();
    }

    @Override
    public void deleteRoom(Long roomId) {
        log.info("Deleting room {}", roomId);
        roomRepository.deleteById(roomId);

    }
}
