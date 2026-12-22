package edu.sst.volunteershifthub.dto;
import java.util.Set;
import jakarta.validation.constraints.*;
public record OrganizerProfileReplaceRequest(@NotBlank @Size(max = 4000) String organizationName,
        @NotBlank @Email @Size(max = 254) String contactEmail,
        @NotBlank @Size(max = 4000) String mission,
        @NotNull Set<@NotBlank String> causes) {}
