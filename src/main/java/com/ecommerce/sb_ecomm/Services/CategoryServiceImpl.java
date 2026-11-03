package com.ecommerce.sb_ecomm.Services;

import com.ecommerce.sb_ecomm.Exceptions.ApiException;
import com.ecommerce.sb_ecomm.Exceptions.ResourceNotFoundException;
import com.ecommerce.sb_ecomm.Models.Category;
import com.ecommerce.sb_ecomm.Repository.CategoryRepository;
import com.ecommerce.sb_ecomm.payload.CategoryDTO;
import com.ecommerce.sb_ecomm.payload.CategoryResponse;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;

    private final ModelMapper modelMapper;

    @Override
    public CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize) {

        List<Category> categories = categoryRepository.findAll();

        if (categories.isEmpty()) {
            throw new ApiException("No categories found");
        }

        List<CategoryDTO> categoryDTOs = categories.stream()
                .map(category -> modelMapper.map(category, CategoryDTO.class))
                .toList();

        CategoryResponse response = new CategoryResponse();
        response.setContent(categoryDTOs);

        return response;
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        if (categoryRepository.existsByCategoryName(categoryDTO.getCategoryName())) {
            throw new ApiException(
                    "Category with name " + categoryDTO.getCategoryName() + " already exists"
            );
        }
        Category category = modelMapper.map(categoryDTO, Category.class);
        Category savedCategory = categoryRepository.save(category);
        return modelMapper.map(savedCategory, CategoryDTO.class);
    }

    @Override
    public CategoryDTO deleteCategory(Long categoryId) {
        Category findCategory = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "CategoryId", "Category", categoryId
                ));
        categoryRepository.delete(findCategory);
        return modelMapper.map(findCategory, CategoryDTO.class);
    }

    @Override
    public CategoryDTO updateCategory(CategoryDTO categoryDTO,Long categoryId) {
        Category savedCategory = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "CategoryId", "Category", categoryId
                ));
        Category category=modelMapper.map(categoryDTO, Category.class);
        boolean isNamePresent=categoryRepository.existsByCategoryName(category.getCategoryName());
        if (isNamePresent) {
            throw new ApiException("Category name " + category.getCategoryName() + " already exists");
        }
        savedCategory.setCategoryName(category.getCategoryName());
        Category updateCategory=categoryRepository.save(savedCategory);
        return modelMapper.map(updateCategory, CategoryDTO.class);
    }
}
