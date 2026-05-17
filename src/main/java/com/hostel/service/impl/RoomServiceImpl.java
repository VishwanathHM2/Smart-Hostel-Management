package com.hostel.service.impl;

import com.hostel.dto.RoomDTO;
import com.hostel.entity.Room;
import com.hostel.exception.DuplicateResourceException;
import com.hostel.exception.ResourceNotFoundException;
import com.hostel.repository.RoomRepository;
import com.hostel.repository.StudentRepository;
import com.hostel.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final StudentRepository studentRepository;

    @Override
    public Room save(RoomDTO dto) {
        if (roomRepository.existsByRoomNumber(dto.getRoomNumber())) {
            throw new DuplicateResourceException("Room number already exists: " + dto.getRoomNumber());
        }
        Room room = Room.builder()
                .roomNumber(dto.getRoomNumber())
                .floor(dto.getFloor())
                .roomType(dto.getRoomType())
                .capacity(dto.getCapacity())
                .occupied(0)
                .monthlyFee(dto.getMonthlyFee())
                .status(Room.RoomStatus.AVAILABLE)
                .amenities(dto.getAmenities())
                .build();
        return roomRepository.save(room);
    }

    @Override
    public Room update(Long id, RoomDTO dto) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
        room.setFloor(dto.getFloor());
        room.setRoomType(dto.getRoomType());
        room.setCapacity(dto.getCapacity());
        room.setMonthlyFee(dto.getMonthlyFee());
        room.setAmenities(dto.getAmenities());
        if (dto.getStatus() != null) {
            room.setStatus(dto.getStatus());
        }
        return roomRepository.save(room);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Room> findById(Long id) {
        return roomRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> findAll() {
        return roomRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> findAvailableRooms() {
        return roomRepository.findAvailableRooms();
    }

    @Override
    public void delete(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
        if (room.getOccupied() > 0) {
            throw new IllegalStateException("Cannot delete room with students. Vacate all students first.");
        }
        roomRepository.delete(room);
    }

    @Override
    public RoomDTO toDTO(Room room) {
        return RoomDTO.builder()
                .id(room.getId())
                .roomNumber(room.getRoomNumber())
                .floor(room.getFloor())
                .roomType(room.getRoomType())
                .capacity(room.getCapacity())
                .occupied(room.getOccupied())
                .monthlyFee(room.getMonthlyFee())
                .status(room.getStatus())
                .amenities(room.getAmenities())
                .availableSlots(room.getAvailableSlots())
                .build();
    }

    @Override
    public long countAvailable() {
        return roomRepository.countAvailableRooms();
    }

    @Override
    public long countOccupied() {
        return roomRepository.countOccupiedRooms();
    }
}
