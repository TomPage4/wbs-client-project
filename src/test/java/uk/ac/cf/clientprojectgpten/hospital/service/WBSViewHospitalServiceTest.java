package uk.ac.cf.clientprojectgpten.hospital.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import uk.ac.cf.clientprojectgpten.hospital.repository.HospitalRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WBSViewHospitalServiceTest {

    @Mock
    HospitalRepository hospitalRepository;

    @InjectMocks
    WBSViewHospitalService service;

    @Test
    void givenNullSort_whenFindHospitals_thenDefaultsToIdAsc() {

//        GIVEN
        when(hospitalRepository.findAll(any(Sort.class))).thenReturn(java.util.List.of());

//        WHEN
        service.findHospitals(null, "asc");

//        THEN
        ArgumentCaptor<Sort> captor = ArgumentCaptor.forClass(Sort.class);
        verify(hospitalRepository).findAll(captor.capture());

        Sort sort = captor.getValue();
        Sort.Order order = sort.iterator().next();

        assertEquals("id", order.getProperty());
        assertEquals(Sort.Direction.ASC, order.getDirection());
    }

    @Test
    void givenSortNameAndDesc_whenFindHospitals_thenSortsByNameDesc() {

//        GIVEN
        when(hospitalRepository.findAll(any(Sort.class))).thenReturn(java.util.List.of());

//        WHEN
        service.findHospitals("name", "desc");

//        THEN
        ArgumentCaptor<Sort> captor = ArgumentCaptor.forClass(Sort.class);
        verify(hospitalRepository).findAll(captor.capture());

        Sort sort = captor.getValue();
        Sort.Order order = sort.iterator().next();

        assertEquals("name", order.getProperty());
        assertEquals(Sort.Direction.DESC, order.getDirection());
    }

    @Test
    void givenSortLastUpdatedAndAsc_whenFindHospitals_thenSortsByUpdatedAtAsc() {

//        GIVEN
        when(hospitalRepository.findAll(any(Sort.class))).thenReturn(java.util.List.of());

//        WHEN
        service.findHospitals("lastupdated", "asc");

//        THEN
        ArgumentCaptor<Sort> captor = ArgumentCaptor.forClass(Sort.class);
        verify(hospitalRepository).findAll(captor.capture());

        Sort sort = captor.getValue();
        Sort.Order order = sort.iterator().next();

        assertEquals("updatedAt", order.getProperty());
        assertEquals(Sort.Direction.ASC, order.getDirection());
    }

    @Test
    void givenUnknownSort_whenFindHospitals_thenDefaultsToId() {

//        GIVEN
        when(hospitalRepository.findAll(any(Sort.class))).thenReturn(java.util.List.of());

//        WHEN
        service.findHospitals("somethingElse", "asc");

//        THEN
        ArgumentCaptor<Sort> captor = ArgumentCaptor.forClass(Sort.class);
        verify(hospitalRepository).findAll(captor.capture());

        Sort sort = captor.getValue();
        Sort.Order order = sort.iterator().next();

        assertEquals("id", order.getProperty());
    }
}
