package com.saadshafi.enterpriseai.prdgen.domain.spec;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class SpecEngineTest {

    private static final String NOTES = """
            - Customers need to download statements as PDF so that they can share them with lenders
            - Decision: launch on mobile first
            - Admins must manage user roles with audit logs
            - The dashboard should be fast and also easy
            - Risk: JIRA API rate limits during bulk publish
            - Do we support Urdu statements?
            - Action: @sara will draft the API contract
            """;

    @Test
    void parsesAllKinds() {
        var items = new MeetingNotesParser().parse(NOTES);
        assertThat(items).extracting(NoteItem::kind).contains(NoteItem.Kind.REQUIREMENT, NoteItem.Kind.DECISION,
                NoteItem.Kind.RISK, NoteItem.Kind.QUESTION, NoteItem.Kind.ACTION);
        assertThat(items.stream().filter(i -> i.kind() == NoteItem.Kind.ACTION).findFirst().orElseThrow().owner())
                .isEqualTo("sara");
    }

    @Test
    void generatesStoriesWithPersonaBenefitAndWarnings() {
        var stories = new StoryGenerator().generate(new MeetingNotesParser().parse(NOTES), "PAY");
        assertThat(stories).hasSize(3);
        var first = stories.get(0);
        assertThat(first.persona()).isEqualTo("customer");
        assertThat(first.benefit()).isEqualTo("they can share them with lenders");
        assertThat(first.text()).startsWith("As a customer, I want to download statements as PDF");
        assertThat(first.acceptanceCriteria()).allMatch(c -> c.startsWith("Given"));
        assertThat(stories.get(2).warnings()).anyMatch(w -> w.startsWith("Testable"))
                .anyMatch(w -> w.startsWith("Independent"));
        assertThat(stories.get(1).storyPoints()).isGreaterThan(1);
    }

    @Test
    void rendersPrd() {
        var items = new MeetingNotesParser().parse(NOTES);
        var md = new PrdRenderer().render("Statements", items, new StoryGenerator().generate(items, "PAY"));
        assertThat(md).contains("# Statements", "## Decisions", "PAY-1", "## Risks", "- [ ] ", "owner: sara");
    }

    @Test
    void approvalWorkflowEnforcesMakerChecker() {
        var spec = new Spec("s1", "author", "# x", List.of());
        assertThatThrownBy(() -> spec.approve("reviewer")).isInstanceOf(IllegalStateException.class);
        spec.submit("author");
        assertThatThrownBy(() -> spec.approve("author")).isInstanceOf(IllegalStateException.class);
        spec.approve("reviewer");
        spec.markPublished();
        assertThat(spec.status()).isEqualTo(Spec.Status.PUBLISHED);
    }
}
