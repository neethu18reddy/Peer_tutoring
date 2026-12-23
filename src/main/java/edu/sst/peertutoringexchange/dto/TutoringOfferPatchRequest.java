package edu.sst.peertutoringexchange.dto;

import java.util.List;

/**
 * Request DTO for partial update of a TutoringOffer (PATCH /api/listings/{id}).
 * Tracks field presence so omitted fields are preserved while explicit null
 * clears tags to an empty list and is rejected with 400 Bad Request for
 * required fields (title, description, ownerId).
 */
public class TutoringOfferPatchRequest {

    private String title;
    private boolean titlePresent;

    private String description;
    private boolean descriptionPresent;

    private List<String> tags;
    private boolean tagsPresent;

    private Long ownerId;
    private boolean ownerIdPresent;

    public TutoringOfferPatchRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titlePresent = true;
    }

    public boolean hasTitle() {
        return titlePresent;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true;
    }

    public boolean hasDescription() {
        return descriptionPresent;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
        this.tagsPresent = true;
    }

    public boolean hasTags() {
        return tagsPresent;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdPresent = true;
    }

    public boolean hasOwnerId() {
        return ownerIdPresent;
    }
}
