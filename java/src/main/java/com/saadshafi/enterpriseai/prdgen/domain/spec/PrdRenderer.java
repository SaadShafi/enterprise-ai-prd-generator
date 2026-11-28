package com.saadshafi.enterpriseai.prdgen.domain.spec;

import java.util.List;
import java.util.function.Predicate;

/** Renders the PRD as Markdown. */
public final class PrdRenderer {

    public String render(String title, List<NoteItem> items, List<UserStory> stories) {
        StringBuilder md = new StringBuilder("# ").append(title).append("\n\n");
        md.append("## Overview\n\n").append(stories.size()).append(" user stories, ")
                .append(stories.stream().mapToInt(UserStory::storyPoints).sum()).append(" story points.\n\n");
        section(md, "Decisions", items, i -> i.kind() == NoteItem.Kind.DECISION);
        md.append("## User stories\n\n");
        for (UserStory s : stories) {
            md.append("### ").append(s.key()).append(" (").append(s.storyPoints()).append(" pts)\n\n")
                    .append(s.text()).append("\n\n**Acceptance criteria**\n\n");
            s.acceptanceCriteria().forEach(c -> md.append("- ").append(c).append('\n'));
            if (!s.warnings().isEmpty()) {
                md.append("\n**Quality warnings**\n\n");
                s.warnings().forEach(w -> md.append("- ").append(w).append('\n'));
            }
            md.append('\n');
        }
        section(md, "Risks", items, i -> i.kind() == NoteItem.Kind.RISK);
        section(md, "Open questions", items, i -> i.kind() == NoteItem.Kind.QUESTION);
        md.append("## Action items\n\n");
        items.stream().filter(i -> i.kind() == NoteItem.Kind.ACTION).forEach(i -> md.append("- [ ] ")
                .append(i.text()).append(i.owner() == null ? "" : " (owner: " + i.owner() + ")").append('\n'));
        return md.toString();
    }

    private static void section(StringBuilder md, String heading, List<NoteItem> items, Predicate<NoteItem> filter) {
        md.append("## ").append(heading).append("\n\n");
        List<NoteItem> selected = items.stream().filter(filter).toList();
        if (selected.isEmpty()) {
            md.append("None recorded.\n\n");
            return;
        }
        selected.forEach(i -> md.append("- ").append(i.text()).append('\n'));
        md.append('\n');
    }
}
