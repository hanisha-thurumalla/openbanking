package com.thanisha.openbanking.adapter.out.persistence.repo;

import com.thanisha.openbanking.adapter.out.persistence.entity.OutboxMessageEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SpringDataOutboxRepository extends JpaRepository<OutboxMessageEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from OutboxMessageEntity o where o.status = :status order by o.id asc")
    List<OutboxMessageEntity> findBatchByStatus(@Param("status") String status, Pageable pageable);
}

