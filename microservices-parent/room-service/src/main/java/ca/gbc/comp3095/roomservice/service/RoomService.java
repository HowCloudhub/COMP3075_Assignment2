package ca.gbc.comp3095.roomservice.service;

import ca.gbc.comp3095.roomservice.dto.RoomRequest;
import ca.gbc.comp3095.roomservice.dto.RoomResponse;

import java.util.List;

public interface RoomService {
    RoomResponse createRoom(RoomRequest roomRequest);
    RoomResponse getRoomById(Long roomId);
    List<RoomResponse> getAllRooms();
    Long updateRoom(Long roomId, RoomRequest roomRequest);
    void deleteRoom(Long roomId);
}
