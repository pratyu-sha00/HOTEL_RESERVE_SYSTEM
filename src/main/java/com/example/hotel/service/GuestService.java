package com.example.hotel.service;

import com.example.hotel.model.Guest;
import com.example.hotel.repository.GuestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GuestService {

    private final GuestRepository guestRepository;

    public GuestService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    @Transactional
    public Guest register(Guest guest) {
        return guestRepository.save(guest);
    }

    @Transactional(readOnly = true)
    public List<Guest> findAll() {
        return guestRepository.findAll();
    }
}
