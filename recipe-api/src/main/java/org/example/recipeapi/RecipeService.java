package org.example.recipeapi;

import org.example.recipeapi.Recipe;
import org.example.recipeapi.RecipeRepository;
import org.example.recipeapi.RecipeSpecification;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RecipeService {

    private final RecipeRepository repo;

    public RecipeService(RecipeRepository repo) {
        this.repo = repo;
    }

    public Page<Recipe> search(Map<String, String> filters, String q, int page, int size, String sort) {
        Sort sortObj = Sort.by("id").descending();
        if (sort != null && !sort.isBlank()) {
            // sort expected like "rating,desc" or "title,asc"
            String[] parts = sort.split(",");
            sortObj = Sort.by(Sort.Direction.fromString(parts.length>1 ? parts[1] : "asc"), parts[0]);
        }
        Pageable pageable = PageRequest.of(page, size, sortObj);
        Specification<Recipe> spec = RecipeSpecification.byFilters(filters, q);
        return repo.findAll(spec, pageable);
    }

    public Recipe getById(Long id) {
        return repo.findById(id).orElse(null);
    }
}



