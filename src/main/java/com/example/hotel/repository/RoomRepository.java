package com.example.hotel.repository;

import com.example.hotel.model.BookingStatus;
import com.example.hotel.model.Room;
import com.example.hotel.model.RoomStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {
    boolean existsByRoomNumber(String roomNumber);

    List<Room> findAllByOrderByRoomNumberAsc();

    long countByStatus(RoomStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r where r.id = :roomId")
    Optional<Room> findByIdForBooking(@Param("roomId") Long roomId);

    @Query("""
            select r from Room r
            where r.status <> :maintenanceStatus
              and not exists (
                  select b.id from Booking b
                  where b.room = r
                    and b.status not in :inactiveStatuses
                    and b.checkInDate < :checkOut
                    and b.checkOutDate > :checkIn
              )
            order by r.roomNumber
            """)
    List<Room> findAvailableBetween(
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("maintenanceStatus") RoomStatus maintenanceStatus,
            @Param("inactiveStatuses") List<BookingStatus> inactiveStatuses);
}
