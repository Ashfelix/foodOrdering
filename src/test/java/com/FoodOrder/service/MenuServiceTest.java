package com.FoodOrder.service;

import com.FoodOrder.dto.response.MenuItemResponse;
import com.FoodOrder.model.FoodItem;
import com.FoodOrder.mapper.FoodItemMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MenuServiceTest {

    @Mock
    private FoodItemMapper foodItemMapper;

    @InjectMocks
    private MenuService menuService;

    private FoodItem item1;
    private FoodItem item2;

    @BeforeEach
    void setUp() {
        item1 = new FoodItem();
        item1.setItemId(1L);
        item1.setCategoryId(10L);
        item1.setCategoryName("Pizza");
        item1.setName("Margherita");
        item1.setDescription("Classic cheese pizza");
        item1.setPrice(BigDecimal.valueOf(250));

        item2 = new FoodItem();
        item2.setItemId(2L);
        item2.setCategoryId(20L);
        item2.setCategoryName("Burgers");
        item2.setName("Veg Burger");
        item2.setDescription("Loaded veg burger");
        item2.setPrice(BigDecimal.valueOf(150.0));
    }

    // ✅ Happy Path

    @Test
    void getAllMenuItems_returnsMappedList() {
        when(foodItemMapper.findAllWithCategory())
                .thenReturn(List.of(item1, item2));

        List<MenuItemResponse> result = menuService.getAllMenuItems();

        assertNotNull(result);
        assertEquals(2, result.size());

        MenuItemResponse res1 = result.get(0);
        assertEquals(1L, res1.getItemId());
        assertEquals(10L, res1.getCategoryId());
        assertEquals("Pizza", res1.getCategoryName());
        assertEquals("Margherita", res1.getName());
        assertEquals("Classic cheese pizza", res1.getDescription());
        assertEquals(BigDecimal.valueOf(250), res1.getPrice());

        MenuItemResponse res2 = result.get(1);
        assertEquals(2L, res2.getItemId());
        assertEquals("Veg Burger", res2.getName());
    }

    @Test
    void getAllMenuItems_mapperCalledOnce() {
        when(foodItemMapper.findAllWithCategory())
                .thenReturn(List.of(item1));

        menuService.getAllMenuItems();

        verify(foodItemMapper, times(1)).findAllWithCategory();
    }

    @Test
    void getAllMenuItems_allFieldsMappedCorrectly() {
        when(foodItemMapper.findAllWithCategory())
                .thenReturn(List.of(item1));

        MenuItemResponse res = menuService.getAllMenuItems().get(0);

        assertAll(
                () -> assertEquals(item1.getItemId(), res.getItemId()),
                () -> assertEquals(item1.getCategoryId(), res.getCategoryId()),
                () -> assertEquals(item1.getCategoryName(), res.getCategoryName()),
                () -> assertEquals(item1.getName(), res.getName()),
                () -> assertEquals(item1.getDescription(), res.getDescription()),
                () -> assertEquals(item1.getPrice(), res.getPrice())
        );
    }

    // ⚠️ Edge Cases

    @Test
    void getAllMenuItems_emptyList_returnsEmptyList() {
        when(foodItemMapper.findAllWithCategory())
                .thenReturn(new ArrayList<>());

        List<MenuItemResponse> result = menuService.getAllMenuItems();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getAllMenuItems_noNullFieldsInResponse() {
        when(foodItemMapper.findAllWithCategory())
                .thenReturn(List.of(item1));

        MenuItemResponse res = menuService.getAllMenuItems().get(0);

        assertNotNull(res.getItemId());
        assertNotNull(res.getCategoryId());
        assertNotNull(res.getCategoryName());
        assertNotNull(res.getName());
        assertNotNull(res.getDescription());
        assertNotNull(res.getPrice());
    }
}