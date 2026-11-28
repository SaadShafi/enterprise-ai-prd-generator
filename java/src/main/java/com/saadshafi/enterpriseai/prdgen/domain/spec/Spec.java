package com.saadshafi.enterpriseai.prdgen.domain.spec;

import java.util.List;

/** A spec under the approval workflow: DRAFT -> IN_REVIEW -> APPROVED -> PUBLISHED. */
public final class Spec {

    public enum Status { DRAFT, IN_REVIEW, APPROVED, PUBLISHED }

    private final String id;
    private final String author;
    private final String markdown;
    private final List<UserStory> stories;
    private Status status = Status.DRAFT;
    private String approver;

    public Spec(String id, String author, String markdown, List<UserStory> stories) {
        this.id = id;
        this.author = author;
        this.markdown = markdown;
        this.stories = List.copyOf(stories);
    }

    public void submit(String actor) {
        require(Status.DRAFT);
        if (!author.equals(actor)) {
            throw new IllegalStateException("only the author can submit the spec");
        }
        status = Status.IN_REVIEW;
    }

    public void approve(String reviewer) {
        require(Status.IN_REVIEW);
        if (author.equals(reviewer)) {
            throw new IllegalStateException("the author cannot approve their own spec");
        }
        approver = reviewer;
        status = Status.APPROVED;
    }

    public void markPublished() {
        require(Status.APPROVED);
        status = Status.PUBLISHED;
    }

    private void require(Status expected) {
        if (status != expected) {
            throw new IllegalStateException("spec is " + status + ", expected " + expected);
        }
    }

    public String id() {
        return id;
    }

    public String author() {
        return author;
    }

    public String markdown() {
        return markdown;
    }

    public List<UserStory> stories() {
        return stories;
    }

    public Status status() {
        return status;
    }

    public String approver() {
        return approver;
    }
}
