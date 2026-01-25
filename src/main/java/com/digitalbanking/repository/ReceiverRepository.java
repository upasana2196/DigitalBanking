package com.digitalbanking.repository;

import com.digitalbanking.entity.Receiver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReceiverRepository extends JpaRepository<Receiver, Long> {

    Optional<Receiver> findByReceiverIdAndCustomerId(Long receiverId, Long customerId);

    List<Receiver> findByCustomerId(Long customerId);

    List<Receiver> findByCustomerIdAndStatus(Long customerId, String status);

    @Query("SELECT r FROM Receiver r WHERE r.customerId = :customerId AND r.status = 'ACTIVE'")
    List<Receiver> findActiveReceiversByCustomerId(@Param("customerId") Long customerId);

}

