package edu.sst.peertutoringexchange.dto;

import java.util.List;

/**
 * Request DTO for partial update of a TutorProfile (PATCH /api/profiles/{id}).
 * Tracks field presence so omitted fields are preserved while explicit null
 * clears optional fields (bio -> null, tags -> empty list) and is rejected
 * with 400 Bad Request for required fields (name, email).
 */
public class TutorProfilePatchRequest {

    private String name;
    private boolean namePresent;

    private String email;
    private boolean emailPresent;

    private String bio;
    private boolean bioPresent;

    private List<String> tags;
    private boolean tagsPresent;

    public TutorProfilePatchRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.namePresent = true;
    }

    public boolean hasName() {
        return namePresent;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailPresent = true;
    }

    public boolean hasEmail() {
        return emailPresent;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioPresent = true;
    }

    public boolean hasBio() {
        return bioPresent;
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
}
