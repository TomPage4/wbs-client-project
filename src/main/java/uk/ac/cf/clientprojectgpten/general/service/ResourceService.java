package uk.ac.cf.clientprojectgpten.general.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.general.model.Resource;
import uk.ac.cf.clientprojectgpten.general.repository.ResourceRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class ResourceService {

    ResourceRepository resourceRepository;

    public List<Resource> SearchResources(String search) {

        List<Resource> resources = new ArrayList<>();

        String normalisedSearch = null;
        if (search != null && !search.isBlank()) {
            normalisedSearch = search.toLowerCase();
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
