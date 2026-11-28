package com.saadshafi.enterpriseai.prdgen.domain.spec;

/** One classified line from meeting notes. */
public record NoteItem(Kind kind, String text, String owner) {

    public enum Kind { REQUIREMENT, DECISION, ACTION, RISK, QUESTION, INFO }
}
