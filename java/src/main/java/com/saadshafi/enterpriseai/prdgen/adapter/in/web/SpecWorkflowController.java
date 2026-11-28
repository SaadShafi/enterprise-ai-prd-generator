package com.saadshafi.enterpriseai.prdgen.adapter.in.web;

import com.saadshafi.enterpriseai.prdgen.application.SpecWorkflowService;
import com.saadshafi.enterpriseai.prdgen.domain.spec.Spec;
import com.saadshafi.enterpriseai.prdgen.domain.spec.UserStory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Spec lifecycle API; the acting user always comes from the JWT. */
@RestController
@RequestMapping("/api/v1/specs")
public class SpecWorkflowController {

    private final SpecWorkflowService service;

    public SpecWorkflowController(SpecWorkflowService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SpecView draft(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody DraftRequest body) {
        return SpecView.of(service.draft(jwt.getSubject(), body.title(), body.notes(), body.keyPrefix()));
    }

    @PostMapping("/{id}/submit")
    public SpecView submit(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        Spec spec = find(id);
        spec.submit(jwt.getSubject());
        return SpecView.of(spec);
    }

    @PostMapping("/{id}/approve")
    public SpecView approve(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        Spec spec = find(id);
        spec.approve(jwt.getSubject());
        return SpecView.of(spec);
    }

    @PostMapping("/{id}/publish")
    public List<String> publish(@PathVariable String id) {
        return service.publish(find(id));
    }

    @GetMapping("/{id}")
    public SpecView get(@PathVariable String id) {
        return SpecView.of(find(id));
    }

    private Spec find(String id) {
        return service.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "spec not found"));
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String conflict(IllegalStateException ex) {
        return ex.getMessage();
    }

    public record DraftRequest(@NotBlank @Size(max = 200) String title, @NotBlank @Size(max = 50_000) String notes,
            @NotBlank @Pattern(regexp = "[A-Z]{2,10}") String keyPrefix) {
    }

    public record SpecView(String id, String status, String author, String approver, String markdown,
            List<UserStory> stories) {
        static SpecView of(Spec s) {
            return new SpecView(s.id(), s.status().name(), s.author(), s.approver(), s.markdown(), s.stories());
        }
    }
}
