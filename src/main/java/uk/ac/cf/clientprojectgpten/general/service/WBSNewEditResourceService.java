package uk.ac.cf.clientprojectgpten.general.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.general.model.Resource;
import uk.ac.cf.clientprojectgpten.general.repository.ResourceRepository;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class WBSNewEditResourceService {

    private final ResourceRepository resourceRepository;

    public Resource buildEditForm(
            Long resourceId
    ) {

        return resourceRepository.findById(resourceId)
                .orElseThrow(() -> new RuntimeException("Resource not found"));
    }

    public void updateResource(
            Long resourceId,
            Resource resourceForm
    ) {

        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new RuntimeException("Resource not found"));

        resource.setTitle(resourceForm.getTitle());
        resource.setUrl(resourceForm.getUrl());

        resourceRepository.save(resource);
    }

    public void deleteResource(
            Long resourceId
    ) {

        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new RuntimeException("Resource not found"));

        resourceRepository.delete(resource);
    }

    public void createResource(
            Resource resourceForm
    ) {

        resourceForm.setCreatedAt(LocalDateTime.now());
        resourceRepository.save(resourceForm);
    }
}
