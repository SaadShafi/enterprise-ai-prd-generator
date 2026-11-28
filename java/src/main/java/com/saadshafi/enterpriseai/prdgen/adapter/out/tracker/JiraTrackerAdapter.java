package com.saadshafi.enterpriseai.prdgen.adapter.out.tracker;

import com.saadshafi.enterpriseai.prdgen.domain.spec.Spec;
import com.saadshafi.enterpriseai.prdgen.domain.spec.TrackerPort;
import com.saadshafi.enterpriseai.prdgen.domain.spec.UserStory;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** JIRA Cloud REST v3 adapter. Base URL, user and API token come from configuration only. */
@Component
public class JiraTrackerAdapter implements TrackerPort {

    private final RestClient client;
    private final String projectKey;

    public JiraTrackerAdapter(RestClient.Builder builder,
            @Value("${jira.base-url:https://example.atlassian.net}") String baseUrl,
            @Value("${jira.user:}") String user,
            @Value("${jira.api-token:}") String token,
            @Value("${jira.project-key:AI}") String projectKey) {
        String basic = Base64.getEncoder().encodeToString((user + ":" + token).getBytes(StandardCharsets.UTF_8));
        this.client = builder.baseUrl(baseUrl).defaultHeader("Authorization", "Basic " + basic).build();
        this.projectKey = projectKey;
    }

    static Map<String, Object> issuePayload(String projectKey, UserStory story) {
        String description = story.text() + "\n\nAcceptance criteria:\n- "
                + String.join("\n- ", story.acceptanceCriteria());
        return Map.of("fields", Map.of(
                "project", Map.of("key", projectKey),
                "issuetype", Map.of("name", "Story"),
                "summary", story.key() + ": " + truncate(story.goal(), 200),
                "description", Map.of("type", "doc", "version", 1, "content", List.of(Map.of(
                        "type", "paragraph", "content", List.of(Map.of("type", "text", "text", description))))),
                "labels", List.of("generated-from-notes")));
    }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }

    @Override
    public List<String> publish(Spec spec) {
        List<String> keys = new ArrayList<>();
        for (UserStory story : spec.stories()) {
            CreatedIssue created = client.post().uri("/rest/api/3/issue").contentType(MediaType.APPLICATION_JSON)
                    .body(issuePayload(projectKey, story)).retrieve().body(CreatedIssue.class);
            if (created != null) {
                keys.add(created.key());
            }
        }
        return List.copyOf(keys);
    }

    record CreatedIssue(String id, String key) {
    }
}
