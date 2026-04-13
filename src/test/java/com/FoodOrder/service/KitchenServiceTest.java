package com.FoodOrder.service;

import com.FoodOrder.dto.request.KitchenRequest;
import com.FoodOrder.dto.response.KitchenResponse;
//import com.FoodOrder.entity.Kitchen;
import com.FoodOrder.model.Kitchen;
import com.FoodOrder.exception.ResourceNotFoundException;
import com.FoodOrder.mapper.KitchenMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KitchenServiceTest {

    @Mock
    private KitchenMapper kitchenMapper;

    @InjectMocks
    private KitchenService kitchenService;

    private Kitchen kitchenA;
    private Kitchen kitchenB;
    private KitchenRequest kitchenRequest;

    @BeforeEach
    void setUp() {
        kitchenA = new Kitchen();
        kitchenA.setKitchenId(1L);
        kitchenA.setName("Kitchen A");
        kitchenA.setIsActive(true);

        kitchenB = new Kitchen();
        kitchenB.setKitchenId(2L);
        kitchenB.setName("Kitchen B");
        kitchenB.setIsActive(false);

        kitchenRequest = new KitchenRequest();
        kitchenRequest.setName("Kitchen C");
        kitchenRequest.setIsActive(true);
    }

    // ── getAllKitchens ─────────────────────────────────────────────────────────

    @Test
    void getAllKitchens_kitchensExist_returnsAll() {
        when(kitchenMapper.findAll()).thenReturn(List.of(kitchenA, kitchenB));

        List<KitchenResponse> result = kitchenService.getAllKitchens();

        assertEquals(2, result.size());
    }

    @Test
    void getAllKitchens_fieldsMappedCorrectly() {
        when(kitchenMapper.findAll()).thenReturn(List.of(kitchenA));

        List<KitchenResponse> result = kitchenService.getAllKitchens();

        assertEquals(1L, result.get(0).getKitchenId());
        assertEquals("Kitchen A", result.get(0).getName());
        assertTrue(result.get(0).getIsActive());
    }

    @Test
    void getAllKitchens_inactiveKitchen_isActiveFalse() {
        when(kitchenMapper.findAll()).thenReturn(List.of(kitchenB));

        List<KitchenResponse> result = kitchenService.getAllKitchens();

        assertFalse(result.get(0).getIsActive());
    }

    @Test
    void getAllKitchens_emptyDb_returnsEmptyList() {
        when(kitchenMapper.findAll()).thenReturn(Collections.emptyList());

        List<KitchenResponse> result = kitchenService.getAllKitchens();

        assertTrue(result.isEmpty());
    }

    // ── getKitchenById ────────────────────────────────────────────────────────

    @Test
    void getKitchenById_exists_returnsKitchen() {
        when(kitchenMapper.findById(1L)).thenReturn(Optional.of(kitchenA));

        KitchenResponse result = kitchenService.getKitchenById(1L);

        assertEquals(1L, result.getKitchenId());
        assertEquals("Kitchen A", result.getName());
    }

    @Test
    void getKitchenById_notFound_throwsResourceNotFoundException() {
        when(kitchenMapper.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> kitchenService.getKitchenById(99L));

        assertTrue(ex.getMessage().contains("99"));
    }

    // ── createKitchen ─────────────────────────────────────────────────────────

    @Test
    void createKitchen_validRequest_insertsKitchen() {
        doAnswer(invocation -> {
            Kitchen k = invocation.getArgument(0);
            k.setKitchenId(3L);
            return null;
        }).when(kitchenMapper).insert(any(Kitchen.class));

        KitchenResponse result = kitchenService.createKitchen(kitchenRequest);

        verify(kitchenMapper, times(1)).insert(any(Kitchen.class));
        assertEquals("Kitchen C", result.getName());
        assertEquals(3L, result.getKitchenId());
        assertTrue(result.getIsActive());
    }

    @Test
    void createKitchen_defaultsIsActiveToTrue_whenNotProvided() {
        kitchenRequest.setIsActive(null);

        doAnswer(invocation -> {
            Kitchen k = invocation.getArgument(0);
            k.setKitchenId(3L);
            return null;
        }).when(kitchenMapper).insert(any(Kitchen.class));

        KitchenResponse result = kitchenService.createKitchen(kitchenRequest);

        assertTrue(result.getIsActive());
    }

    // ── updateKitchen ─────────────────────────────────────────────────────────

    @Test
    void updateKitchen_exists_updatesSuccessfully() {
        when(kitchenMapper.findById(1L)).thenReturn(Optional.of(kitchenA));
        when(kitchenMapper.update(any(Kitchen.class))).thenReturn(1);

        kitchenRequest.setName("Kitchen A Updated");
        KitchenResponse result = kitchenService.updateKitchen(1L, kitchenRequest);

        assertEquals("Kitchen A Updated", result.getName());
        verify(kitchenMapper, times(1)).update(any(Kitchen.class));
    }

    @Test
    void updateKitchen_canDeactivateKitchen() {
        when(kitchenMapper.findById(1L)).thenReturn(Optional.of(kitchenA));
        when(kitchenMapper.update(any(Kitchen.class))).thenReturn(1);

        kitchenRequest.setIsActive(false);
        KitchenResponse result = kitchenService.updateKitchen(1L, kitchenRequest);

        assertFalse(result.getIsActive());
    }

    @Test
    void updateKitchen_notFound_throwsResourceNotFoundException() {
        when(kitchenMapper.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> kitchenService.updateKitchen(99L, kitchenRequest));
    }

    @Test
    void updateKitchen_updateReturnsZero_throwsResourceNotFoundException() {
        when(kitchenMapper.findById(1L)).thenReturn(Optional.of(kitchenA));
        when(kitchenMapper.update(any())).thenReturn(0);

        assertThrows(ResourceNotFoundException.class,
                () -> kitchenService.updateKitchen(1L, kitchenRequest));
    }

    // ── deleteKitchen ─────────────────────────────────────────────────────────

    @Test
    void deleteKitchen_exists_deletesSuccessfully() {
        when(kitchenMapper.deleteById(1L)).thenReturn(1);

        assertDoesNotThrow(() -> kitchenService.deleteKitchen(1L));

        verify(kitchenMapper, times(1)).deleteById(1L);
    }

    @Test
    void deleteKitchen_notFound_throwsResourceNotFoundException() {
        when(kitchenMapper.deleteById(99L)).thenReturn(0);

        assertThrows(ResourceNotFoundException.class,
                () -> kitchenService.deleteKitchen(99L));
    }
}