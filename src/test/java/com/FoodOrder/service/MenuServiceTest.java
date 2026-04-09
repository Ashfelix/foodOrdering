package com.FoodOrder.service;

import com.FoodOrder.dto.response.MenuItemResponse;
import com.FoodOrder.model.FoodCategory;
import com.FoodOrder.model.FoodItem;
import com.FoodOrder.mapper.FoodItemMapper;
import com.FoodOrder.repository.FoodItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MenuServiceTest {

    @Mock
    private FoodItemMapper foodItemMapper;

    @InjectMocks
    private MenuService menuService;

    private FoodCategory biryaniCategory;
    private FoodCategory pizzaCategory;
    private FoodItem chickenBiryani;
    private FoodItem margherita;

    @BeforeEach
    void setUp() {
        biryaniCategory = new FoodCategory();
        biryaniCategory.setCategoryId(1L);
        biryaniCategory.setName("Biryani");

        pizzaCategory = new FoodCategory();
        pizzaCategory.setCategoryId(2L);
        pizzaCategory.setName("Pizza");

        chickenBiryani = new FoodItem();
        chickenBiryani.setItemId(1L);
        //chickenBiryani.setCategory(biryaniCategory);
        chickenBiryani.setName("Chicken Biryani");
        chickenBiryani.setDescription("Hyderabadi style biryani");
        chickenBiryani.setPrice(new BigDecimal("180.00"));

        margherita = new FoodItem();
        margherita.setItemId(2L);
        //margherita.setCategory(pizzaCategory);
        margherita.setName("Margherita Pizza");
        margherita.setDescription("Classic cheese pizza");
        margherita.setPrice(new BigDecimal("250.00"));
    }

    // ── Happy Path ────────────────────────────────────────────────────────────

    @Test
    void getAllMenuItems_itemsExist_returnsListOfResponses() {
        when(foodItemMapper.findAllWithCategory())
                .thenReturn(List.of(chickenBiryani, margherita));

        List<MenuItemResponse> result = menuService.getAllMenuItems();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void getAllMenuItems_firstItem_allFieldsMappedCorrectly() {
        when(foodItemMapper.findAllWithCategory())
                .thenReturn(List.of(chickenBiryani));

        List<MenuItemResponse> result = menuService.getAllMenuItems();

        MenuItemResponse response = result.get(0);
        assertEquals(1L, response.getItemId());
        assertEquals(1L, response.getCategoryId());
        assertEquals("Biryani", response.getCategoryName());
        assertEquals("Chicken Biryani", response.getName());
        assertEquals("Hyderabadi style biryani", response.getDescription());
        assertEquals(new BigDecimal("180.00"), response.getPrice());
    }

    @Test
    void getAllMenuItems_multipleItems_categoryNameMappedPerItem() {
        when(foodItemMapper.findAllWithCategory())
                .thenReturn(List.of(chickenBiryani, margherita));

        List<MenuItemResponse> result = menuService.getAllMenuItems();

        assertEquals("Biryani", result.get(0).getCategoryName());
        assertEquals("Pizza", result.get(1).getCategoryName());
    }

    @Test
    void getAllMenuItems_repositoryCalledExactlyOnce() {
        when(foodItemMapper.findAllWithCategory()).thenReturn(List.of(chickenBiryani));

        menuService.getAllMenuItems();

        verify(foodItemMapper, times(1)).findAllWithCategory();
    }

    @Test
    void getAllMenuItems_itemsExist_pricesCorrect() {
        when(foodItemMapper.findAllWithCategory())
                .thenReturn(List.of(chickenBiryani, margherita));

        List<MenuItemResponse> result = menuService.getAllMenuItems();

        assertEquals(new BigDecimal("180.00"), result.get(0).getPrice());
        assertEquals(new BigDecimal("250.00"), result.get(1).getPrice());
    }

    // ── Edge Cases ────────────────────────────────────────────────────────────

    @Test
    void getAllMenuItems_noItemsInDb_returnsEmptyList() {
        when(foodItemMapper.findAllWithCategory()).thenReturn(Collections.emptyList());

        List<MenuItemResponse> result = menuService.getAllMenuItems();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getAllMenuItems_emptyDb_repositoryStillCalled() {
        when(foodItemMapper.findAllWithCategory()).thenReturn(Collections.emptyList());

        menuService.getAllMenuItems();

        verify(foodItemMapper, times(1)).findAllWithCategory();
    }

    @Test
    void getAllMenuItems_singleItem_listHasSizeOne() {
        when(foodItemMapper.findAllWithCategory()).thenReturn(List.of(chickenBiryani));

        List<MenuItemResponse> result = menuService.getAllMenuItems();

        assertEquals(1, result.size());
    }
}