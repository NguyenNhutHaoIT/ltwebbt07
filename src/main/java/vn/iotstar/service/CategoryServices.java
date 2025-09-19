package vn.iotstar.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.iotstar.entity.Category;

import java.util.Optional;

public interface CategoryServices {
    Category save(Category category);
    void deleteById(Integer id);
    Optional<Category> findById(Integer id);
    Page<Category> findAll(Pageable pageable);
    Page<Category> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
