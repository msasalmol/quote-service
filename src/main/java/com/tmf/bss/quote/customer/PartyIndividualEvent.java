package com.tmf.bss.quote.customer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PartyIndividualEvent(UUID id,
                                   String givenName,
                                   String familyName,
                                   LocalDate birthDate,
                                   String status,
                                   Long version) {
}