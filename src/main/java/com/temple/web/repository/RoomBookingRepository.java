package com.temple.web.repository;
import com.temple.web.entity.RoomBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;

public interface RoomBookingRepository extends JpaRepository<RoomBooking, Long> {
    @Query("""
        SELECT COALESCE(SUM(b.numRooms), 0) FROM RoomBooking b
        WHERE b.roomType.id = :roomTypeId
          AND b.checkInDate < :checkOutDate
          AND b.checkOutDate > :checkInDate
          AND b.receipt.paymentStatus <> 'CANCELLED'
    """)
    int countBookedRoomsForRange(
        @Param("roomTypeId") Long roomTypeId,
        @Param("checkInDate") LocalDate checkInDate,
        @Param("checkOutDate") LocalDate checkOutDate
    );
}
