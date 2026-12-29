package app.virtual_workspace.rooms.repositories;

import app.virtual_workspace.rooms.models.Room;
import app.virtual_workspace.rooms.models.enums.Visibility;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

  Room getRoomById(Long roomId);

  Slice<Room> findBy(Pageable pageable);

  Slice<Room> findByVisibilityNot(Visibility visibility, Pageable pageable);

  Boolean existsByUserId(Long userId);

  Optional<Room> findByIdAndUserId(Long id, Long userId);

  Boolean deleteByIdAndUserId(Long id, Long userId);
}
