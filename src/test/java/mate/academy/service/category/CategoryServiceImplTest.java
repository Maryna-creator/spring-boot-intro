package mate.academy.service.category;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import mate.academy.dto.category.CategoryDto;
import mate.academy.dto.category.CreateCategoryRequestDto;
import mate.academy.exception.EntityNotFoundException;
import mate.academy.mapper.CategoryMapper;
import mate.academy.model.Category;
import mate.academy.repository.book.CategoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    @DisplayName("Save category with valid request dto returns CategoryDto")
    void save_validRequestDto_returnsCategoryDto() {
        CreateCategoryRequestDto requestDto = new CreateCategoryRequestDto();
        requestDto.setName("Programming");
        requestDto.setDescription("Software engineering books");

        Category categoryModel = new Category();
        categoryModel.setName(requestDto.getName());
        categoryModel.setDescription(requestDto.getDescription());

        Category savedCategory = new Category();
        savedCategory.setId(1L);
        savedCategory.setName(requestDto.getName());
        savedCategory.setDescription(requestDto.getDescription());

        CategoryDto expected = new CategoryDto()
                .setId(1L)
                .setName(requestDto.getName())
                .setDescription(requestDto.getDescription());

        when(categoryMapper.toModel(requestDto)).thenReturn(categoryModel);
        when(categoryRepository.save(categoryModel)).thenReturn(savedCategory);
        when(categoryMapper.toDto(savedCategory)).thenReturn(expected);

        CategoryDto actual = categoryService.save(requestDto);

        assertAll("categoryDto",
                () -> assertEquals(expected.getId(), actual.getId()),
                () -> assertEquals(expected.getName(), actual.getName()),
                () -> assertEquals(expected.getDescription(), actual.getDescription())
        );
        verify(categoryMapper).toModel(requestDto);
        verify(categoryRepository).save(categoryModel);
        verify(categoryMapper).toDto(savedCategory);
        verifyNoMoreInteractions(categoryRepository, categoryMapper);
    }

    @Test
    @DisplayName("Find all categories returns mapped page")
    void findAll_validPageable_returnsCategoryDtoPage() {
        Pageable pageable = PageRequest.of(0, 10);

        Category category = new Category();
        category.setId(1L);
        category.setName("Programming");
        category.setDescription("Software engineering books");

        Page<Category> categoryPage = new PageImpl<>(List.of(category), pageable, 1);

        CategoryDto expectedDto = new CategoryDto()
                .setId(1L)
                .setName("Programming")
                .setDescription("Software engineering books");

        when(categoryRepository.findAll(pageable)).thenReturn(categoryPage);
        when(categoryMapper.toDto(category)).thenReturn(expectedDto);

        Page<CategoryDto> actual = categoryService.findAll(pageable);

        assertAll("categoryPage",
                () -> assertEquals(1, actual.getTotalElements()),
                () -> assertEquals(1L, actual.getContent().get(0).getId()),
                () -> assertEquals("Programming", actual.getContent().get(0).getName()),
                () -> assertEquals(
                        "Software engineering books",
                        actual.getContent().get(0).getDescription()
                )
        );
        verify(categoryRepository).findAll(pageable);
        verify(categoryMapper).toDto(category);
        verifyNoMoreInteractions(categoryRepository, categoryMapper);
    }

    @Test
    @DisplayName("Get category by existing id returns CategoryDto")
    void getById_existingId_returnsCategoryDto() {
        Long id = 1L;

        Category category = new Category();
        category.setId(id);
        category.setName("Programming");
        category.setDescription("Software engineering books");

        CategoryDto expected = new CategoryDto()
                .setId(id)
                .setName("Programming")
                .setDescription("Software engineering books");

        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryMapper.toDto(category)).thenReturn(expected);

        CategoryDto actual = categoryService.getById(id);

        assertAll("categoryDto",
                () -> assertEquals(expected.getId(), actual.getId()),
                () -> assertEquals(expected.getName(), actual.getName()),
                () -> assertEquals(expected.getDescription(), actual.getDescription())
        );
        verify(categoryRepository).findById(id);
        verify(categoryMapper).toDto(category);
        verifyNoMoreInteractions(categoryRepository, categoryMapper);
    }

    @Test
    @DisplayName("Get category by non-existing id throws EntityNotFoundException")
    void getById_nonExistingId_throwsEntityNotFoundException() {
        Long id = 99L;

        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> categoryService.getById(id));

        verify(categoryRepository).findById(id);
        verifyNoMoreInteractions(categoryRepository, categoryMapper);
    }


    @Test
    @DisplayName("Update existing category returns updated CategoryDto")
    void update_existingId_returnsUpdatedCategoryDto() {
        Long id = 1L;
        CreateCategoryRequestDto requestDto = new CreateCategoryRequestDto()
                .setName("Software Architecture")
                .setDescription("System design and patterns");

        Category existingCategory = new Category();
        existingCategory.setId(id);
        existingCategory.setName("Programming");
        existingCategory.setDescription("Software engineering books");

        Category savedCategory = new Category();
        savedCategory.setId(id);
        savedCategory.setName(requestDto.getName());
        savedCategory.setDescription(requestDto.getDescription());

        CategoryDto expected = new CategoryDto()
                .setId(id)
                .setName(requestDto.getName())
                .setDescription(requestDto.getDescription());

        when(categoryRepository.findById(id)).thenReturn(Optional.of(existingCategory));
        when(categoryRepository.save(existingCategory)).thenReturn(savedCategory);
        when(categoryMapper.toDto(savedCategory)).thenReturn(expected);

        CategoryDto actual = categoryService.update(id, requestDto);

        assertAll("updatedCategoryDto",
                () -> assertEquals(expected.getId(), actual.getId()),
                () -> assertEquals(expected.getName(), actual.getName()),
                () -> assertEquals(expected.getDescription(), actual.getDescription())
        );
        verify(categoryRepository).findById(id);
        verify(categoryMapper).updateCategoryFromDto(requestDto, existingCategory);
        verify(categoryRepository).save(existingCategory);
        verify(categoryMapper).toDto(savedCategory);
        verifyNoMoreInteractions(categoryRepository, categoryMapper);
    }

    @Test
    @DisplayName("Update non-existing category throws EntityNotFoundException")
    void update_nonExistingId_throwsEntityNotFoundException() {
        Long id = 99L;
        CreateCategoryRequestDto requestDto = new CreateCategoryRequestDto()
                .setName("Software Architecture")
                .setDescription("System design and patterns");

        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> categoryService.update(id, requestDto));

        verify(categoryRepository).findById(id);
        verifyNoMoreInteractions(categoryRepository, categoryMapper);
    }

    @Test
    @DisplayName("Delete category by id delegates to repository")
    void deleteById_existingId_deletesCategory() {
        Long id = 1L;

        categoryService.deleteById(id);

        verify(categoryRepository).deleteById(id);
        verifyNoMoreInteractions(categoryRepository, categoryMapper);
    }

    @Test
    @DisplayName("Delete category by non-existing id propagates repository exception")
    void deleteById_nonExistingId_throwsException() {
        Long id = 99L;
        doThrow(new EntityNotFoundException("Can not find category by id: " + id))
                .when(categoryRepository)
                .deleteById(id);

        assertThrows(EntityNotFoundException.class, () -> categoryService.deleteById(id));

        verify(categoryRepository).deleteById(id);
        verifyNoMoreInteractions(categoryRepository, categoryMapper);
    }
}