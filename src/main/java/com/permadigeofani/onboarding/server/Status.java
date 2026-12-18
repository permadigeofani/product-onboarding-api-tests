package com.permadigeofani.onboarding.server;

import java.util.Set;

/** A product status and the actions that it allows. */
enum Status {
    DRAFT("edit", "submit", "delete"),
    WAITING_FOR_APPROVAL("approve", "reject"),
    REJECTED("edit", "submit", "delete"),
    PUBLISHED("revise");

    private final Set<String> allowedActions;

    Status(String... allowedActions) {
        this.allowedActions = Set.of(allowedActions);
    }

    boolean allows(String action) {
        return allowedActions.contains(action);
    }
}
