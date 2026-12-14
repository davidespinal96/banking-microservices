package com.bank.customer.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEventRecord,UUID> {
    List<OutboxEventRecord> findTop100ByPublishedAtIsNullOrderByCreatedAtAsc();
}
