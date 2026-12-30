package com.resorthub.repository;

import com.resorthub.model.CommissionTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface CommissionTransactionRepository extends JpaRepository<CommissionTransaction, Long> {
    Optional<CommissionTransaction> findByBookingId(Long bookingId);
    boolean existsByBookingId(Long bookingId);
    List<CommissionTransaction> findAllByOrderByIdDesc();
}
