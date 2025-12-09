package uk.ac.cf.clientprojectgpten.general.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.general.model.Resource;
import uk.ac.cf.clientprojectgpten.general.repository.ResourceRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WBSNewEditResourceServiceTest {

    @Mock
    private ResourceRepository resourceRepository;

    @InjectMocks
    private WBSNewEditResourceService wbsNewEditResourceService;

    @Test
    void buildEditForm_validIdReturnsResource() {

//        GIVEN
        Long resourceId = 5L;

        Resource storedResource = new Resource();
        storedResource.setId(resourceId);
        storedResource.setTitle("Title");
        storedResource.setUrl("https://example.com");

//        WHEN
        when(resourceRepository.findById(resourceId)).thenReturn(Optional.of(storedResource));
        Resource result = wbsNewEditResourceService.buildEditForm(resourceId);

//        THEN
        assertNotNull(result);
        assertSame(storedResource, result);
        verify(resourceRepository).findById(resourceId);
    }

    @Test
    void createResource_validFormTrimsFieldsSetsCreatedAtAndSaves() {

//        GIVEN
        Resource form = new Resource();
        form.setTitle("  My title  ");
        form.setUrl("  https://example.com  ");

//        WHEN
        wbsNewEditResourceService.createResource(form);

//        THEN
        assertEquals("My title", form.getTitle());
        assertEquals("https://example.com", form.getUrl());
        assertNotNull(form.getCreatedAt());
        verify(resourceRepository).save(form);
    }

    @Test
    void updateResource_validIdAndFormUpdatesAndSaves() {

//        GIVEN
        Long resourceId = 10L;
        Resource existingResource = new Resource();
        existingResource.setId(resourceId);
        existingResource.setTitle("Old");
        existingResource.setUrl("https://old.com");

//        WHEN
        when(resourceRepository.findById(resourceId)).thenReturn(Optional.of(existingResource));
        Resource form = new Resource();
        form.setTitle("  New title  ");
        form.setUrl("  https://new.com  ");
        wbsNewEditResourceService.updateResource(resourceId, form);

//        THEN
        assertEquals("New title", existingResource.getTitle());
        assertEquals("https://new.com", existingResource.getUrl());
        verify(resourceRepository).save(existingResource);
    }

    @Test
    void deleteResource_validIdLoadsAndDeletes() {

//        GIVEN
        Long resourceId = 7L;
        Resource existingResource = new Resource();
        existingResource.setId(resourceId);

//        WHEN
        when(resourceRepository.findById(resourceId)).thenReturn(Optional.of(existingResource));
        wbsNewEditResourceService.deleteResource(resourceId);

//        THEN
        verify(resourceRepository).delete(existingResource);
    }
}
