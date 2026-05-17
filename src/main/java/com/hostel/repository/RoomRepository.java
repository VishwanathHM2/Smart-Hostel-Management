package com.hostel.repository;

import com.hostel.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    Optional<Room> findByRoomNumber(String roomNumber);
    boolean existsByRoomNumber(String roomNumber);

    List<Room> findByStatus(Room.RoomStatus status);
    List<Room> findByFloor(int floor);
    List<Room> findByRoomType(Room.RoomType type);

    @Query("SELECT r FROM Room r WHERE r.occupied < r.capacity AND r.status = 'AVAILABLE'")
    List<Room> findAvailableRooms();

    @Query("SELECT COUNT(r) FROM Room r WHERE r.status = 'AVAILABLE' AND r.occupied < r.capacity")
    long countAvailableRooms();

    @Query("SELECT COUNT(r) FROM Room r WHERE r.status = 'FULL' OR r.occupied = r.capacity")
    long countOccupiedRooms();

    @Query("SELECT SUM(r.occupied) FROM Room r")
    long getTotalOccupied();
}
