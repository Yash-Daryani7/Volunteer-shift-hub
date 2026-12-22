package edu.sst.volunteershifthub.service;
import edu.sst.volunteershifthub.entity.*;
import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.repository.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
@Service
@Transactional
public class VolunteerShiftService {
    private final VolunteerShiftRepository repo;
    private final OrganizerProfileRepository profiles;
    public VolunteerShiftService(VolunteerShiftRepository repo, OrganizerProfileRepository profiles) {
        this.repo = repo; this.profiles = profiles;
    }
    private VolunteerShift require(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));
    }
    private VolunteerShiftResponse response(VolunteerShift e) {
        return new VolunteerShiftResponse(e.getId(), e.getTitle(), e.getDescription(), Set.copyOf(e.getCauseTags()), e.getOwner().getId());
    }
    private OrganizerProfile owner(Long id) {
        return profiles.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organizer not found"));
    }
    public VolunteerShiftResponse create(VolunteerShiftCreateRequest r) {
        VolunteerShift e = new VolunteerShift();
        e.setOwner(owner(r.ownerId()));
        e.setTitle(r.title().trim());
        e.setDescription(r.description().trim());
        e.setCauseTags(normalize(r.causeTags()));
        return response(repo.save(e));
    }
    public List<VolunteerShiftResponse> findAll() {
        return repo.findAll().stream().map(this::response).toList();
    }
    public VolunteerShiftResponse findById(Long id) { return response(require(id)); }
    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest r) {
        VolunteerShift e = require(id);
        e.setOwner(owner(r.ownerId()));
        e.setTitle(r.title().trim());
        e.setDescription(r.description().trim());
        e.setCauseTags(normalize(r.causeTags()));
        return response(repo.save(e));
    }
    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest r) {
        VolunteerShift e = require(id);
        if (r.ownerId() != null) e.setOwner(owner(r.ownerId()));
        if (r.title() != null) {
            if (r.title().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Blank field");
            e.setTitle(r.title().trim());
        }
        if (r.description() != null) {
            if (r.description().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Blank field");
            e.setDescription(r.description().trim());
        }
        if (r.causeTags() != null) e.setCauseTags(normalize(r.causeTags()));
        return response(repo.save(e));
    }
    private Set<String> normalize(Set<String> tags) {
        Set<String> result = new LinkedHashSet<>();
        for (String t : tags) result.add(t.trim().toLowerCase(Locale.ROOT));
        return result;
    }
    public List<VolunteerShiftResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag required");
        return repo.findDistinctByTag(tag.trim()).stream().map(this::response).toList();
    }
    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
        owner(ownerId);
        return repo.findByOwner_Id(ownerId).stream().map(this::response).toList();
    }
}

