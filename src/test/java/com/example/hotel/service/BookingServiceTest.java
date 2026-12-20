package com.example.hotel.service;

import com.example.hotel.exception.InvalidBookingDatesException;
import com.example.hotel.exception.RoomUnavailableException;
import com.example.hotel.model.BookingStatus;
import com.example.hotel.model.Guest;
import com.example.hotel.model.RoomStatus;
import com.example.hotel.model.StandardRoom;
import com.example.hotel.repository.BookingRepository;
import com.example.hotel.repository.GuestRepository;
import com.example.hotel.repository.RoomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private GuestRepository guestRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void rejectsCheckOutThatIsNotAfterCheckIn() {
        LocalDate checkIn = LocalDate.now().plusDays(2);

        assertThrows(InvalidBookingDatesException.class, () ->
                bookingService.createBooking(1L, 10L, checkIn, checkIn));
    }

    @Test
    void rejectsOverlappingReservations() {
        LocalDate checkIn = LocalDate.now().plusDays(2);
        LocalDate checkOut = checkIn.plusDays(2);
        Guest guest = new Guest("Asha Patel", "555-0101", "asha@example.com");
        StandardRoom room = new StandardRoom("101", new BigDecimal("150.00"));

        when(guestRepository.findById(1L)).thenReturn(Optional.of(guest));
        when(roomRepository.findByIdForBooking(10L)).thenReturn(Optional.of(room));
        when(bookingRepository.existsOverlappingBooking(
                eq(10L), eq(checkIn), eq(checkOut),
                eq(List.of(BookingStatus.CANCELLED, BookingStatus.CHECKED_OUT)))).thenReturn(true);

        assertThrows(RoomUnavailableException.class, () ->
                bookingService.createBooking(1L, 10L, checkIn, checkOut));
    }

    @Test
    void savesAValidReservationWhenRoomIsFree() {
        LocalDate checkIn = LocalDate.now().plusDays(2);
        LocalDate checkOut = checkIn.plusDays(2);
        Guest guest = new Guest("Asha Patel", "555-0101", "asha@example.com");
        StandardRoom room = new StandardRoom("101", new BigDecimal("150.00"));

        when(guestRepository.findById(1L)).thenReturn(Optional.of(guest));
        when(roomRepository.findByIdForBooking(10L)).thenReturn(Optional.of(room));
        when(bookingRepository.existsOverlappingBooking(
                eq(10L), eq(checkIn), eq(checkOut),
                eq(List.of(BookingStatus.CANCELLED, BookingStatus.CHECKED_OUT)))).thenReturn(false);
        when(bookingRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var booking = bookingService.createBooking(1L, 10L, checkIn, checkOut);

        assertEquals(guest, booking.getGuest());
        assertEquals(room, booking.getRoom());
        assertEquals(RoomStatus.AVAILABLE, room.getStatus());
        verify(bookingRepository).save(any());
    }
}
