package edu.sst.volunteershifthub.repository;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface VolunteerShiftRepository extends JpaRepository<VolunteerShift, Long> {
    @Query("select distinct e from VolunteerShift e join e.causeTags t where lower(t) = lower(:tag)")
    List<VolunteerShift> findDistinctByTag(@Param("tag") String tag);
    List<VolunteerShift> findByOwner_Id(Long ownerId);
}
