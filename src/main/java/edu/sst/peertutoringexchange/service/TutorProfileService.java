package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Service layer for managing {@link TutorProfile} records and DTO mapping.
 */
@Service
public class TutorProfileService {

    private final TutorProfileRepository tutorProfileRepository;

    public TutorProfileService(TutorProfileRepository tutorProfileRepository) {
        this.tutorProfileRepository = tutorProfileRepository;
    }

    @Transactional
    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        ValidationSupport.requireRequestBody(request);
        String name = ValidationSupport.requireNonBlank(request.getName(), "name");
        String email = ValidationSupport.requireValidEmail(request.getEmail());
        ensureEmailAvailable(email, null);

        TutorProfile profile = new TutorProfile();
        profile.setName(name);
        profile.setEmail(email);
        profile.setBio(ValidationSupport.normalizeOptionalText(request.getBio()));
        profile.setTags(ValidationSupport.normalizeTags(request.getTags()));

        return toResponse(tutorProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return tutorProfileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return toResponse(getExistingProfile(id));
    }

    @Transactional
    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        ValidationSupport.requireRequestBody(request);
        TutorProfile existing = getExistingProfile(id);

        String name = ValidationSupport.requireNonBlank(request.getName(), "name");
        String email = ValidationSupport.requireValidEmail(request.getEmail());
        ensureEmailAvailable(email, existing.getId());

        existing.setName(name);
        existing.setEmail(email);
        existing.setBio(ValidationSupport.normalizeOptionalText(request.getBio()));
        existing.setTags(ValidationSupport.normalizeTags(request.getTags()));

        return toResponse(tutorProfileRepository.save(existing));
    }

    @Transactional
    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        ValidationSupport.requireRequestBody(request);
        TutorProfile existing = getExistingProfile(id);

        if (request.hasName()) {
            existing.setName(ValidationSupport.requireNonBlank(request.getName(), "name"));
        }
        if (request.hasEmail()) {
            String email = ValidationSupport.requireValidEmail(request.getEmail());
            ensureEmailAvailable(email, existing.getId());
            existing.setEmail(email);
        }
        if (request.hasBio()) {
            existing.setBio(ValidationSupport.normalizeOptionalText(request.getBio()));
        }
        if (request.hasTags()) {
            existing.setTags(ValidationSupport.normalizeTags(request.getTags()));
        }

        return toResponse(tutorProfileRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        String normalizedTag = ValidationSupport.requireNonBlank(tag, "tag");
        return tutorProfileRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    TutorProfile getExistingProfile(Long id) {
        return tutorProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tutor profile not found with id: " + id
                ));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        tutorProfileRepository.findByEmailIgnoreCase(email).ifPresent(found -> {
            if (currentProfileId == null || !found.getId().equals(currentProfileId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "A tutor profile with contact email '" + email + "' already exists"
                );
            }
        });
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                List.copyOf(profile.getTags())
        );
    }
}
