package org.ego.smartlibrarysystem.repository;

import org.ego.smartlibrarysystem.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
}
