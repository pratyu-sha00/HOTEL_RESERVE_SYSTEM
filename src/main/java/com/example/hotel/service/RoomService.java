package com.example.hotel.service;

import com.example.hotel.exception.InvalidBookingException;
import com.example.hotel.model.DeluxeRoom;
import com.example.hotel.model.Room;
import com.example.hotel.model.RoomType;
import com.example.hotel.model.StandardRoom;
import com.example.hotel.model.SuiteRoom;
import com.example.hotel.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Transactional
    public Room addRoom(String roomNumber, RoomType roomType, BigDecimal pricePerNight) {
        if (roomRepository.existsByRoomNumber(roomNumber)) {
            throw new InvalidBookingException("Room number " + roomNumber + " already exists.");
        }
        if (pricePerNight == null || pricePerNight.signum() <= 0) {
            throw new InvalidBookingException("Room price must be greater than zero.");
        }

        Room room = switch (roomType) {
            case STANDARD -> new StandardRoom(roomNumber, pricePerNight);
            case DELUXE -> new DeluxeRoom(roomNumber, pricePerNight);
            case SUITE -> new SuiteRoom(roomNumber, pricePerNight);
        };
        return roomRepository.save(room);
    }

    @Transactional(readOnly = true)
    public List<Room> findAll() {
        return roomRepository.findAllByOrderByRoomNumberAsc();
    }
}
