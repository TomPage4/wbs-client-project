package uk.ac.cf.clientprojectgpten.outcome.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;

public interface OutcomeRepository  extends JpaRepository<Outcome, Long> {

}
