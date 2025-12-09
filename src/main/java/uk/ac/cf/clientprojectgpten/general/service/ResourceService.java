package uk.ac.cf.clientprojectgpten.general.service;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.general.model.Resource;
import uk.ac.cf.clientprojectgpten.general.repository.ResourceRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
@PreAuthorize("hasAnyRole('HOSPITAL_USER', 'HOSPITAL_ADMIN', 'WBS_ADMIN')")
public class ResourceService {

    ResourceRepository resourceRepository;

    public List<Resource> searchResources(String search) {

        if (search != null && search.length() > 255) {
            throw new IllegalArgumentException("Search query too long.");
        }

        String normalisedSearch = null;
        if (search != null) {
            search = search.trim();
            if (!search.isBlank()) {
                search = search.replaceAll("[^a-zA-Z0-9\\s]", "");
                normalisedSearch = search.toLowerCase();
            }
        }

        List<Resource> allResources = resourceRepository.findAll();
        List<Resource> filteredResources = new ArrayList<>();

        for (Resource resource : allResources) {
            if (normalisedSearch != null) {
                String title = resource.getTitle();

                if (title == null || !title.toLowerCase().contains(normalisedSearch)) {
                    continue;
                }
            }

            filteredResources.add(resource);
        }

        return filteredResources;
    }
}
