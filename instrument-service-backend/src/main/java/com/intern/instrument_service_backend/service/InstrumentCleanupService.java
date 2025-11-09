package com.intern.instrument_service_backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intern.instrument_service_backend.dto.events.InstrumentEventPayload;
import com.intern.instrument_service_backend.entity.Instrument;
import com.intern.instrument_service_backend.entity.InstrumentEvent;
import com.intern.instrument_service_backend.entity.commonEnum.InstrumentStatus;
import com.intern.instrument_service_backend.repository.InstrumentEventRepository;
import com.intern.instrument_service_backend.repository.InstrumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class InstrumentCleanupService {

    private final InstrumentRepository instrumentRepository;
    private final InstrumentEventRepository instrumentEventRepository;
    private final ObjectMapper objectMapper;

    // Scheduled to run daily at 2 AM
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void autoDeleteDeactivatedInstruments() {
        log.info("Starting scheduled job: autoDeleteDeactivatedInstruments");

        LocalDateTime ninetyDaysAgo = LocalDateTime.now().minusDays(90);
        List<Instrument> instrumentsToDelete = instrumentRepository.findByStatusAndUpdatedAtBefore(InstrumentStatus.INACTIVE, ninetyDaysAgo);

        if (instrumentsToDelete.isEmpty()) {
            log.info("No inactive instruments found for auto-deletion.");
            return;
        }

        log.info("Found {} inactive instruments for auto-deletion.", instrumentsToDelete.size());

        for (Instrument instrument : instrumentsToDelete) {
            try {
                log.info("Attempting to delete instrument with ID: {} (Serial: {}, Model: {})",
                        instrument.getId(), instrument.getSerialNumber(), instrument.getModel());

                // Delete the instrument (raw_results will be cascade deleted)
                instrumentRepository.delete(instrument);

                // Log INSTRUMENT_AUTO_DELETED event
                InstrumentEvent instrumentDeletedEvent = new InstrumentEvent();
                instrumentDeletedEvent.setId(instrument.getId());
                instrumentDeletedEvent.setPreviousStatus(instrument.getStatus());
                instrumentDeletedEvent.setNewStatus(null); // Instrument is deleted
                instrumentDeletedEvent.setReason("Auto-deleted due to inactivity");
                instrumentDeletedEvent.setActor(UUID.fromString("00000000-0000-0000-0000-000000000002")); // System actor
                instrumentDeletedEvent.setCreatedAt(LocalDateTime.now());
                String deletedPayload = objectMapper.writeValueAsString(
                    new InstrumentEventPayload(
                        "INSTRUMENT_AUTO_DELETED",
                        instrument.getId(),
                        instrument.getName(),
                        instrument.getModel(),
                        instrument.getSerialNumber(),
                        instrument.getLocation(),
                        instrument.getStatus().name()
                    )
                );
                instrumentDeletedEvent.setPayload(deletedPayload);
                instrumentEventRepository.save(instrumentDeletedEvent);
                log.info("InstrumentEvent 'INSTRUMENT_AUTO_DELETED' logged for instrument ID: {}", instrument.getId());

                // Log RAW_RESULTS_AUTO_DELETED event (since raw_results are cascade deleted)
                InstrumentEvent rawResultsDeletedEvent = new InstrumentEvent();
                rawResultsDeletedEvent.setId(instrument.getId());
                rawResultsDeletedEvent.setPreviousStatus(null);
                rawResultsDeletedEvent.setNewStatus(null);
                rawResultsDeletedEvent.setReason("Associated raw results auto-deleted due to instrument inactivity");
                rawResultsDeletedEvent.setActor(UUID.fromString("00000000-0000-0000-0000-000000000002")); // System actor
                rawResultsDeletedEvent.setCreatedAt(LocalDateTime.now());
                String rawResultsPayload = objectMapper.writeValueAsString(
                    new InstrumentEventPayload(
                        "RAW_RESULTS_AUTO_DELETED",
                        instrument.getId(),
                        instrument.getName(),
                        instrument.getModel(),
                        instrument.getSerialNumber(),
                        instrument.getLocation(),
                        null // Status not relevant for raw results deletion
                    )
                );
                rawResultsDeletedEvent.setPayload(rawResultsPayload);
                instrumentEventRepository.save(rawResultsDeletedEvent);
                log.info("InstrumentEvent 'RAW_RESULTS_AUTO_DELETED' logged for instrument ID: {}", instrument.getId());

                // TODO: Publish events to message broker
                // Example: messageBrokerService.publish("instrument.events", new InstrumentAutoDeletedEvent(instrument.getId()));
                // Example: messageBrokerService.publish("raw_results.events", new RawResultsAutoDeletedEvent(instrument.getId()));

            } catch (Exception e) {
                log.error("Error auto-deleting instrument with ID: {}", instrument.getId(), e);
                // Continue with other instruments even if one fails
            }
        }
        log.info("Finished scheduled job: autoDeleteDeactivatedInstruments");
    }
}
