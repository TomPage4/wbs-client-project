package uk.ac.cf.clientprojectgpten.general.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uk.ac.cf.clientprojectgpten.general.model.Resource;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long> {
}
