package uk.ac.cf.clientprojectgpten.hospital.service;

import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.hospital.repository.HospitalRepository;

import java.util.List;

@Service
@AllArgsConstructor
@PreAuthorize("hasRole('WBS_ADMIN')")
public class WBSViewHospitalService {

    HospitalRepository hospitalRepository;

    public List<Hospital> findHospitals(String sort, String direction) {

        String sortProperty;

        if (sort == null || sort.isBlank()) {
            sortProperty = "id";
        } else if (sort.equalsIgnoreCase("name")) {
            sortProperty = "name";
        } else if (sort.equalsIgnoreCase("lastupdated")) {
            sortProperty = "updatedAt";
        } else {
            sortProperty = "id";
        }

        Sort.Direction sortDirection;
        if ("desc".equalsIgnoreCase(direction)) {
            sortDirection = Sort.Direction.DESC;
        } else {
            sortDirection = Sort.Direction.ASC;
        }

        return hospitalRepository.findAll(
                Sort.by(sortDirection, sortProperty)
        );
    }
}
