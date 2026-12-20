package com.example.hotel.repository;

import com.example.hotel.model.Booking;
import com.example.hotel.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("""
            select count(b) > 0 from Booking b
            where b.room.id = :roomId
              and b.status not in :inactiveStatuses
              and b.checkInDate < :requestedCheckOut
              and b.checkOutDate > :requestedCheckIn
            """)
    boolean existsOverlappingBooking(
            @Param("roomId") Long roomId,
            @Param("requestedCheckIn") LocalDate requestedCheckIn,
            @Param("requestedCheckOut") LocalDate requestedCheckOut,
            @Param("inactiveStatuses") Collection<BookingStatus> inactiveStatuses);

    @EntityGraph(attributePaths = {"guest", "room", "additionalServices"})
    List<Booking> findAllByOrderByCheckInDateDesc();

    @EntityGraph(attributePaths = {"guest", "room", "additionalServices"})
    @Query("select distinct b from Booking b where b.id = :bookingId")
    Optional<Booking> findDetailedById(@Param("bookingId") Long bookingId);

    long countByStatus(BookingStatus status);
}
