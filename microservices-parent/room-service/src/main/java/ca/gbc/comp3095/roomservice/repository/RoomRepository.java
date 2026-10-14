package ca.gbc.comp3095.roomservice.repository;

import ca.gbc.comp3095.roomservice.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

public interface RoomRepository extends JpaRepository<Room,Long> {
}
