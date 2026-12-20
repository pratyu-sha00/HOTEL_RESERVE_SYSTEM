package com.example.hotel.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("DELUXE")
public class DeluxeRoom extends Room {

    protected DeluxeRoom() {
    }

    public DeluxeRoom(String roomNumber, BigDecimal pricePerNight) {
        super(roomNumber, RoomType.DELUXE, pricePerNight);
    }

    @Override
    public String getDescription() {
        return "Spacious room with upgraded amenities";
    }
}
