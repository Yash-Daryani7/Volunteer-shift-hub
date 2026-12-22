package edu.sst.volunteershifthub.dto;
import java.util.Set;
import jakarta.validation.constraints.*;
public record VolunteerShiftReplaceRequest(@NotBlank @Size(max = 4000) String title,
        @NotBlank @Size(max = 4000) String description,
        @NotNull Set<@NotBlank String> causeTags,
        @NotNull @Positive Long ownerId) {}
