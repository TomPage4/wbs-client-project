
package uk.ac.cf.clientprojectgpten.hospital.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;

public interface HospitalRepository extends JpaRepository<Hospital, Long> {
}
