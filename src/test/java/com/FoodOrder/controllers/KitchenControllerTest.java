package com.FoodOrder.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.FoodOrder.dto.request.KitchenRequest;
import com.FoodOrder.dto.response.KitchenResponse;
import com.FoodOrder.exception.GlobalExceptionHandler;
import com.FoodOrder.exception.ResourceNotFoundException;
import com.FoodOrder.service.KitchenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class KitchenControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock private KitchenService kitchenService;
    @InjectMocks private KitchenController kitchenController;

    private KitchenResponse kitchenAResponse;
    private KitchenResponse kitchenBResponse;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(kitchenController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();

        kitchenAResponse = new KitchenResponse();
        kitchenAResponse.setKitchenId(1L);
        kitchenAResponse.setName("Kitchen A");
        kitchenAResponse.setIsActive(true);

        kitchenBResponse = new KitchenResponse();
        kitchenBResponse.setKitchenId(2L);
        kitchenBResponse.setName("Kitchen B");
        kitchenBResponse.setIsActive(false);
    }

    // ── GET /api/admin/kitchens ───────────────────────────────────────────────

    @Test
    void getAllKitchens_returns200WithList() throws Exception {
        when(kitchenService.getAllKitchens()).thenReturn(List.of(kitchenAResponse, kitchenBResponse));

        mockMvc.perform(get("/api/admin/kitchens"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Kitchen A"))
                .andExpect(jsonPath("$[0].isActive").value(true))
                .andExpect(jsonPath("$[1].isActive").value(false));
    }

    @Test
    void getAllKitchens_emptyDb_returns200EmptyArray() throws Exception {
        when(kitchenService.getAllKitchens()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/admin/kitchens"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ── GET /api/admin/kitchens/{id} ──────────────────────────────────────────

    @Test
    void getKitchenById_exists_returns200() throws Exception {
        when(kitchenService.getKitchenById(1L)).thenReturn(kitchenAResponse);

        mockMvc.perform(get("/api/admin/kitchens/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kitchenId").value(1))
                .andExpect(jsonPath("$.name").value("Kitchen A"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    void getKitchenById_notFound_returns404() throws Exception {
        when(kitchenService.getKitchenById(99L))
                .thenThrow(new ResourceNotFoundException("Kitchen not found with id: 99"));

        mockMvc.perform(get("/api/admin/kitchens/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Kitchen not found with id: 99"));
    }

    // ── POST /api/admin/kitchens ──────────────────────────────────────────────

    @Test
    void createKitchen_validRequest_returns201() throws Exception {
        KitchenRequest req = new KitchenRequest();
        req.setName("Kitchen C");

        KitchenResponse created = new KitchenResponse();
        created.setKitchenId(3L);
        created.setName("Kitchen C");
        created.setIsActive(true);

        when(kitchenService.createKitchen(any())).thenReturn(created);

        mockMvc.perform(post("/api/admin/kitchens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kitchenId").value(3))
                .andExpect(jsonPath("$.name").value("Kitchen C"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    void createKitchen_blankName_returns400() throws Exception {
        KitchenRequest req = new KitchenRequest();
        req.setName("");

        mockMvc.perform(post("/api/admin/kitchens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        verify(kitchenService, never()).createKitchen(any());
    }

    // ── PUT /api/admin/kitchens/{id} ──────────────────────────────────────────

    @Test
    void updateKitchen_validRequest_returns200() throws Exception {
        KitchenRequest req = new KitchenRequest();
        req.setName("Kitchen A Updated");
        req.setIsActive(false);

        KitchenResponse updated = new KitchenResponse();
        updated.setKitchenId(1L);
        updated.setName("Kitchen A Updated");
        updated.setIsActive(false);

        when(kitchenService.updateKitchen(eq(1L), any())).thenReturn(updated);

        mockMvc.perform(put("/api/admin/kitchens/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Kitchen A Updated"))
                .andExpect(jsonPath("$.isActive").value(false));
    }

    @Test
    void updateKitchen_notFound_returns404() throws Exception {
        KitchenRequest req = new KitchenRequest();
        req.setName("Whatever");

        when(kitchenService.updateKitchen(eq(99L), any()))
                .thenThrow(new ResourceNotFoundException("Kitchen not found with id: 99"));

        mockMvc.perform(put("/api/admin/kitchens/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }

    // ── DELETE /api/admin/kitchens/{id} ───────────────────────────────────────

    @Test
    void deleteKitchen_exists_returns204() throws Exception {
        doNothing().when(kitchenService).deleteKitchen(1L);

        mockMvc.perform(delete("/api/admin/kitchens/1"))
                .andExpect(status().isNoContent());

        verify(kitchenService, times(1)).deleteKitchen(1L);
    }

    @Test
    void deleteKitchen_notFound_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Kitchen not found with id: 99"))
                .when(kitchenService).deleteKitchen(99L);

        mockMvc.perform(delete("/api/admin/kitchens/99"))
                .andExpect(status().isNotFound());
    }
}