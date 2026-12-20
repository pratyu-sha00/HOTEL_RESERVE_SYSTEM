package com.example.hotel.service;

import com.example.hotel.exception.InvalidBookingDatesException;
import com.example.hotel.exception.InvalidBookingException;
import com.example.hotel.exception.ResourceNotFoundException;
import com.example.hotel.exception.RoomUnavailableException;
import com.example.hotel.model.AdditionalService;
import com.example.hotel.model.Booking;
import com.example.hotel.model.BookingStatus;
import com.example.hotel.model.Guest;
import com.example.hotel.model.Room;
import com.example.hotel.model.RoomStatus;
import com.example.hotel.model.ServiceType;
import com.example.hotel.repository.BookingRepository;
import com.example.hotel.repository.GuestRepository;
import com.example.hotel.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final GuestRepository guestRepository;
    private final RoomRepository roomRepository;

    public BookingService(
            BookingRepository bookingRepository,
            GuestRepository guestRepository,
            RoomRepository roomRepository) {
        this.bookingRepository = bookingRepository;
        this.guestRepository = guestRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional
    public Booking createBooking(Long guestId, Long roomId, LocalDate checkIn, LocalDate checkOut) {
        validateDates(checkIn, checkOut);
        if (guestId == null || roomId == null) {
            throw new InvalidBookingException("Choose a guest and a room for the reservation.");
        }

        Guest guest = guestRepository.findById(guestId)
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found."));
        Room room = roomRepository.findByIdForBooking(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found."));

        if (room.getStatus() == RoomStatus.MAINTENANCE) {
            throw new RoomUnavailableException("This room is currently under maintenance.");
        }
        if (bookingRepository.existsOverlappingBooking(
                roomId, checkIn, checkOut, inactiveBookingStatuses())) {
            throw new RoomUnavailableException("The selected room is already booked for those dates.");
        }

        return bookingRepository.save(new Booking(guest, room, checkIn, checkOut));
    }

    @Transactional(readOnly = true)
    public List<Room> findAvailableRooms(LocalDate checkIn, LocalDate checkOut) {
        validateDates(checkIn, checkOut);
        return roomRepository.findAvailableBetween(
                checkIn, checkOut, RoomStatus.MAINTENANCE, inactiveBookingStatuses());
    }

    @Transactional
    public Booking checkIn(Long bookingId) {
        Booking booking = findBooking(bookingId);
        if (booking.getStatus() != BookingStatus.RESERVED) {
            throw new InvalidBookingException("Only a reserved booking can be checked in.");
        }
        LocalDate today = LocalDate.now();
        if (today.isBefore(booking.getCheckInDate()) || !today.isBefore(booking.getCheckOutDate())) {
            throw new InvalidBookingDatesException("Check-in is not available on this date.");
        }

        booking.setStatus(BookingStatus.CHECKED_IN);
        booking.getRoom().setStatus(RoomStatus.OCCUPIED);
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking checkOut(Long bookingId) {
        Booking booking = findBooking(bookingId);
        if (booking.getStatus() != BookingStatus.CHECKED_IN) {
            throw new InvalidBookingException("Only a checked-in guest can be checked out.");
        }

        booking.setStatus(BookingStatus.CHECKED_OUT);
        booking.getRoom().setStatus(RoomStatus.AVAILABLE);
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking addService(Long bookingId, ServiceType serviceType, BigDecimal unitPrice, int quantity) {
        Booking booking = findBooking(bookingId);
        if (booking.getStatus() == BookingStatus.CHECKED_OUT
                || booking.getStatus() == BookingStatus.CANCELLED) {
            throw new InvalidBookingException("Services cannot be added to a closed booking.");
        }
        if (serviceType == null || unitPrice == null || unitPrice.signum() <= 0 || quantity < 1) {
            throw new InvalidBookingException("Select a service with a positive price and quantity.");
        }

        booking.addAdditionalService(new AdditionalService(serviceType, unitPrice, quantity));
        return bookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public Booking findById(Long bookingId) {
        return findBooking(bookingId);
    }

    @Transactional(readOnly = true)
    public List<Booking> findAll() {
        return bookingRepository.findAllByOrderByCheckInDateDesc();
    }

    private Booking findBooking(Long bookingId) {
        return bookingRepository.findDetailedById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || !checkIn.isBefore(checkOut)) {
            throw new InvalidBookingDatesException("Check-out must be after check-in.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new InvalidBookingDatesException("Check-in date cannot be in the past.");
        }
    }

    private List<BookingStatus> inactiveBookingStatuses() {
        return List.of(BookingStatus.CANCELLED, BookingStatus.CHECKED_OUT);
    }
}
