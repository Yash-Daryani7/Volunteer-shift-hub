package edu.sst.volunteershifthub.repository;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile, Long> {
    @Query("select distinct e from OrganizerProfile e join e.causes t where lower(t) = lower(:tag)")
    List<OrganizerProfile> findDistinctByTag(@Param("tag") String tag);
    @Query("select p from OrganizerProfile p where lower(p.contactEmail) = lower(:email)")
    Optional<OrganizerProfile> findByEmailIgnoreCase(@Param("email") String email);
}

