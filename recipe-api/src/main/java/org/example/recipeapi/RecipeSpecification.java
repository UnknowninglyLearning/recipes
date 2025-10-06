package org.example.recipeapi;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RecipeSpecification {

    public static Specification<Recipe> byFilters(Map<String, String> filters, String textSearch) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // --- Text search across multiple fields ---
            if (textSearch != null && !textSearch.isBlank()) {
                String like = "%" + textSearch.toLowerCase() + "%";
                Predicate p1 = cb.like(cb.lower(root.get("title")), like);
                Predicate p2 = cb.like(cb.lower(root.get("description")), like);
                Predicate p3 = cb.like(cb.lower(root.get("cuisine")), like);
                predicates.add(cb.or(p1, p2, p3));
            }

            // --- Filters from query params ---
            if (filters != null) {
                filters.forEach((k, v) -> {
                    switch (k) {
                        case "cuisine":
                            predicates.add(cb.equal(cb.lower(root.get("cuisine")), v.toLowerCase()));
                            break;
                        case "title":
                            predicates.add(cb.like(cb.lower(root.get("title")), "%" + v.toLowerCase() + "%"));
                            break;
                        case "calories":
                            // simple string match inside nutrients.calories
                            predicates.add(cb.like(cb.lower(root.get("nutrients").get("calories")), "%" + v.toLowerCase() + "%"));
                            break;
                        case "minRating":
                        case "rating":
                            try {
                                Double r = Double.valueOf(v);
                                predicates.add(cb.greaterThanOrEqualTo(root.get("rating"), r));
                            } catch (Exception ignored) {}
                            break;
                        case "maxTotalTime":
                        case "total_time":
                            try {
                                Integer t = Integer.valueOf(v);
                                predicates.add(cb.lessThanOrEqualTo(root.get("totalTime"), t));
                            } catch (Exception ignored) {}
                            break;
                        case "countryState":
                            predicates.add(cb.equal(cb.lower(root.get("countryState")), v.toLowerCase()));
                            break;
                    }
                });
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
