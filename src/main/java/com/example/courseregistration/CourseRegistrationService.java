package com.example.courseregistration;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CourseRegistrationService {
    private final Set<Learner> learners = new LinkedHashSet<>();
    private final Set<Course> courses = new LinkedHashSet<>();

    public RegistrationStatus addLearner(Learner learner) {
        if (learner == null) {
            return RegistrationStatus.INVALID_REQUEST;
        }
        if (!learners.add(learner)) {
            return RegistrationStatus.DUPLICATE;
        }
        return RegistrationStatus.LEARNER_ADDED;
    }

    public RegistrationStatus addCourse(Course course) {
        if (course == null) {
            return RegistrationStatus.INVALID_REQUEST;
        }
        if (!courses.add(course)) {
            return RegistrationStatus.DUPLICATE;
        }
        return RegistrationStatus.COURSE_ADDED;
    }

    public RegistrationStatus enroll(String learnerId, String courseId) {
        if (isBlank(learnerId) || isBlank(courseId)) {
            return RegistrationStatus.INVALID_REQUEST;
        }

        Learner learner = findLearner(learnerId);
        Course course = findCourse(courseId);
        if (learner == null || course == null) {
            return RegistrationStatus.NOT_FOUND;
        }
        if (course.enrolledLearners().contains(learner) || course.waitlist().contains(learner)) {
            return RegistrationStatus.DUPLICATE;
        }
        if (!course.isEligible(learner)) {
            return RegistrationStatus.INELIGIBLE;
        }
        if (course.hasAvailableSeat()) {
            course.enrolledLearners().add(learner);
            return RegistrationStatus.ENROLLED;
        }

        course.waitlist().add(learner);
        return RegistrationStatus.WAITLISTED;
    }

    public RegistrationStatus drop(String learnerId, String courseId) {
        if (isBlank(learnerId) || isBlank(courseId)) {
            return RegistrationStatus.INVALID_REQUEST;
        }

        Learner learner = findLearner(learnerId);
        Course course = findCourse(courseId);
        if (learner == null || course == null) {
            return RegistrationStatus.NOT_FOUND;
        }
        if (!course.enrolledLearners().remove(learner)) {
            return RegistrationStatus.NOT_ENROLLED;
        }

        Iterator<Learner> waitlistIterator = course.waitlist().iterator();
        while (waitlistIterator.hasNext()) {
            Learner waitlistedLearner = waitlistIterator.next();
            if (course.isEligible(waitlistedLearner)) {
                waitlistIterator.remove();
                course.enrolledLearners().add(waitlistedLearner);
                return RegistrationStatus.DROPPED_AND_PROMOTED;
            }
        }

        return RegistrationStatus.DROPPED;
    }

    public List<Learner> getEnrolledLearners(String courseId) {
        return requireCourse(courseId).getEnrolledLearners();
    }

    public List<Learner> getWaitlistedLearners(String courseId) {
        return requireCourse(courseId).getWaitlist();
    }

    private Learner findLearner(String learnerId) {
        for (Learner learner : learners) {
            if (learner.getId().equals(learnerId)) {
                return learner;
            }
        }
        return null;
    }

    private Course findCourse(String courseId) {
        for (Course course : courses) {
            if (course.getId().equals(courseId)) {
                return course;
            }
        }
        return null;
    }

    private Course requireCourse(String courseId) {
        if (isBlank(courseId)) {
            throw new IllegalArgumentException("Course ID must not be blank.");
        }
        Course course = findCourse(courseId);
        if (course == null) {
            throw new IllegalArgumentException("Course not found: " + courseId);
        }
        return course;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
