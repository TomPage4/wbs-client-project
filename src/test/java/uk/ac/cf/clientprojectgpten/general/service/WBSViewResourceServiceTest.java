package uk.ac.cf.clientprojectgpten.general.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.general.model.Resource;
import uk.ac.cf.clientprojectgpten.general.repository.ResourceRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WBSViewResourceServiceTest {

    @Mock
    private ResourceRepository resourceRepository;

    @InjectMocks
    private WBSViewResourceService wbsViewResourceService;

    @Test
    void wbsSearchResources_nullSearchReturnsAllResources() {

//        GIVEN
        Resource firstResource = new Resource();
        firstResource.setTitle("First Guide");
        Resource secondResource = new Resource();
        secondResource.setTitle("Second Guide");
        List<Resource> storedResources = Arrays.asList(firstResource, secondResource);

//        WHEN
        when(resourceRepository.findAll()).thenReturn(storedResources);
        List<Resource> result = wbsViewResourceService.wbsSearchResources(null);

//        THEN
        assertNotNull(result);
        assertEquals(2, result.size());
        assertSame(firstResource, result.get(0));
        assertSame(secondResource, result.get(1));
    }

    @Test
    void wbsSearchResources_filtersByNormalisedTitleIgnoringCaseAndSpecialCharacters() {

//        GIVEN
        Resource aboResource = new Resource();
        aboResource.setTitle("ABO Grouping Guide");

        Resource rhesusResource = new Resource();
        rhesusResource.setTitle("Rhesus Reference");

        Resource nullTitleResource = new Resource();
        nullTitleResource.setTitle(null);

        List<Resource> storedResources = new ArrayList<>();
        storedResources.add(aboResource);
        storedResources.add(rhesusResource);
        storedResources.add(nullTitleResource);

//        WHEN
        when(resourceRepository.findAll()).thenReturn(storedResources);
        List<Resource> result = wbsViewResourceService.wbsSearchResources("  abo!!  ");

//        THEN
        assertNotNull(result);
        assertEquals(1, result.size());
        assertSame(aboResource, result.get(0));
    }

    @Test
    void wbsSearchResources_searchTooLongThrowsIllegalArgumentException() {

//        GIVEN
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < 260; index++) {
            builder.append('a');
        }
        String longSearch = builder.toString();

//        WHEN
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> wbsViewResourceService.wbsSearchResources(longSearch)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Search query too long."));
    }
}
