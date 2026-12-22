package edu.sst.volunteershifthub.entity;
import jakarta.persistence.*;
import java.util.*;
@Entity
@Table(name = "organizer_profiles", uniqueConstraints = @UniqueConstraint(columnNames = "contact_email"))
public class OrganizerProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String organizationName;
    @Column(name = "contact_email", nullable = false, length = 254)
    private String contactEmail;
    @Column(length = 4000)
    private String mission;
    @ElementCollection
    @CollectionTable(name = "profile_causes", joinColumns = @JoinColumn(name = "record_id"))
    @Column(name = "tag", nullable = false)
    private Set<String> causes = new LinkedHashSet<>();

    public Long getId() { return id; }
    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String value) { this.organizationName = value; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String value) { this.contactEmail = value; }
    public String getMission() { return mission; }
    public void setMission(String value) { this.mission = value; }
    public Set<String> getCauses() { return causes; }
    public void setCauses(Set<String> value) { this.causes = new LinkedHashSet<>(value); }

}

