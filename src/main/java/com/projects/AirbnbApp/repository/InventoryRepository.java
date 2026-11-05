package com.projects.AirbnbApp.repository;

import com.projects.AirbnbApp.entity.Hotel;
import com.projects.AirbnbApp.entity.Inventory;
import com.projects.AirbnbApp.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    void deleteByRoom(Room room);

    @Query("""
        SELECT DISTINCT i.hotel FROM Inventory i
        WHERE i.city=:city
            AND i.date BETWEEN :startDate AND :endDate
            AND i.closed=false    
            AND ( i.totalCount - i.bookedCount - i.reservedCount ) >= :roomsCount
        GROUP BY i.hotel, i.room
        HAVING COUNT(i.date) = :dateCount
    """)
    Page<Hotel> findHotelsWithAvailableInventory(
            @Param("city") String city,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount,
            @Param("dateCount") Long dateCount,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE) //  Enables database FOR UPDATE locking
    @Query("""
        SELECT i FROM Inventory i
        WHERE i.room.id = :roomId
            AND i.date >= :startDate 
            AND i.date < :endDate     
            AND i.closed = false    
            AND (i.totalCount - i.bookedCount - i.reservedCount) >= :roomsCount
    """)
    List<Inventory> findAndLockAvailableInventory(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount
    );


    @Lock(LockModeType.PESSIMISTIC_WRITE) //  Enables database FOR UPDATE locking
    @Query("""
        SELECT i FROM Inventory i
        WHERE i.room.id = :roomId
            AND i.date >= :startDate 
            AND i.date < :endDate     
            AND i.closed = false    
            AND (i.totalCount - i.bookedCount) >= :roomsCount
    """)
    List<Inventory> findAndLockReservedInventory(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount
    );


    @Modifying
    @Query("""
        UPDATE Inventory i
            SET i.reservedCount=i.reservedCount-:roomsCount,
                i.bookedCount=i.bookedCount+:roomsCount
        WHERE i.room.id = :roomId
            AND i.date >= :startDate 
            AND i.date < :endDate 
            AND (i.totalCount-i.bookedCount)>=:roomsCount
            AND i.reservedCount>=:roomsCount
            AND i.closed=false
    """)
    void confirmBooking(@Param("roomId") Long roomId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("roomsCount") int roomsCount);


    @Modifying
    @Query("""
        UPDATE Inventory i
            SET i.bookedCount=i.bookedCount -:roomsCount
        WHERE i.room.id = :roomId
            AND i.date >= :startDate 
            AND i.date < :endDate 
            AND (i.totalCount-i.bookedCount)>=:roomsCount
            AND i.closed=false
    """)
    void cancelBooking(@Param("roomId") Long roomId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("roomsCount") int roomsCount);

    List<Inventory> findByHotelAndDateBetween(Hotel hotel, LocalDate startDate, LocalDate endDate);

    Collection<Object> findByRoomOrderByDate(Room room);


    @Query("""
                SELECT i
                FROM Inventory i
                WHERE i.room.id = :roomId
                  AND i.date BETWEEN :startDate AND :endDate
            """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    void getInventoryAndLockBeforeUpdate(@Param("roomId") Long roomId,
                                         @Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

    @Query("""
                UPDATE Inventory i
                SET i.surgeFactor = :surgeFactor,
                    i.closed = :closed
                WHERE i.room.id = :roomId
                  AND i.date BETWEEN :startDate AND :endDate
            """)
    void updateInventory(@Param("roomId") Long roomId,
                         @Param("startDate") LocalDate startDate,
                         @Param("endDate") LocalDate endDate,
                         @Param("closed") boolean closed,
                         @Param("surgeFactor")BigDecimal surgeFactor);
}