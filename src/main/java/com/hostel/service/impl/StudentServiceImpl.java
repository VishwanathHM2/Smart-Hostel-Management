package com.hostel.service.impl;

import com.hostel.dto.StudentDTO;
import com.hostel.entity.Room;
import com.hostel.entity.Student;
import com.hostel.exception.ResourceNotFoundException;
import com.hostel.repository.RoomRepository;
import com.hostel.repository.StudentRepository;
import com.hostel.repository.UserRepository;
import com.hostel.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    @Override
    public Student save(StudentDTO dto) {
        Student student = new Student();
        mapDtoToEntity(dto, student);
        return studentRepository.save(student);
    }

    @Override
    public Student update(Long id, StudentDTO dto) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        mapDtoToEntity(dto, student);
        return studentRepository.save(student);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Student> findById(Long id) {
        return studentRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Student> findByUsername(String username) {
        return userRepository.findByUsername(username)
                .flatMap(studentRepository::findByUser);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Student> findAll(Pageable pageable) {
        return studentRepository.findAllActive(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Student> search(String query, Pageable pageable) {
        return studentRepository.searchStudents(query, pageable);
    }

    @Override
    public void allocateRoom(Long studentId, Long roomId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));

        if (!room.isAvailable()) {
            throw new IllegalStateException("Room " + room.getRoomNumber() + " is not available");
        }

        // Vacate old room if any
        if (student.getRoom() != null) {
            vacateRoom(studentId);
        }

        student.setRoom(room);
        room.setOccupied(room.getOccupied() + 1);
        if (room.getOccupied() >= room.getCapacity()) {
            room.setStatus(Room.RoomStatus.FULL);
        }
        roomRepository.save(room);
        studentRepository.save(student);
        log.info("Student {} allocated to room {}", studentId, room.getRoomNumber());
    }

    @Override
    public void vacateRoom(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (student.getRoom() != null) {
            Room room = student.getRoom();
            room.setOccupied(Math.max(0, room.getOccupied() - 1));
            if (room.getStatus() == Room.RoomStatus.FULL) {
                room.setStatus(Room.RoomStatus.AVAILABLE);
            }
            roomRepository.save(room);
            student.setRoom(null);
            studentRepository.save(student);
            log.info("Student {} vacated room {}", studentId, room.getRoomNumber());
        }
    }

    @Override
    public void delete(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        if (student.getRoom() != null) {
            vacateRoom(id);
        }
        student.setStatus(Student.StudentStatus.CHECKED_OUT);
        studentRepository.save(student);
    }

    @Override
    public StudentDTO toDTO(Student student) {
        return StudentDTO.builder()
                .id(student.getId())
                .studentId(student.getStudentId())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .dateOfBirth(student.getDateOfBirth())
                .gender(student.getGender())
                .phone(student.getPhone())
                .email(student.getEmail())
                .address(student.getAddress())
                .parentName(student.getParentName())
                .parentPhone(student.getParentPhone())
                .emergencyContact(student.getEmergencyContact())
                .bloodGroup(student.getBloodGroup())
                .course(student.getCourse())
                .college(student.getCollege())
                .yearOfStudy(student.getYearOfStudy())
                .roomId(student.getRoom() != null ? student.getRoom().getId() : null)
                .roomNumber(student.getRoom() != null ? student.getRoom().getRoomNumber() : null)
                .admissionDate(student.getAdmissionDate())
                .status(student.getStatus())
                .build();
    }

    private void mapDtoToEntity(StudentDTO dto, Student student) {
        student.setFirstName(dto.getFirstName());
        student.setLastName(dto.getLastName());
        student.setDateOfBirth(dto.getDateOfBirth());
        student.setGender(dto.getGender());
        student.setPhone(dto.getPhone());
        student.setEmail(dto.getEmail());
        student.setAddress(dto.getAddress());
        student.setParentName(dto.getParentName());
        student.setParentPhone(dto.getParentPhone());
        student.setEmergencyContact(dto.getEmergencyContact());
        student.setBloodGroup(dto.getBloodGroup());
        student.setCourse(dto.getCourse());
        student.setCollege(dto.getCollege());
        student.setYearOfStudy(dto.getYearOfStudy());
        if (dto.getStatus() != null) {
            student.setStatus(dto.getStatus());
        }
    }
}
