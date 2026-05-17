package com.hostel.service;

import com.hostel.dto.RoomDTO;
import com.hostel.entity.Room;
import com.hostel.exception.DuplicateResourceException;
import com.hostel.exception.ResourceNotFoundException;
import com.hostel.repository.RoomRepository;
import com.hostel.repository.StudentRepository;
import com.hostel.service.impl.RoomServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoomService Unit Tests")
class RoomServiceTest {

    @Mock private RoomRepository    roomRepository;
    @Mock private StudentRepository studentRepository;

    @InjectMocks private RoomServiceImpl roomService;

    private Room    sampleRoom;
    private RoomDTO sampleDTO;

    @BeforeEach
    void setUp() {
        sampleRoom = Room.builder()
                .id(1L).roomNumber("101").floor(1)
                .roomType(Room.RoomType.DOUBLE).capacity(2).occupied(0)
                .monthlyFee(BigDecimal.valueOf(6000))
                .status(Room.RoomStatus.AVAILABLE)
                .amenities("WiFi, Attached Bathroom")
                .build();

        sampleDTO = RoomDTO.builder()
                .roomNumber("102").floor(1)
                .roomType(Room.RoomType.DOUBLE).capacity(2)
                .monthlyFee(BigDecimal.valueOf(6000))
                .amenities("WiFi")
                .build();
    }

    // ── save ──────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("save should create room when room number is unique")
    void save_shouldCreateRoom_whenRoomNumberUnique() {
        when(roomRepository.existsByRoomNumber("102")).thenReturn(false);
        when(roomRepository.save(any(Room.class))).thenAnswer(inv -> {
            Room r = inv.getArgument(0);
            r.setId(2L);
            return r;
        });

        Room result = roomService.save(sampleDTO);

        assertThat(result.getRoomNumber()).isEqualTo("102");
        assertThat(result.getStatus()).isEqualTo(Room.RoomStatus.AVAILABLE);
        assertThat(result.getOccupied()).isEqualTo(0);
        verify(roomRepository).save(any(Room.class));
    }

    @Test
    @DisplayName("save should throw DuplicateResourceException when room number exists")
    void save_shouldThrow_whenRoomNumberDuplicate() {
        when(roomRepository.existsByRoomNumber("102")).thenReturn(true);

        assertThatThrownBy(() -> roomService.save(sampleDTO))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("102");

        verify(roomRepository, never()).save(any());
    }

    // ── update ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("update should modify room fields")
    void update_shouldModifyFields() {
        sampleDTO.setFloor(2);
        sampleDTO.setMonthlyFee(BigDecimal.valueOf(7000));
        sampleDTO.setAmenities("AC, WiFi");

        when(roomRepository.findById(1L)).thenReturn(Optional.of(sampleRoom));
        when(roomRepository.save(any(Room.class))).thenAnswer(inv -> inv.getArgument(0));

        Room result = roomService.update(1L, sampleDTO);

        assertThat(result.getFloor()).isEqualTo(2);
        assertThat(result.getMonthlyFee()).isEqualByComparingTo(BigDecimal.valueOf(7000));
        assertThat(result.getAmenities()).isEqualTo("AC, WiFi");
    }

    @Test
    @DisplayName("update should throw when room not found")
    void update_shouldThrow_whenRoomNotFound() {
        when(roomRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> roomService.update(99L, sampleDTO))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── delete ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("delete should remove room when unoccupied")
    void delete_shouldRemoveRoom_whenUnoccupied() {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(sampleRoom));

        roomService.delete(1L);

        verify(roomRepository).delete(sampleRoom);
    }

    @Test
    @DisplayName("delete should throw when room has students")
    void delete_shouldThrow_whenRoomHasStudents() {
        sampleRoom.setOccupied(1);
        when(roomRepository.findById(1L)).thenReturn(Optional.of(sampleRoom));

        assertThatThrownBy(() -> roomService.delete(1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("students");

        verify(roomRepository, never()).delete(any());
    }

    // ── toDTO ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("toDTO should map all fields and compute available slots")
    void toDTO_shouldMapAllFields() {
        sampleRoom.setOccupied(1);

        RoomDTO dto = roomService.toDTO(sampleRoom);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getRoomNumber()).isEqualTo("101");
        assertThat(dto.getCapacity()).isEqualTo(2);
        assertThat(dto.getOccupied()).isEqualTo(1);
        assertThat(dto.getAvailableSlots()).isEqualTo(1);
        assertThat(dto.getMonthlyFee()).isEqualByComparingTo(BigDecimal.valueOf(6000));
    }

    // ── findAvailableRooms ────────────────────────────────────────────────────

    @Test
    @DisplayName("findAvailableRooms should delegate to repository")
    void findAvailableRooms_shouldDelegate() {
        when(roomRepository.findAvailableRooms()).thenReturn(List.of(sampleRoom));

        List<Room> result = roomService.findAvailableRooms();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRoomNumber()).isEqualTo("101");
    }
}
