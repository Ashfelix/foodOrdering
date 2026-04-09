package com.FoodOrder.service;

import com.FoodOrder.dto.request.KitchenRequest;
import com.FoodOrder.dto.response.KitchenResponse;
import com.FoodOrder.model.Kitchen;
import com.FoodOrder.exception.ResourceNotFoundException;
import com.FoodOrder.mapper.KitchenMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class KitchenService {

    private final KitchenMapper kitchenMapper;

    public KitchenService(KitchenMapper kitchenMapper) {
        this.kitchenMapper = kitchenMapper;
    }

    public List<KitchenResponse> getAllKitchens() {
        List<Kitchen> kitchens = kitchenMapper.findAll();
        List<KitchenResponse> result = new ArrayList<>();
        for (Kitchen k : kitchens) {
            result.add(toResponse(k));
        }
        return result;
    }

    public KitchenResponse getKitchenById(Long id) {
        Kitchen kitchen = kitchenMapper.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kitchen not found with id: " + id));
        return toResponse(kitchen);
    }

    public KitchenResponse createKitchen(KitchenRequest request) {
        Kitchen kitchen = new Kitchen();
        kitchen.setName(request.getName());
        kitchen.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        kitchenMapper.insert(kitchen);
        return toResponse(kitchen);
    }

    public KitchenResponse updateKitchen(Long id, KitchenRequest request) {
        Kitchen existing = kitchenMapper.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kitchen not found with id: " + id));
        existing.setName(request.getName());
        if (request.getIsActive() != null) {
            existing.setIsActive(request.getIsActive());
        }
        int rows = kitchenMapper.update(existing);
        if (rows == 0) {
            throw new ResourceNotFoundException("Kitchen not found with id: " + id);
        }
        return toResponse(existing);
    }

    public void deleteKitchen(Long id) {
        int rows = kitchenMapper.deleteById(id);
        if (rows == 0) {
            throw new ResourceNotFoundException("Kitchen not found with id: " + id);
        }
    }

    private KitchenResponse toResponse(Kitchen k) {
        KitchenResponse response = new KitchenResponse();
        response.setKitchenId(k.getKitchenId());
        response.setName(k.getName());
        response.setIsActive(k.getIsActive());
        return response;
    }
}