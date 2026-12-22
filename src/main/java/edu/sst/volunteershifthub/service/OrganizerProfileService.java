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
public class OrganizerProfileService {
    private final OrganizerProfileRepository repo;

    public OrganizerProfileService(OrganizerProfileRepository repo) {
        this.repo = repo;
    }
    private OrganizerProfile require(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));
    }
    private OrganizerProfileResponse response(OrganizerProfile e) {
        return new OrganizerProfileResponse(e.getId(), e.getOrganizationName(), e.getContactEmail(), e.getMission(), Set.copyOf(e.getCauses()) );
    }
    private void checkEmail(String email, Long id) {
        if (email == null) return;
        repo.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        });
    }
    private OrganizerProfileResponse save(OrganizerProfile e) {
        try { return response(repo.saveAndFlush(e)); }
        catch (DataIntegrityViolationException ex) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists", ex); }
    }
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest r) {
        OrganizerProfile e = new OrganizerProfile();
        checkEmail(r.contactEmail().trim(), null);
        e.setOrganizationName(r.organizationName().trim());
        e.setContactEmail(r.contactEmail().trim().toLowerCase(Locale.ROOT));
        e.setMission(r.mission().trim());
        e.setCauses(normalize(r.causes()));
        return save(e);
    }
    public List<OrganizerProfileResponse> findAll() {
        return repo.findAll().stream().map(this::response).toList();
    }
    public OrganizerProfileResponse findById(Long id) { return response(require(id)); }
    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest r) {
        OrganizerProfile e = require(id);
        checkEmail(r.contactEmail().trim(), id);
        e.setOrganizationName(r.organizationName().trim());
        e.setContactEmail(r.contactEmail().trim().toLowerCase(Locale.ROOT));
        e.setMission(r.mission().trim());
        e.setCauses(normalize(r.causes()));
        return save(e);
    }
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest r) {
        OrganizerProfile e = require(id);
        if (r.contactEmail() != null) checkEmail(r.contactEmail().trim(), id);
        if (r.organizationName() != null) {
            if (r.organizationName().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Blank field");
            e.setOrganizationName(r.organizationName().trim());
        }
        if (r.contactEmail() != null) {
            if (r.contactEmail().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Blank field");
            e.setContactEmail(r.contactEmail().trim().toLowerCase(Locale.ROOT));
        }
        if (r.mission() != null) {
            if (r.mission().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Blank field");
            e.setMission(r.mission().trim());
        }
        if (r.causes() != null) e.setCauses(normalize(r.causes()));
        return save(e);
    }
    private Set<String> normalize(Set<String> tags) {
        Set<String> result = new LinkedHashSet<>();
        for (String t : tags) result.add(t.trim().toLowerCase(Locale.ROOT));
        return result;
    }
    public List<OrganizerProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag required");
        return repo.findDistinctByTag(tag.trim()).stream().map(this::response).toList();
    }

}


