package com.tmf.bss.quote.customer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
public class CustomerEventListener {
    private static final String EVENT_ID_HEADER = "X-Event-Id";

    private final CustomerSnapshotService customerSnapshotService;
    private final JsonMapper mapper;

    public CustomerEventListener(CustomerSnapshotService customerSnapshotService,
                                 JsonMapper mapper) {
        this.customerSnapshotService = customerSnapshotService;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "${party.kafka.topic}")
    public void onPartyEvent(ConsumerRecord<String, String> record) {
        Header header = record.headers().lastHeader(EVENT_ID_HEADER);

        if (header == null) {
            throw new IllegalArgumentException("Missing " + EVENT_ID_HEADER + " header at partition " + record.partition() + " offset " + record.offset());
        }
        String id = new String(header.value(), StandardCharsets.UTF_8);
        UUID eventId = UUID.fromString(id);

        PartyIndividualEvent partyIndividualEvent = mapper.readValue(record.value(), PartyIndividualEvent.class);

        if (partyIndividualEvent.id() == null ||
                partyIndividualEvent.version() == null) {
            throw new IllegalArgumentException("Invalid party event: id or version missing at partition " + record.partition() + " offset " + record.offset());
        }
        customerSnapshotService.handle(eventId, partyIndividualEvent);
    }
}
