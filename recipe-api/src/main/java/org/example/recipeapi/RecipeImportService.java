package org.example.recipeapi;

import org.example.recipeapi.Nutrients;
import org.example.recipeapi.Recipe;
import org.example.recipeapi.RecipeRepository;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Service
public class RecipeImportService {

    private final RecipeRepository repo;
    public RecipeImportService(RecipeRepository repo) {
        this.repo = repo;
    }

    public void importFromFile(File jsonFile, int batchSize) throws Exception {
        JsonFactory factory = new JsonFactory();
        try (JsonParser parser = factory.createParser(jsonFile)) {
            // Expecting top-level object with numeric string keys
            if (parser.nextToken() != JsonToken.START_OBJECT) {
                throw new IllegalStateException("Expected JSON object at root");
            }
            List<Recipe> batch = new ArrayList<>(batchSize);
            while (parser.nextToken() != JsonToken.END_OBJECT) {
                // fieldName is like "0", "1", etc.
                String sourceId = parser.getCurrentName();
                parser.nextToken(); // move to START_OBJECT of the recipe
                Recipe r = parseRecipe(parser);
                r.setSourceId(sourceId); // save the original index/key
                batch.add(r);
                if (batch.size() >= batchSize) {
                    saveBatch(batch);
                    batch.clear();
                }
            }
            if (!batch.isEmpty()) saveBatch(batch);
        }
    }

    @Transactional
    protected void saveBatch(List<Recipe> batch) {
        // adjust batch size in JPA properties for faster flush if needed
        repo.saveAll(batch);
        // flush happens at transaction commit; for large volumes you may want to manage EntityManager
    }

    private Recipe parseRecipe(JsonParser parser) throws Exception {
        Recipe r = new Recipe();
        Nutrients n = new Nutrients();
        r.setNutrients(n);

        while (parser.nextToken() != JsonToken.END_OBJECT) {
            String field = parser.getCurrentName();
            parser.nextToken(); // move to value
            if ("Contient".equals(field) || "contient".equalsIgnoreCase(field)) {
                r.setContient(parser.getValueAsString(null));
            } else if ("Country_State".equals(field) || "country_state".equalsIgnoreCase(field)) {
                r.setCountryState(parser.getValueAsString(null));
            } else if ("cuisine".equals(field)) {
                r.setCuisine(parser.getValueAsString(null));
            } else if ("title".equals(field)) {
                r.setTitle(parser.getValueAsString(null));
            } else if ("URL".equals(field) || "url".equalsIgnoreCase(field)) {
                r.setUrl(parser.getValueAsString(null));
            } else if ("rating".equals(field)) {
                if (parser.currentToken() == JsonToken.VALUE_NUMBER_FLOAT || parser.currentToken()==JsonToken.VALUE_NUMBER_INT) {
                    r.setRating(parser.getDoubleValue());
                } else {
                    String s = parser.getValueAsString(null);
                    try { r.setRating(s != null ? Double.valueOf(s) : null); } catch (Exception e) { r.setRating(null); }
                }
            } else if ("total_time".equals(field) || "totalTime".equalsIgnoreCase(field)) {
                r.setTotalTime(parser.getValueAsInt(0));
            } else if ("prep_time".equals(field) || "prepTime".equalsIgnoreCase(field)) {
                r.setPrepTime(parser.getValueAsInt(0));
            } else if ("cook_time".equals(field) || "cookTime".equalsIgnoreCase(field)) {
                r.setCookTime(parser.getValueAsInt(0));
            } else if ("description".equals(field)) {
                r.setDescription(parser.getValueAsString(null));
            } else if ("serves".equals(field)) {
                r.setServes(parser.getValueAsString(null));
            } else if ("ingredients".equals(field)) {
                if (parser.currentToken() == JsonToken.START_ARRAY) {
                    List<String> list = new ArrayList<>();
                    while (parser.nextToken() != JsonToken.END_ARRAY) {
                        list.add(parser.getValueAsString(""));
                    }
                    r.setIngredients(list);
                } else {
                    parser.skipChildren();
                }
            } else if ("instructions".equals(field)) {
                if (parser.currentToken() == JsonToken.START_ARRAY) {
                    List<String> list = new ArrayList<>();
                    while (parser.nextToken() != JsonToken.END_ARRAY) {
                        list.add(parser.getValueAsString(""));
                    }
                    r.setInstructions(list);
                } else {
                    parser.skipChildren();
                }
            } else if ("nutrients".equals(field) || "nutrition".equalsIgnoreCase(field)) {
                if (parser.currentToken() == JsonToken.START_OBJECT) {
                    while (parser.nextToken() != JsonToken.END_OBJECT) {
                        String nf = parser.getCurrentName();
                        parser.nextToken();
                        String val = parser.getValueAsString(null);
                        if ("calories".equalsIgnoreCase(nf)) n.setCalories(val);
                        else if ("carbohydrateContent".equalsIgnoreCase(nf)) n.setCarbohydrateContent(val);
                        else if ("cholesterolContent".equalsIgnoreCase(nf)) n.setCholesterolContent(val);
                        else if ("fiberContent".equalsIgnoreCase(nf)) n.setFiberContent(val);
                        else if ("proteinContent".equalsIgnoreCase(nf)) n.setProteinContent(val);
                        else if ("saturatedFatContent".equalsIgnoreCase(nf)) n.setSaturatedFatContent(val);
                        else if ("sodiumContent".equalsIgnoreCase(nf)) n.setSodiumContent(val);
                        else if ("sugarContent".equalsIgnoreCase(nf)) n.setSugarContent(val);
                        else if ("fatContent".equalsIgnoreCase(nf)) n.setFatContent(val);
                        else if ("unsaturatedFatContent".equalsIgnoreCase(nf)) n.setUnsaturatedFatContent(val);
                        else {
                            // ignore unknown nutrient keys
                        }
                    }
                } else {
                    parser.skipChildren();
                }
            } else {
                // skip other/unexpected fields
                parser.skipChildren();
            }
        }
        return r;
    }
}

