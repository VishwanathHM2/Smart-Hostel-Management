package com.hostel.service;

import com.hostel.dto.RoomDTO;
import com.hostel.entity.Room;

import java.util.List;
import java.util.Optional;

public interface RoomService {
    Room save(RoomDTO dto);
    Room update(Long id, RoomDTO dto);
    Optional<Room> findById(Long id);
    List<Room> findAll();
    List<Room> findAvailableRooms();
    void delete(Long id);
    RoomDTO toDTO(Room room);
    long countAvailable();
    long countOccupied();
}
