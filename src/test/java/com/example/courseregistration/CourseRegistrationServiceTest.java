package com.example.courseregistration;

import org.testng.annotations.Test;

import java.util.List;
import java.util.Set;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class CourseRegistrationServiceTest {
    @Test
    public void completingPrerequisiteMakesLearnerEligible() {
        Learner learner = new Learner("learner-1");

        learner.completePrerequisite("INTRO");

        assertTrue(learner.hasCompleted("INTRO"));
    }

    @Test
    public void enrollsEligibleLearnerAndRejectsDuplicateAndIneligibleRequests() {
        CourseRegistrationService service = new CourseRegistrationService();
        Course course = new Course("ADVANCED", 1, Set.of("INTRO"));
        Learner eligible = new Learner("learner-1", Set.of("INTRO"));
        Learner ineligible = new Learner("learner-2");
        Learner waitlisted = new Learner("learner-3", Set.of("INTRO"));

        assertEquals(service.addCourse(course), RegistrationStatus.COURSE_ADDED);
        assertEquals(service.addLearner(eligible), RegistrationStatus.LEARNER_ADDED);
        assertEquals(service.addLearner(ineligible), RegistrationStatus.LEARNER_ADDED);
        assertEquals(service.addLearner(waitlisted), RegistrationStatus.LEARNER_ADDED);
        assertEquals(service.enroll("learner-1", "ADVANCED"), RegistrationStatus.ENROLLED);
        assertEquals(service.enroll("learner-1", "ADVANCED"), RegistrationStatus.DUPLICATE);
        assertEquals(service.enroll("learner-2", "ADVANCED"), RegistrationStatus.INELIGIBLE);
        assertEquals(service.enroll("learner-3", "ADVANCED"), RegistrationStatus.WAITLISTED);
        assertEquals(service.enroll("learner-3", "ADVANCED"), RegistrationStatus.DUPLICATE);
        assertEquals(service.getEnrolledLearners("ADVANCED"), List.of(eligible));
        assertEquals(service.getWaitlistedLearners("ADVANCED"), List.of(waitlisted));
    }

    @Test
    public void promotesFirstEligibleLearnerAndKeepsIneligibleLearnerInWaitlistOrder() {
        CourseRegistrationService service = new CourseRegistrationService();
        Course course = new Course("ADVANCED", 1, Set.of("INTRO"));
        Learner enrolled = new Learner("enrolled", Set.of("INTRO"));
        Learner firstWaitlisted = new Learner("first", Set.of("INTRO"));
        Learner secondWaitlisted = new Learner("second", Set.of("INTRO"));
        Learner thirdWaitlisted = new Learner("third", Set.of("INTRO"));

        service.addCourse(course);
        service.addLearner(enrolled);
        service.addLearner(firstWaitlisted);
        service.addLearner(secondWaitlisted);
        service.addLearner(thirdWaitlisted);
        service.enroll("enrolled", "ADVANCED");
        service.enroll("first", "ADVANCED");
        service.enroll("second", "ADVANCED");
        service.enroll("third", "ADVANCED");
        firstWaitlisted.removeCompletedPrerequisite("INTRO");

        assertEquals(service.drop("enrolled", "ADVANCED"), RegistrationStatus.DROPPED_AND_PROMOTED);
        assertEquals(service.getEnrolledLearners("ADVANCED"), List.of(secondWaitlisted));
        assertEquals(service.getWaitlistedLearners("ADVANCED"), List.of(firstWaitlisted, thirdWaitlisted));
    }

    @Test
    public void repeatedDropDoesNotChangeEnrollmentOrWaitlist() {
        CourseRegistrationService service = new CourseRegistrationService();
        Course course = new Course("INTRO", 1);
        Learner enrolled = new Learner("learner-1");

        service.addCourse(course);
        service.addLearner(enrolled);
        service.enroll("learner-1", "INTRO");

        assertEquals(service.drop("learner-1", "INTRO"), RegistrationStatus.DROPPED);
        assertEquals(service.drop("learner-1", "INTRO"), RegistrationStatus.NOT_ENROLLED);
        assertEquals(service.getEnrolledLearners("INTRO"), List.of());
        assertEquals(service.getWaitlistedLearners("INTRO"), List.of());
    }
}
