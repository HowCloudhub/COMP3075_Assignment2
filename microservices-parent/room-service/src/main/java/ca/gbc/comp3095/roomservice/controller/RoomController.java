package ca.gbc.comp3095.roomservice.controller;

import ca.gbc.comp3095.roomservice.dto.RoomRequest;
import ca.gbc.comp3095.roomservice.dto.RoomResponse;
import ca.gbc.comp3095.roomservice.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/room")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    // Create room
    //https://localhost.8080/api/rooms
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody RoomRequest roomRequest){
        RoomResponse roomResponse = roomService.createRoom(roomRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(roomResponse);
    }

    // Get all rooms
    //https://localhost.8080/api/rooms
    @GetMapping
    @ResponseStatus(HttpStatus.OK) // Database wasn't changed.
    public List<RoomResponse> getAllRooms(){
        return roomService.getAllRooms();
    }

    // Get one room
    //https://localhost.8080/api/room/{roomId}
    @GetMapping("/{roomId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<RoomResponse> getRoomById(@PathVariable("roomId") Long roomId ,
                                        @Valid @RequestBody RoomRequest roomRequest) {
        RoomResponse roomResponse = roomService.getRoomById(roomId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(roomResponse);
    }


    // Update room
    //https://localhost.8080/api/room/{roomId}
    @PutMapping("/{roomId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<?> updateRoom(@PathVariable("roomId") Long roomId ,
                                        @Valid @RequestBody RoomRequest roomRequest) {

        Long updatedRoomId =
                roomService.updateRoom(roomId, roomRequest);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Location", "/api/room/" + updatedRoomId);
        return new ResponseEntity<>(headers, HttpStatus.NO_CONTENT);

    }

    // Delete room
    //https://localhost.8080/api/room/{roomId}
    @DeleteMapping("/{roomId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<?> deleteRoom(@PathVariable Long roomId){
        roomService.deleteRoom(roomId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}

