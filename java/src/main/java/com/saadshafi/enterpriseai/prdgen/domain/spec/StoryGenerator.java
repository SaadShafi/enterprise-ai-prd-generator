package com.saadshafi.enterpriseai.prdgen.domain.spec;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Requirement -> user story with persona, Given/When/Then criteria, INVEST warnings and estimate. */
public final class StoryGenerator {

    private static final Map<String, String> PERSONAS = Map.of(
            "customer", "customer", "admin", "administrator", "agent", "support agent",
            "manager", "branch manager", "merchant", "merchant", "auditor", "auditor", "developer", "developer");
    private static final List<String> VAGUE = List.of("fast", "quick", "easy", "user-friendly", "intuitive",
            "simple", "seamless", "robust", "better");
    private static final Pattern SO_THAT = Pattern.compile("(?i)\\b(?:so that|so|in order to)\\b(.+)$");
    private static final Pattern SUBJECT_FORM = Pattern.compile(
            "(?i)^(?:the|a|an)\\s+(.+?)\\s+(?:should|must|needs? to|has to)\\s+(.+)$");
    private static final int[] FIBONACCI = {1, 2, 3, 5, 8, 13};

    public List<UserStory> generate(List<NoteItem> items, String keyPrefix) {
        List<UserStory> stories = new ArrayList<>();
        int n = 1;
        for (NoteItem item : items) {
            if (item.kind() == NoteItem.Kind.REQUIREMENT) {
                stories.add(toStory(item.text(), keyPrefix + "-" + n++));
            }
        }
        return List.copyOf(stories);
    }

    UserStory toStory(String requirement, String key) {
        String lower = requirement.toLowerCase(Locale.ROOT);
        String persona = PERSONAS.entrySet().stream().filter(e -> lower.contains(e.getKey()))
                .map(Map.Entry::getValue).findFirst().orElse("bank user");
        String benefit = "the business need behind this requirement is met";
        String goal = requirement;
        Matcher m = SO_THAT.matcher(requirement);
        if (m.find()) {
            benefit = m.group(1).strip().replaceAll("[.]$", "");
            goal = requirement.substring(0, m.start()).strip();
        }
        goal = goal.replaceAll("[.]$", "").strip();
        String stripped = goal.replaceFirst("(?i)^(we|they|customers?|users?|admins?|agents?|managers?|merchants?)"
                + "\\s+(need|needs|must|should|want|wants)( to)?( be able to)?\\s+", "")
                .replaceFirst("(?i)^(need|must|should|want)( to)?\\s+", "").strip();
        String action;
        Matcher subject = SUBJECT_FORM.matcher(goal);
        if (!stripped.equals(goal) || !subject.matches()) {
            action = stripped.isEmpty() ? goal : Character.toLowerCase(stripped.charAt(0)) + stripped.substring(1);
            goal = "to " + action;
        } else {
            goal = "the " + subject.group(1) + " to " + subject.group(2);
            action = "use the " + subject.group(1);
        }
        List<String> criteria = List.of(
                "Given a signed-in " + persona + " When they " + action + " Then the action succeeds and is audited",
                "Given invalid or unauthorised input When they " + action
                        + " Then a clear error is shown and nothing changes");
        return new UserStory(key, persona, goal, benefit, criteria, estimate(lower), warnings(lower));
    }

    static List<String> warnings(String lower) {
        List<String> w = new ArrayList<>();
        boolean hasNumber = lower.matches(".*\\d.*");
        for (String v : VAGUE) {
            if (lower.matches(".*\\b" + Pattern.quote(v) + "\\b.*") && !hasNumber) {
                w.add("Testable: replace '" + v + "' with a measurable target");
            }
        }
        if (lower.contains(" and also ") || lower.contains(" as well as ")) {
            w.add("Independent/Small: split this compound requirement");
        }
        if (lower.split("\\s+").length > 40) {
            w.add("Small: requirement is long, consider splitting");
        }
        return w;
    }

    static int estimate(String lower) {
        int complexity = 1;
        String[][] signals = {
            {"integrat", "api", "jira", "third-party", "external"},
            {"security", "encrypt", "permission", "role", "audit", "compliance"},
            {"migrat", "import", "export", "sync"},
            {"report", "dashboard", "analytics"},
            {"screen", "ui", "page", "mobile", "app"},
            {"real-time", "realtime", "notification", "stream"},
        };
        for (String[] group : signals) {
            for (String s : group) {
                if (lower.contains(s)) {
                    complexity++;
                    break;
                }
            }
        }
        return FIBONACCI[Math.min(complexity - 1, FIBONACCI.length - 1)];
    }
}
