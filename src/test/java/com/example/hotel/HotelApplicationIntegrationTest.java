package com.example.hotel;

import com.example.hotel.exception.RoomUnavailableException;
import com.example.hotel.model.Booking;
import com.example.hotel.model.Guest;
import com.example.hotel.model.Room;
import com.example.hotel.repository.GuestRepository;
import com.example.hotel.repository.RoomRepository;
import com.example.hotel.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:hoteltest;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class HotelApplicationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private GuestRepository guestRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Test
    void dashboardAndManagementPagesRender() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Good day, team")));

        mockMvc.perform(get("/rooms"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Room management")));

        mockMvc.perform(get("/guests"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Guest records")));
    }

    @Test
    void availabilityPageUsesThePersistedRoomHierarchy() throws Exception {
        mockMvc.perform(get("/availability")
                        .param("checkIn", LocalDate.now().plusDays(2).toString())
                        .param("checkOut", LocalDate.now().plusDays(4).toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Available for your dates")))
                .andExpect(content().string(containsString("STANDARD")));
    }

    @Test
    void checkedOutRoomBecomesAvailableAgainForThoseDates() {
        Room room = roomRepository.findAllByOrderByRoomNumberAsc().get(0);
        Guest guest = guestRepository.save(new Guest(
                "Availability Test", "555-0123", "availability-test@example.com"));
        LocalDate checkIn = LocalDate.now();
        LocalDate checkOut = checkIn.plusDays(2);

        Booking booking = bookingService.createBooking(
                guest.getId(), room.getId(), checkIn, checkOut);
        assertThrows(RoomUnavailableException.class, () ->
                bookingService.createBooking(guest.getId(), room.getId(), checkIn, checkOut));
        bookingService.checkIn(booking.getId());
        bookingService.checkOut(booking.getId());

        assertTrue(bookingService.findAvailableRooms(checkIn, checkOut).stream()
                .anyMatch(availableRoom -> availableRoom.getId().equals(room.getId())));
        bookingService.createBooking(guest.getId(), room.getId(), checkIn, checkOut);
    }
}
