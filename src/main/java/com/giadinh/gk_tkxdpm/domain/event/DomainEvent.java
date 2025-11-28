package com.giadinh.gk_tkxdpm.domain.event;

import java.time.Instant;

public interface DomainEvent {
    Instant occurredOn();
}

