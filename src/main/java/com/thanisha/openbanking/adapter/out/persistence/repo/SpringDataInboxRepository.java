package com.thanisha.openbanking.adapter.out.persistence.repo;

import com.thanisha.openbanking.adapter.out.persistence.entity.InboxEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataInboxRepository extends JpaRepository<InboxEventEntity, Long> {
    Optional<InboxEventEntity> findByEventId(String eventId);
}
