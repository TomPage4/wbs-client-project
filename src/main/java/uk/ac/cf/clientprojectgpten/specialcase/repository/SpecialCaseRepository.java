package uk.ac.cf.clientprojectgpten.specialcase.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;

import java.util.List;

public interface SpecialCaseRepository extends JpaRepository<SpecialCase, Long> {

    List<SpecialCase> findByOutcomeId(Long outcomeId);

    boolean existsByOutcomeId(Long outcomeId);

    SpecialCase findFirstByOutcomeIdOrderByUpdatedAtDesc(Long outcomeId);


}
