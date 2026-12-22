package edu.sst.volunteershifthub.dto;
import java.util.Set;
import jakarta.validation.constraints.*;
public record OrganizerProfileResponse(Long id,
        String organizationName,
        String contactEmail,
        String mission,
        Set<String> causes) {}
