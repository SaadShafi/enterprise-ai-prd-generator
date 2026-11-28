package com.saadshafi.enterpriseai.prdgen.application;

import com.saadshafi.enterpriseai.prdgen.domain.spec.MeetingNotesParser;
import com.saadshafi.enterpriseai.prdgen.domain.spec.NoteItem;
import com.saadshafi.enterpriseai.prdgen.domain.spec.PrdRenderer;
import com.saadshafi.enterpriseai.prdgen.domain.spec.Spec;
import com.saadshafi.enterpriseai.prdgen.domain.spec.StoryGenerator;
import com.saadshafi.enterpriseai.prdgen.domain.spec.TrackerPort;
import com.saadshafi.enterpriseai.prdgen.domain.spec.UserStory;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Use cases for the spec lifecycle. */
public final class SpecWorkflowService {

    private final MeetingNotesParser parser = new MeetingNotesParser();
    private final StoryGenerator generator = new StoryGenerator();
    private final PrdRenderer renderer = new PrdRenderer();
    private final TrackerPort tracker;
    private final Map<String, Spec> specs = new ConcurrentHashMap<>();

    public SpecWorkflowService(TrackerPort tracker) {
        this.tracker = tracker;
    }

    public Spec draft(String author, String title, String notes, String keyPrefix) {
        List<NoteItem> items = parser.parse(notes);
        List<UserStory> stories = generator.generate(items, keyPrefix);
        Spec spec = new Spec(UUID.randomUUID().toString(), author, renderer.render(title, items, stories), stories);
        specs.put(spec.id(), spec);
        return spec;
    }

    public Optional<Spec> find(String id) {
        return Optional.ofNullable(specs.get(id));
    }

    public List<String> publish(Spec spec) {
        if (spec.status() != Spec.Status.APPROVED) {
            throw new IllegalStateException("only approved specs can be published");
        }
        List<String> keys = tracker.publish(spec);
        spec.markPublished();
        return keys;
    }
}
