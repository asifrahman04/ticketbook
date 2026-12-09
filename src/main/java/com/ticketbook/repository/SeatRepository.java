package com.ticketbook.repository;

import com.ticketbook.entity.Seat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByShowIdOrderBySeatLabel(Long showId);

    // PESSIMISTIC_WRITE = "SELECT ... FOR UPDATE". The database locks these rows until the
    // transaction ends, so a second user trying to book the same seats has to WAIT, and
    // then sees the seats as BOOKED. Ordered by id so two bookings always lock in the same
    // order (this avoids deadlocks).
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Seat s where s.id in :ids order by s.id")
    List<Seat> findByIdInForUpdate(@Param("ids") List<Long> ids);
}
