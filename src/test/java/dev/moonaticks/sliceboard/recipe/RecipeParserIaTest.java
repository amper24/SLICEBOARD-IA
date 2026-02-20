package dev.moonaticks.sliceboard.recipe;

import dev.moonaticks.sliceboard.domain.model.ItemRef;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RecipeParserIaTest {
    @Test
    void shouldParseIaRecipeWhenIaAllowed() throws Exception {
        Path dir = Files.createTempDirectory("recipes-ia");
        Path file = dir.resolve("test.yml");

        String yaml = """
                recipes:
                  cut_custom:
                    input:
                      type: IA
                      id: custom:input
                    tools:
                      - type: IA
                        id: custom:tool
                    outputs:
                      - item:
                          type: IA
                          id: custom:output
                        min: 1
                        max: 2
                        chance: 1.0
                """;

        Files.writeString(file, yaml);

        RecipeParser parser = new RecipeParser(true);
        var recipes = parser.parseDirectory(dir.toFile(), List.of(ItemRef.ia("default:tool")));

        assertEquals(1, recipes.size());
        assertEquals("custom:input", recipes.get(0).input().iaId());
    }
}
