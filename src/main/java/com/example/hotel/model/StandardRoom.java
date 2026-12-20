package com.example.hotel.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("STANDARD")
public class StandardRoom extends Room {

    protected StandardRoom() {
    }

    public StandardRoom(String roomNumber, BigDecimal pricePerNight) {
        super(roomNumber, RoomType.STANDARD, pricePerNight);
    }

    @Override
    public String getDescription() {
        return "Comfortable room with essential amenities";
    }
}
