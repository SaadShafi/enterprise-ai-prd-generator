package com.saadshafi.enterpriseai.prdgen.domain.spec;

import java.util.List;

/** A generated user story with acceptance criteria, estimate and quality warnings. */
public record UserStory(String key, String persona, String goal, String benefit, List<String> acceptanceCriteria,
        int storyPoints, List<String> warnings) {

    public UserStory {
        acceptanceCriteria = List.copyOf(acceptanceCriteria);
        warnings = List.copyOf(warnings);
    }

    public String text() {
        String article = "aeiou".indexOf(Character.toLowerCase(persona.charAt(0))) >= 0 ? "an" : "a";
        return "As " + article + " " + persona + ", I want " + goal + ", so that " + benefit + ".";
    }
}
