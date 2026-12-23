package edu.sst.peertutoringexchange.dto;

import java.util.List;

/**
 * Request DTO for full replacement of a TutoringOffer (PUT /api/listings/{id}).
 */
public class TutoringOfferReplaceRequest {

    private String title;
    private String description;
    private List<String> tags;
    private Long ownerId;

    public TutoringOfferReplaceRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
