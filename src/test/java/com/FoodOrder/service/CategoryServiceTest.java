package com.FoodOrder.service;
import com.FoodOrder.model.FoodCategory;
import com.FoodOrder.dto.request.CategoryRequest;
import com.FoodOrder.dto.response.CategoryResponse;
//import com.FoodOrder.entity.FoodCategory;
import com.FoodOrder.exception.ResourceNotFoundException;
import com.FoodOrder.mapper.FoodCategoryMapper;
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
class CategoryServiceTest {

    @Mock
    private FoodCategoryMapper categoryMapper;

    @InjectMocks
    private CategoryService categoryService;

    private FoodCategory biryani;
    private FoodCategory pizza;
    private CategoryRequest categoryRequest;

    @BeforeEach
    void setUp() {
        biryani = new FoodCategory();
        biryani.setCategoryId(1L);
        biryani.setName("Biryani");

        pizza = new FoodCategory();
        pizza.setCategoryId(2L);
        pizza.setName("Pizza");

        categoryRequest = new CategoryRequest();
        categoryRequest.setName("Desserts");
    }

    // ── getAllCategories ───────────────────────────────────────────────────────

    @Test
    void getAllCategories_categoriesExist_returnsAllCategories() {

        when(categoryMapper.findAll()).thenReturn(List.of(biryani, pizza));

        List<CategoryResponse> result = categoryService.getAllCategories();

        assertEquals(2, result.size());
    }

    @Test
    void getAllCategories_categoriesExist_fieldsMapped() {
        FoodCategory  mockCategory = new FoodCategory();
        mockCategory.setCategoryId(1L);
        mockCategory.setName("Biryani");
        when(categoryMapper.findAll()).thenReturn(List.of(mockCategory));

        List<CategoryResponse> result = categoryService.getAllCategories();

        assertEquals(1L, result.get(0).getCategoryId());
        assertEquals("Biryani", result.get(0).getName());
    }

    @Test
    void getAllCategories_emptyDb_returnsEmptyList() {
        when(categoryMapper.findAll()).thenReturn(Collections.emptyList());

        List<CategoryResponse> result = categoryService.getAllCategories();

        assertTrue(result.isEmpty());
    }

    // ── getCategoryById ───────────────────────────────────────────────────────

    @Test
    void getCategoryById_exists_returnsCategory() {
        when(categoryMapper.findById(1L)).thenReturn(Optional.of(biryani));

        CategoryResponse result = categoryService.getCategoryById(1L);

        assertEquals(1L, result.getCategoryId());
        assertEquals("Biryani", result.getName());
    }

    @Test
    void getCategoryById_notFound_throwsResourceNotFoundException() {
        when(categoryMapper.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> categoryService.getCategoryById(99L));

        assertTrue(ex.getMessage().contains("99"));
    }

    // ── createCategory ────────────────────────────────────────────────────────

    @Test
    void createCategory_validRequest_insertsCategory() {
        doAnswer(invocation -> {
            FoodCategory c = invocation.getArgument(0);
            c.setCategoryId(3L);
            return null;
        }).when(categoryMapper).insert(any(com.FoodOrder.model.FoodCategory.class));

        CategoryResponse result = categoryService.createCategory(categoryRequest);

        verify(categoryMapper, times(1)).insert(any(com.FoodOrder.model.FoodCategory.class));
        assertEquals("Desserts", result.getName());
        assertEquals(3L, result.getCategoryId());
    }

    @Test
    void createCategory_validRequest_nameSetCorrectly() {
        doAnswer(invocation -> {
            FoodCategory c = invocation.getArgument(0);
            c.setCategoryId(3L);
            return null;
        }).when(categoryMapper).insert(any(FoodCategory.class));

        CategoryResponse result = categoryService.createCategory(categoryRequest);

        assertEquals("Desserts", result.getName());
    }

    // ── updateCategory ────────────────────────────────────────────────────────

    @Test
    void updateCategory_exists_updatesAndReturns() {
        when(categoryMapper.findById(1L)).thenReturn(Optional.of(biryani));
        when(categoryMapper.update(any(FoodCategory.class))).thenReturn(1);

        categoryRequest.setName("Biryanis");
        CategoryResponse result = categoryService.updateCategory(1L, categoryRequest);

        assertEquals("Biryanis", result.getName());
        verify(categoryMapper, times(1)).update(any(FoodCategory.class));
    }

    @Test
    void updateCategory_notFound_throwsResourceNotFoundException() {
        when(categoryMapper.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> categoryService.updateCategory(99L, categoryRequest));
    }

    @Test
    void updateCategory_updateReturnsZero_throwsResourceNotFoundException() {
        when(categoryMapper.findById(1L)).thenReturn(Optional.of(biryani));
        when(categoryMapper.update(any())).thenReturn(0);

        assertThrows(ResourceNotFoundException.class,
                () -> categoryService.updateCategory(1L, categoryRequest));
    }

    // ── deleteCategory ────────────────────────────────────────────────────────

    @Test
    void deleteCategory_exists_deletesSuccessfully() {
        when(categoryMapper.deleteById(1L)).thenReturn(1);

        assertDoesNotThrow(() -> categoryService.deleteCategory(1L));

        verify(categoryMapper, times(1)).deleteById(1L);
    }

    @Test
    void deleteCategory_notFound_throwsResourceNotFoundException() {
        when(categoryMapper.deleteById(99L)).thenReturn(0);

        assertThrows(ResourceNotFoundException.class,
                () -> categoryService.deleteCategory(99L));
    }
}