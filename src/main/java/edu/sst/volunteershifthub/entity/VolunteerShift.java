package edu.sst.volunteershifthub.entity;
import jakarta.persistence.*;
import java.util.*;
@Entity
@Table(name = "volunteer_shifts")
public class VolunteerShift {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(length = 4000)
    private String description;
    @ElementCollection
    @CollectionTable(name = "shift_tags", joinColumns = @JoinColumn(name = "record_id"))
    @Column(name = "tag", nullable = false)
    private Set<String> causeTags = new LinkedHashSet<>();
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private OrganizerProfile owner;
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String value) { this.title = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { this.description = value; }
    public Set<String> getCauseTags() { return causeTags; }
    public void setCauseTags(Set<String> value) { this.causeTags = new LinkedHashSet<>(value); }
    public OrganizerProfile getOwner() { return owner; }
    public void setOwner(OrganizerProfile value) { owner = value; }
}

