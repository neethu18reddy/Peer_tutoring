package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Service layer for managing {@link TutoringOffer} listings and DTO mapping.
 */
@Service
public class TutoringOfferService {

    private final TutoringOfferRepository tutoringOfferRepository;
    private final TutorProfileRepository tutorProfileRepository;

    public TutoringOfferService(
            TutoringOfferRepository tutoringOfferRepository,
            TutorProfileRepository tutorProfileRepository
    ) {
        this.tutoringOfferRepository = tutoringOfferRepository;
        this.tutorProfileRepository = tutorProfileRepository;
    }

    @Transactional
    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        ValidationSupport.requireRequestBody(request);
        String title = ValidationSupport.requireNonBlank(request.getTitle(), "title");
        String description = ValidationSupport.requireNonBlank(request.getDescription(), "description");
        Long ownerId = ValidationSupport.requireNonNullId(request.getOwnerId(), "ownerId");
        TutorProfile owner = getExistingOwner(ownerId);

        TutoringOffer offer = new TutoringOffer();
        offer.setTitle(title);
        offer.setDescription(description);
        offer.setTags(ValidationSupport.normalizeTags(request.getTags()));
        offer.setOwner(owner);

        return toResponse(tutoringOfferRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() {
        return tutoringOfferRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return toResponse(getExistingOffer(id));
    }

    @Transactional
    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        ValidationSupport.requireRequestBody(request);
        TutoringOffer existing = getExistingOffer(id);

        String title = ValidationSupport.requireNonBlank(request.getTitle(), "title");
        String description = ValidationSupport.requireNonBlank(request.getDescription(), "description");
        Long ownerId = ValidationSupport.requireNonNullId(request.getOwnerId(), "ownerId");
        TutorProfile owner = getExistingOwner(ownerId);

        existing.setTitle(title);
        existing.setDescription(description);
        existing.setTags(ValidationSupport.normalizeTags(request.getTags()));
        existing.setOwner(owner);

        return toResponse(tutoringOfferRepository.save(existing));
    }

    @Transactional
    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        ValidationSupport.requireRequestBody(request);
        TutoringOffer existing = getExistingOffer(id);

        if (request.hasTitle()) {
            existing.setTitle(ValidationSupport.requireNonBlank(request.getTitle(), "title"));
        }
        if (request.hasDescription()) {
            existing.setDescription(ValidationSupport.requireNonBlank(request.getDescription(), "description"));
        }
        if (request.hasTags()) {
            existing.setTags(ValidationSupport.normalizeTags(request.getTags()));
        }
        if (request.hasOwnerId()) {
            Long ownerId = ValidationSupport.requireNonNullId(request.getOwnerId(), "ownerId");
            existing.setOwner(getExistingOwner(ownerId));
        }

        return toResponse(tutoringOfferRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        String normalizedTag = ValidationSupport.requireNonBlank(tag, "tag");
        return tutoringOfferRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        getExistingOwner(ownerId);
        return tutoringOfferRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private TutoringOffer getExistingOffer(Long id) {
        return tutoringOfferRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tutoring offer not found with id: " + id
                ));
    }

    private TutorProfile getExistingOwner(Long ownerId) {
        return tutorProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tutor profile not found with id: " + ownerId
                ));
    }

    private TutoringOfferResponse toResponse(TutoringOffer offer) {
        return new TutoringOfferResponse(
                offer.getId(),
                offer.getTitle(),
                offer.getDescription(),
                List.copyOf(offer.getTags()),
                offer.getOwner().getId()
        );
    }
}
