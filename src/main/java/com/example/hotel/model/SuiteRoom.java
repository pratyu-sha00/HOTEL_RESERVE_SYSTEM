package com.example.hotel.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("SUITE")
public class SuiteRoom extends Room {

    protected SuiteRoom() {
    }

    public SuiteRoom(String roomNumber, BigDecimal pricePerNight) {
        super(roomNumber, RoomType.SUITE, pricePerNight);
    }

    @Override
    public String getDescription() {
        return "Premium suite with separate living space";
    }
}
