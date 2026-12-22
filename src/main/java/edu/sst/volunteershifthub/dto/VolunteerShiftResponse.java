package edu.sst.volunteershifthub.dto;
import java.util.Set;
import jakarta.validation.constraints.*;
public record VolunteerShiftResponse(Long id,
        String title,
        String description,
        Set<String> causeTags,
        Long ownerId) {}
