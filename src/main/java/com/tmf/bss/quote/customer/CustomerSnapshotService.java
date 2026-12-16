package com.tmf.bss.quote.customer;

import com.tmf.bss.quote.event.ProcessedEvent;
import com.tmf.bss.quote.event.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class CustomerSnapshotService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerSnapshotService.class);

    private final ProcessedEventRepository eventRepository;

    private final CustomerSnapshotRepository snapshotRepository;

    public CustomerSnapshotService(ProcessedEventRepository eventRepository,
                                   CustomerSnapshotRepository snapshotRepository) {
        this.eventRepository = eventRepository;
        this.snapshotRepository = snapshotRepository;
    }

    @Transactional
    public void handle(UUID eventId, PartyIndividualEvent event) {
        boolean isHandled = eventRepository.existsById(eventId);

        if (isHandled) {
            LOGGER.debug("Event id: {} already handled", eventId);
            return;
        }

        Optional<CustomerSnapshot> customerSnapshot = snapshotRepository.findById(event.id());

        if (customerSnapshot.isPresent()) {
            CustomerSnapshot loaded = customerSnapshot.get();
            boolean applied = loaded.applyIfNewer(event.givenName(),
                    event.familyName(),
                    event.birthDate(),
                    event.status(),
                    event.version());
            if (!applied) {
                LOGGER.debug("ignored older version {} for party {}", event.version(), loaded.getPartyId());
            }
        } else {
            CustomerSnapshot snapshot = CustomerSnapshot.create(event.id(),
                    event.givenName(),
                    event.familyName(),
                    event.birthDate(),
                    event.status(),
                    event.version()
            );
            snapshotRepository.save(snapshot);
        }

        eventRepository.save(ProcessedEvent.of(eventId, "IndividualCreateEvent"));
    }
}
