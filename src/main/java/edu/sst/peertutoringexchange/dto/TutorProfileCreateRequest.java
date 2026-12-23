package edu.sst.peertutoringexchange.dto;

import java.util.List;

/**
 * Request DTO for creating a TutorProfile (POST /api/profiles).
 */
public class TutorProfileCreateRequest {

    private String name;
    private String email;
    private String bio;
    private List<String> tags;

    public TutorProfileCreateRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
