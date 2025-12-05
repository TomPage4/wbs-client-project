package uk.ac.cf.clientprojectgpten.outcome.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;

import java.util.List;

public interface OutcomeRepository  extends JpaRepository<Outcome, Long> {

    List<Outcome> findByCategoryId(Long categoryId);
}
