package ca.gbc.comp3095.roomservice.service;

import ca.gbc.comp3095.roomservice.dto.RoomRequest;
import ca.gbc.comp3095.roomservice.dto.RoomResponse;
import ca.gbc.comp3095.roomservice.model.Room;
import ca.gbc.comp3095.roomservice.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements  RoomService {

    private final RoomRepository roomRepository;

    @Override
    public RoomResponse createRoom(RoomRequest roomRequest) {
        log.info("Creating new room {}", roomRequest);

        Room room = new Room();

        return null;

    }

    @Override
    public List<RoomResponse> getAllRooms() {
        log.info("Return a List of all rooms");

        return List.of();
    }

    @Override
    public String updateRoom(Long roomId, RoomRequest roomRequest) {
        log.info("Updating room {}", roomId);

        return "";
    }

    @Override
    public void deleteRoom(Long roomId) {
        log.info("Deleting room {}", roomId);


    }
}
