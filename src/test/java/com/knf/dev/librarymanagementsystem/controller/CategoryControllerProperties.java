package com.knf.dev.librarymanagementsystem.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.springframework.ui.Model;

import com.knf.dev.librarymanagementsystem.service.CategoryService;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;

/** CategoryController con ids aleatorios. */
class CategoryControllerProperties {

  @Property(tries = 50)
  void findCategoryByIdDelegaCualquierId(@ForAll long id) {
    CategoryService service = mock(CategoryService.class);

    new CategoryController(service).findCategoryById(id, mock(Model.class));

    verify(service).findCategoryById(id);
  }

  @Property(tries = 50)
  void showUpdateFormDelegaCualquierId(@ForAll long id) {
    CategoryService service = mock(CategoryService.class);

    new CategoryController(service).showUpdateForm(id, mock(Model.class));

    verify(service).findCategoryById(id);
  }

  @Property(tries = 50)
  void deleteCategoryDelegaCualquierId(@ForAll long id) {
    CategoryService service = mock(CategoryService.class);

    new CategoryController(service).deleteCategory(id, mock(Model.class));

    verify(service).deleteCategory(id);
  }
}
