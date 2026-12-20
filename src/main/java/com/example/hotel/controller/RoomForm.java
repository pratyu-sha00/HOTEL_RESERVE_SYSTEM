package com.example.hotel.controller;

import com.example.hotel.model.RoomType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class RoomForm {

    @NotBlank(message = "Room number is required")
    private String roomNumber;

    @NotNull(message = "Choose a room type")
    private RoomType roomType = RoomType.STANDARD;

    @NotNull(message = "Enter a nightly rate")
    @DecimalMin(value = "0.01", message = "Nightly rate must be greater than zero")
    private BigDecimal pricePerNight;

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(BigDecimal pricePerNight) {
        this.pricePerNight = pricePerNight;
    }
}
