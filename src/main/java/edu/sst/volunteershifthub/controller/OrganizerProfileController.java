package edu.sst.volunteershifthub.controller;
import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.service.OrganizerProfileService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/profiles")
public class OrganizerProfileController {
    private final OrganizerProfileService service;
    public OrganizerProfileController(OrganizerProfileService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public OrganizerProfileResponse create(@Valid @RequestBody OrganizerProfileCreateRequest r) { return service.create(r); }
    @GetMapping
    public List<OrganizerProfileResponse> findAll() { return service.findAll(); }
    @GetMapping("/{id}")
    public OrganizerProfileResponse findById(@PathVariable Long id) { return service.findById(id); }
    @PutMapping("/{id}")
    public OrganizerProfileResponse replace(@PathVariable Long id, @Valid @RequestBody OrganizerProfileReplaceRequest r) { return service.replace(id, r); }
    @PatchMapping("/{id}")
    public OrganizerProfileResponse patch(@PathVariable Long id, @Valid @RequestBody OrganizerProfilePatchRequest r) { return service.patch(id, r); }
    @GetMapping("/search")
    public List<OrganizerProfileResponse> searchByTag(@RequestParam String tag) { return service.searchByTag(tag); }

}
