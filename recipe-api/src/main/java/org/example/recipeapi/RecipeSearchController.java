package org.example.recipeapi;

import org.example.recipeapi.Recipe;
import org.example.recipeapi.RecipeService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

    @RestController
    @RequestMapping("/api/recipes")
    public class RecipeSearchController {

        private final RecipeService service;

        public RecipeSearchController(RecipeService service) {
            this.service = service;
        }

        @GetMapping
        public Page<Recipe> getAllRecipes(
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "20") int limit
        ) {
            // always sorted by rating desc
            return service.search(new HashMap<>(), null, page, limit, "rating,desc");
        }

        // -------------------------
        // Endpoint 2: Search Recipes
        // -------------------------
        @GetMapping("/search")
        public Page<Recipe> searchRecipes(
                @RequestParam(required = false) String calories,
                @RequestParam(required = false) String title,
                @RequestParam(required = false) String cuisine,
                @RequestParam(required = false) String total_time,
                @RequestParam(required = false) String rating,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "20") int limit
        ) {
            Map<String, String> filters = new HashMap<>();

            if (calories != null) filters.put("calories", calories);
            if (title != null) filters.put("title", title);
            if (cuisine != null) filters.put("cuisine", cuisine);
            if (total_time != null) filters.put("maxTotalTime", total_time);
            if (rating != null) filters.put("minRating", rating);

            return service.search(filters, title, page, limit, "rating,desc");
        }
    }

