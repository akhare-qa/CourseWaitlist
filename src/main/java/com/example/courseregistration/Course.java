package com.example.courseregistration;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Course {
    private final String id;
    private final int capacity;
    private final Set<String> prerequisites;
    private final Set<Learner> enrolledLearners = new LinkedHashSet<>();
    private final Set<Learner> waitlist = new LinkedHashSet<>();

    public Course(String id, int capacity) {
        this(id, capacity, Set.of());
    }

    public Course(String id, int capacity, Collection<String> prerequisites) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Course ID must not be blank.");
        }
        if (capacity < 1) {
            throw new IllegalArgumentException("Course capacity must be at least one.");
        }
        if (prerequisites == null) {
            throw new IllegalArgumentException("Prerequisites must not be null.");
        }

        this.id = id;
        this.capacity = capacity;
        this.prerequisites = new LinkedHashSet<>(prerequisites);
    }

    public String getId() {
        return id;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean hasAvailableSeat() {
        return enrolledLearners.size() < capacity;
    }

    public boolean isEligible(Learner learner) {
        for (String prerequisite : prerequisites) {
            if (!learner.hasCompleted(prerequisite)) {
                return false;
            }
        }
        return true;
    }

    public List<Learner> getEnrolledLearners() {
        return List.copyOf(enrolledLearners);
    }

    public List<Learner> getWaitlist() {
        return List.copyOf(waitlist);
    }

    Set<Learner> enrolledLearners() {
        return enrolledLearners;
    }

    Set<Learner> waitlist() {
        return waitlist;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Course course)) {
            return false;
        }
        return id.equals(course.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
