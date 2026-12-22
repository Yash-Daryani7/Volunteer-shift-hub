package edu.sst.volunteershifthub.dto;
import java.util.Set;
import jakarta.validation.constraints.*;
public record OrganizerProfilePatchRequest(@Size(min = 1, max = 4000) String organizationName,
        @Email @Size(max = 254) String contactEmail,
        @Size(min = 1, max = 4000) String mission,
        Set<@NotBlank String> causes) {}
