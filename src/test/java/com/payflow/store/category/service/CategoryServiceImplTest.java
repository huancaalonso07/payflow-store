package com.payflow.store.category.service;

import com.payflow.store.category.dto.CategoryRequest;
import com.payflow.store.category.dto.CategoryResponse;
import com.payflow.store.category.entity.Category;
import com.payflow.store.category.entity.CategoryStatus;
import com.payflow.store.category.repository.CategoryRepository;
import com.payflow.store.shared.exception.DuplicateResourceException;
import com.payflow.store.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void findAll_shouldReturnAllCategories(){

        Category category1 = new Category("Perifericos", "Accesorios para PC");
        Category category2 = new Category("Audio", "Productos de audio");

        when(categoryRepository.findAll())
                .thenReturn(List.of(category1,category2));

        List<CategoryResponse> result = categoryService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(CategoryResponse::name)
                .containsExactly("Perifericos", "Audio");

        verify(categoryRepository).findAll();
    }

    @Test
    void findAllActive_shouldReturnOnlyActiveCategories(){

        Category category = new Category("Perifericos", "Accesorios de PC");
        when(categoryRepository.findAllByStatus(CategoryStatus.ACTIVE))
                .thenReturn(List.of(category));

        List<CategoryResponse> result = categoryService.findAllActive();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().name()).isEqualTo("Perifericos");
        assertThat(result.getFirst().status()).isEqualTo(CategoryStatus.ACTIVE);

        verify(categoryRepository).findAllByStatus(CategoryStatus.ACTIVE);

    }

    @Test
    void findById_shouldReturnCategory_whenCategoryExists() {

        UUID categoryId = UUID.randomUUID();
        Category category = new Category("Perifericos", "Accesorios para PC");

        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.of(category));

        CategoryResponse result = categoryService.findById(categoryId);

        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo("Perifericos");

        verify(categoryRepository).findById(categoryId);

    }

    @Test
    void findById_shouldThrowException_whenCategoryDoesNotExist() {

        UUID categoryId = UUID.randomUUID();

        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(()-> categoryService.findById(categoryId))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(categoryRepository).findById(categoryId);
    }

    @Test
    void create_shouldSaveCategory_whenNameDoesNotExist() {

        CategoryRequest request = new CategoryRequest("Perifericos", "Accesorios para PC");

        when(categoryRepository.existsByName("Perifericos"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse result = categoryService.create(request);

        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo("Perifericos");
        assertThat(result.description()).isEqualTo("Accesorios para PC");
        assertThat(result.status()).isEqualTo(CategoryStatus.ACTIVE);

        verify(categoryRepository).existsByName("Perifericos");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void create_shouldThrowException_whenNameAlreadyExists() {

        CategoryRequest request = new CategoryRequest("Perifericos", "Accesorios para PC");

        when(categoryRepository.existsByName("Perifericos"))
                .thenReturn(true);

        assertThatThrownBy(()-> categoryService.create(request))
                .isInstanceOf(DuplicateResourceException.class);

        verify(categoryRepository).existsByName("Perifericos");
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void deactivate_shouldSetCategoryStatusToInactive() {

        UUID categoryId = UUID.randomUUID();

        Category category = new Category("Perifericos", "Accesorios para PC");

        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.of(category));

        categoryService.deactivate(categoryId);

        assertThat(category.getStatus()).isEqualTo(CategoryStatus.INACTIVE);

        verify(categoryRepository).findById(categoryId);
        verifyNoMoreInteractions(categoryRepository);
    }

    @Test
    void deactivate_shouldThrowException_whenCategoryDoesNotExist() {

        UUID categoryId = UUID.randomUUID();

        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.deactivate(categoryId))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(categoryRepository, never()).save(any(Category.class));
    }

}