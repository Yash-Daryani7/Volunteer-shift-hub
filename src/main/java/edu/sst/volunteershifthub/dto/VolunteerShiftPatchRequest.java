package edu.sst.volunteershifthub.dto;
import java.util.Set;
import jakarta.validation.constraints.*;
public record VolunteerShiftPatchRequest(@Size(min = 1, max = 4000) String title,
        @Size(min = 1, max = 4000) String description,
        Set<@NotBlank String> causeTags,
        @Positive Long ownerId) {}
