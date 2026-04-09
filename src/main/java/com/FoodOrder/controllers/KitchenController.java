package com.FoodOrder.controllers;

import com.FoodOrder.dto.request.KitchenRequest;
import com.FoodOrder.dto.response.KitchenResponse;
import com.FoodOrder.service.KitchenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/kitchens")
@CrossOrigin(origins = "*")
public class KitchenController {

    private final KitchenService kitchenService;

    public KitchenController(KitchenService kitchenService) {
        this.kitchenService = kitchenService;
    }

    @GetMapping
    public ResponseEntity<List<KitchenResponse>> getAllKitchens() {
        return ResponseEntity.ok(kitchenService.getAllKitchens());
    }

    @GetMapping("/{id}")
    public ResponseEntity<KitchenResponse> getKitchenById(@PathVariable Long id) {
        return ResponseEntity.ok(kitchenService.getKitchenById(id));
    }

    @PostMapping
    public ResponseEntity<KitchenResponse> createKitchen(@Valid @RequestBody KitchenRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(kitchenService.createKitchen(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<KitchenResponse> updateKitchen(
            @PathVariable Long id,
            @Valid @RequestBody KitchenRequest request) {
        return ResponseEntity.ok(kitchenService.updateKitchen(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteKitchen(@PathVariable Long id) {
        kitchenService.deleteKitchen(id);
        return ResponseEntity.noContent().build();
    }
}