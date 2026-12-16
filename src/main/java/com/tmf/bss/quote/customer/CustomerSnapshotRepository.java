package com.tmf.bss.quote.customer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CustomerSnapshotRepository extends JpaRepository<CustomerSnapshot, UUID> {
}
