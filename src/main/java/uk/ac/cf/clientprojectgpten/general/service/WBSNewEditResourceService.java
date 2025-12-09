package uk.ac.cf.clientprojectgpten.general.service;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.general.model.Resource;
import uk.ac.cf.clientprojectgpten.general.repository.ResourceRepository;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
@PreAuthorize("hasRole('WBS_ADMIN')")
public class WBSNewEditResourceService {

    private final ResourceRepository resourceRepository;

    public Resource buildEditForm(
            Long resourceId
    ) {

        if (resourceId == null || resourceId <= 0) {
            throw new IllegalArgumentException("Invalid resource ID");
        }

        return resourceRepository.findById(resourceId)
                .orElseThrow(() -> new RuntimeException("Resource not found"));
    }

    public void updateResource(
            Long resourceId,
            Resource resourceForm
    ) {

        if (resourceId == null || resourceId <= 0) {
            throw new IllegalArgumentException("Invalid resource ID");
        }
        validateResourceForm(resourceForm);

        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new RuntimeException("Resource not found"));

        resource.setTitle(resourceForm.getTitle().trim());
        resource.setUrl(resourceForm.getUrl().trim());

        resourceRepository.save(resource);
    }

    public void deleteResource(
            Long resourceId
    ) {

        if (resourceId == null || resourceId <= 0) {
            throw new IllegalArgumentException("Invalid resource ID");
        }

        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new RuntimeException("Resource not found"));

        resourceRepository.delete(resource);
    }

    public void createResource(
            Resource resourceForm
    ) {

        validateResourceForm(resourceForm);

        resourceForm.setTitle(resourceForm.getTitle().trim());
        resourceForm.setUrl(resourceForm.getUrl().trim());
        resourceForm.setCreatedAt(LocalDateTime.now());

        resourceRepository.save(resourceForm);
    }

    private void validateResourceForm(Resource resourceForm) {
        if (resourceForm == null) {
            throw new IllegalArgumentException("Resource form must not be null");
        }

        String title = resourceForm.getTitle();
        String url = resourceForm.getUrl();

        if (title == null || title.trim().isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (title.length() > 100) {
            throw new IllegalArgumentException("Title is too long");
        }

        if (url == null || url.trim().isBlank()) {
            throw new IllegalArgumentException("URL is required");
        }
        if (url.length() > 500) {
            throw new IllegalArgumentException("URL is too long");
        }

        String lowerUrl = url.toLowerCase();
        if (lowerUrl.startsWith("javascript:")) {
            throw new IllegalArgumentException("Invalid URL");
        }
    }
}
