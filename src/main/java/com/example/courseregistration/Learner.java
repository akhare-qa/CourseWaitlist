package com.example.courseregistration;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class Learner {
    private final String id;
    private final Set<String> completedPrerequisites;

    public Learner(String id) {
        this(id, Set.of());
    }

    public Learner(String id, Collection<String> completedPrerequisites) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Learner ID must not be blank.");
        }
        if (completedPrerequisites == null) {
            throw new IllegalArgumentException("Completed prerequisites must not be null.");
        }

        this.id = id;
        this.completedPrerequisites = new LinkedHashSet<>(completedPrerequisites);
    }

    public String getId() {
        return id;
    }

    public boolean hasCompleted(String courseId) {
        return completedPrerequisites.contains(courseId);
    }

    public void completePrerequisite(String courseId) {
        if (courseId == null || courseId.isBlank()) {
            throw new IllegalArgumentException("Prerequisite course ID must not be blank.");
        }
        completedPrerequisites.add(courseId);
    }

    public void removeCompletedPrerequisite(String courseId) {
        completedPrerequisites.remove(courseId);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Learner learner)) {
            return false;
        }
        return id.equals(learner.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
