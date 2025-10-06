package org.example.recipeapi;

import org.example.recipeapi.Recipe;
import org.example.recipeapi.RecipeService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService srv;
    public RecipeController(RecipeService srv) { this.srv = srv; }

    @GetMapping
    public Page<Recipe> search(
            @RequestParam(required=false) String q,
            @RequestParam(required=false) Map<String,String> allRequestParams,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required=false) String sort
    ) {
        // Remove paging params from filters
        allRequestParams.remove("page");
        allRequestParams.remove("size");
        allRequestParams.remove("sort");
        allRequestParams.remove("q");
        return srv.search(allRequestParams, q, page, size, sort);
    }

    @GetMapping("/{id}")
    public Recipe getById(@PathVariable Long id) {
        return srv.getById(id);
    }
}

