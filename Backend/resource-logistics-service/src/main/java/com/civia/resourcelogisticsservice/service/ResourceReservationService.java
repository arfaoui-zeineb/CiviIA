
package com.civia.resourcelogisticsservice.service;

import com.civia.resourcelogisticsservice.domain.ReservationStatus;
import com.civia.resourcelogisticsservice.domain.Resource;
import com.civia.resourcelogisticsservice.domain.ResourceReservation;
import com.civia.resourcelogisticsservice.domain.ResourceStatus;
import com.civia.resourcelogisticsservice.repository.ResourceRepository;
import com.civia.resourcelogisticsservice.repository.ResourceReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResourceReservationService implements IResourceReservationService {

    private final ResourceReservationRepository reservationRepo;
    private final ResourceRepository resourceRepo;
    private final RestTemplate restTemplate;

    @Override
    public List<ResourceReservation> retrieveAllReservations() {
        return (List<ResourceReservation>) reservationRepo.findAll();
    }

    @Override
    public ResourceReservation addReservation(ResourceReservation reservation) {
        validate(reservation);

        if (!checkAvailability(reservation.getResourceId(),
                reservation.getStartDateTime(), reservation.getEndDateTime())) {
            throw new IllegalStateException(
                    "Resource is not available on the requested time slot");
        }

        reservation.setStatus(ReservationStatus.PENDING);
        return reservationRepo.save(reservation);
    }

    @Override
    public ResourceReservation updateReservation(ResourceReservation reservation) {
        return reservationRepo.save(reservation);
    }

    @Override
    public ResourceReservation retrieveReservation(Long idReservation) {
        return reservationRepo.findById(idReservation)
                .orElseThrow(() -> new NoSuchElementException(
                        "Reservation not found: " + idReservation));
    }

    @Override
    public void removeReservation(Long idReservation) {
        reservationRepo.deleteById(idReservation);
    }

    @Override
    public boolean checkAvailability(Long resourceId,
                                     LocalDateTime startDateTime,
                                     LocalDateTime endDateTime) {
        return isSlotFree(resourceId, startDateTime, endDateTime, null);
    }

    @Override
    @Transactional
    public ResourceReservation reserve(ResourceReservation reservation) {
        validate(reservation);

        Resource resource = resourceRepo.findById(reservation.getResourceId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Resource not found: " + reservation.getResourceId()));

        if (resource.getStatus() != ResourceStatus.AVAILABLE
                && resource.getStatus() != ResourceStatus.RESERVED) {
            throw new IllegalStateException(
                    "Resource cannot be reserved while " + resource.getStatus());
        }

        if (!isSlotFree(reservation.getResourceId(),
                reservation.getStartDateTime(),
                reservation.getEndDateTime(),
                reservation.getId())) {
            throw new IllegalStateException(
                    "Resource is already reserved on this time slot");
        }

        reservation.reserve();

        resource.changeStatus(ResourceStatus.RESERVED);
        resourceRepo.save(resource);

        ResourceReservation saved = reservationRepo.save(reservation);

        // Notify Municipal Communication Service after reservation confirmation
        notifyMunicipalCommunication(saved, resource);

        return saved;
    }

    @Override
    @Transactional
    public ResourceReservation cancelReservation(Long idReservation) {
        ResourceReservation reservation = retrieveReservation(idReservation);
        reservation.cancel();

        resourceRepo.findById(reservation.getResourceId()).ifPresent(resource -> {
            resource.changeStatus(ResourceStatus.AVAILABLE);
            resourceRepo.save(resource);
        });

        return reservationRepo.save(reservation);
    }

    private void validate(ResourceReservation reservation) {
        if (reservation.getResourceId() == null) {
            throw new IllegalArgumentException("resourceId is required");
        }

        validateInterventionExists(reservation.getInterventionId());

        LocalDateTime start = reservation.getStartDateTime();
        LocalDateTime end = reservation.getEndDateTime();

        if (start == null || end == null || !start.isBefore(end)) {
            throw new IllegalArgumentException(
                    "A reservation needs a valid startDateTime before endDateTime");
        }

        resourceRepo.findById(reservation.getResourceId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Resource not found: " + reservation.getResourceId()));
    }

    private void validateInterventionExists(Long interventionId) {
        if (interventionId == null) {
            throw new IllegalArgumentException("interventionId is required");
        }

        try {
            restTemplate.getForObject(
                    "http://intervention-service/api/interventions/{id}",
                    Object.class,
                    interventionId
            );

            log.info("Intervention {} successfully validated through Eureka",
                    interventionId);

        } catch (HttpClientErrorException.NotFound e) {
            throw new NoSuchElementException(
                    "Intervention not found: " + interventionId);

        } catch (RestClientException e) {
            log.error("Could not communicate with Intervention Service: {}",
                    e.getMessage());

            throw new IllegalStateException(
                    "Unable to validate intervention " + interventionId
                            + ". Please ensure Intervention Service is running.", e);
        }
    }

    private void notifyMunicipalCommunication(
            ResourceReservation reservation,
            Resource resource) {

        Map<String, Object> eventRequest = new HashMap<>();

        eventRequest.put("categoryId", 1L);
        eventRequest.put("venueId", null);
        eventRequest.put("departmentId", 1L);

        eventRequest.put("title",
                "Resource reservation: " + resource.getName());

        eventRequest.put("description",
                "A resource has been reserved. Resource: "
                        + resource.getName()
                        + ", Location: " + resource.getLocation()
                        + ", Intervention ID: "
                        + reservation.getInterventionId());

        eventRequest.put("startDate",
                reservation.getStartDateTime().atOffset(ZoneOffset.UTC));

        eventRequest.put("endDate",
                reservation.getEndDateTime().atOffset(ZoneOffset.UTC));

        eventRequest.put("capacity", 1);

        restTemplate.postForObject(
                "http://municipal-communication-events-service/api/v1/events",
                eventRequest,
                Object.class
        );

        log.info("Municipal event created for reservation {}",
                reservation.getId());
    }

    private boolean isSlotFree(Long resourceId,
                               LocalDateTime start,
                               LocalDateTime end,
                               Long excludedId) {
        return reservationRepo.findByResourceIdAndStatusIn(
                        resourceId, ReservationStatus.ACTIVE)
                .stream()
                .filter(r -> excludedId == null
                        || !Objects.equals(r.getId(), excludedId))
                .noneMatch(r -> r.overlaps(start, end));
    }
}
