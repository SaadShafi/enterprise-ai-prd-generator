package com.saadshafi.enterpriseai.prdgen.domain.spec;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Classifies meeting-note lines with cue phrases (deterministic, auditable, no model needed). */
public final class MeetingNotesParser {

    private static final Pattern OWNER = Pattern.compile("(?i)(?:@(\\w+)|owner:\\s*(\\w+)|\\b(\\w+) will\\b)");
    private static final Pattern BULLET = Pattern.compile("^\\s*(?:[-*\\u2022]|\\d+[.)])\\s*");

    public List<NoteItem> parse(String notes) {
        if (notes == null || notes.isBlank()) {
            throw new IllegalArgumentException("notes are required");
        }
        List<NoteItem> items = new ArrayList<>();
        for (String raw : notes.split("\\R")) {
            String line = BULLET.matcher(raw).replaceFirst("").strip();
            if (line.isEmpty()) {
                continue;
            }
            items.add(classify(line));
        }
        return List.copyOf(items);
    }

    NoteItem classify(String line) {
        String l = line.toLowerCase(Locale.ROOT);
        if (l.startsWith("action") || l.startsWith("todo") || l.contains(" will ") || l.contains("@")) {
            return new NoteItem(NoteItem.Kind.ACTION, stripLabel(line), owner(line));
        }
        if (l.startsWith("decision") || l.contains("decided") || l.contains("agreed")) {
            return new NoteItem(NoteItem.Kind.DECISION, stripLabel(line), null);
        }
        if (l.startsWith("risk") || l.contains("concern") || l.contains("blocker")) {
            return new NoteItem(NoteItem.Kind.RISK, stripLabel(line), null);
        }
        if (l.endsWith("?")) {
            return new NoteItem(NoteItem.Kind.QUESTION, line, null);
        }
        if (l.startsWith("requirement") || l.contains("need") || l.contains("must") || l.contains("should")
                || l.contains("want") || l.contains("able to")) {
            return new NoteItem(NoteItem.Kind.REQUIREMENT, stripLabel(line), null);
        }
        return new NoteItem(NoteItem.Kind.INFO, line, null);
    }

    private static String stripLabel(String line) {
        return line.replaceFirst("(?i)^(action|todo|decision|risk|requirement)s?\\s*[:\\-]\\s*", "").strip();
    }

    private static String owner(String line) {
        Matcher m = OWNER.matcher(line);
        if (m.find()) {
            for (int g = 1; g <= 3; g++) {
                if (m.group(g) != null) {
                    return m.group(g);
                }
            }
        }
        return null;
    }
}
