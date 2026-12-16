package com.tmf.bss.quote.customer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;


@Entity
@Table(name = "customer_snapshot")
public class CustomerSnapshot {

    @Id
    @Column(name = "party_id", nullable = false)
    private UUID partyId;

    @Column(name = "given_name", nullable = false, length = 100)
    private String givenName;

    @Column(name = "family_name", nullable = false, length = 100)
    private String familyName;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "party_version", nullable = false)
    private Long partyVersion;

    protected CustomerSnapshot() {
    }

    public static CustomerSnapshot create(UUID partyId,
                                          String givenName,
                                          String familyName,
                                          LocalDate birthDate,
                                          String status,
                                          Long partyVersion) {
        CustomerSnapshot customer = new CustomerSnapshot();
        customer.partyId = partyId;
        customer.givenName = givenName;
        customer.familyName = familyName;
        customer.birthDate = birthDate;
        customer.status = status;
        customer.partyVersion = partyVersion;
        customer.updatedAt = Instant.now();
        return customer;
    }

    public boolean applyIfNewer(String givenName,
                                String familyName,
                                LocalDate birthDate,
                                String status,
                                long partyVersion) {
        if (this.partyVersion < partyVersion) {
            this.givenName = givenName;
            this.familyName = familyName;
            this.birthDate = birthDate;
            this.status = status;
            this.partyVersion = partyVersion;
            this.updatedAt = Instant.now();
            return true;
        }
        return false;
    }


    public UUID getPartyId() {
        return partyId;
    }

    public String getGivenName() {
        return givenName;
    }

    public String getFamilyName() {
        return familyName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getStatus() {
        return status;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getPartyVersion() {
        return partyVersion;
    }
}
