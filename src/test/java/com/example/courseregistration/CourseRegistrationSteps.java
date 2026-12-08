package com.example.courseregistration;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class CourseRegistrationSteps {
    private CourseRegistrationService service;
    private final Map<String, Course> courses = new LinkedHashMap<>();
    private final Map<String, Learner> learners = new LinkedHashMap<>();
    private final Map<String, List<String>> prerequisitesByCourse = new LinkedHashMap<>();
    private RegistrationStatus previousEnrollmentResult;
    private RegistrationStatus lastEnrollmentResult;
    private RegistrationStatus previousDropResult;
    private RegistrationStatus lastDropResult;

    @Given("the registration system starts empty")
    public void startWithEmptyRegistrationSystem() {
        service = new CourseRegistrationService();
        courses.clear();
        learners.clear();
        prerequisitesByCourse.clear();
        previousEnrollmentResult = null;
        lastEnrollmentResult = null;
        previousDropResult = null;
        lastDropResult = null;
    }

    @Given("the following course is available:")
    public void addCourse(DataTable table) {
        for (Map<String, String> row : table.asMaps(String.class, String.class)) {
            String courseId = row.get("course");
            List<String> prerequisites = parseIds(row.get("prerequisites"));
            Course course = new Course(
                    courseId,
                    Integer.parseInt(row.get("capacity")),
                    prerequisites);

            assertEquals(service.addCourse(course), RegistrationStatus.COURSE_ADDED,
                    "Course should be added only once: " + courseId);
            courses.put(courseId, course);
            prerequisitesByCourse.put(courseId, prerequisites);
        }
    }

    @Given("the following learners are registered:")
    public void addLearners(DataTable table) {
        for (Map<String, String> row : table.asMaps(String.class, String.class)) {
            String learnerId = row.get("learner");
            Learner learner = new Learner(learnerId, parseIds(row.get("completed prerequisites")));

            assertEquals(service.addLearner(learner), RegistrationStatus.LEARNER_ADDED,
                    "Learner should be added only once: " + learnerId);
            learners.put(learnerId, learner);
        }
    }

    @When("{string} enrolls in {string}")
    public void enrollLearner(String learnerId, String courseId) {
        recordEnrollment(learnerId, courseId);
    }

    @When("{string} tries to enroll in {string}")
    public void tryToEnrollLearner(String learnerId, String courseId) {
        recordEnrollment(learnerId, courseId);
    }

    @When("{string} requests enrollment in {string} again")
    public void requestEnrollmentAgain(String learnerId, String courseId) {
        recordEnrollment(learnerId, courseId);
    }

    @When("{string} no longer meets the prerequisites for {string}")
    public void learnerNoLongerMeetsPrerequisites(String learnerId, String courseId) {
        Learner learner = requireLearner(learnerId);
        requireCourse(courseId);
        for (String prerequisite : prerequisitesByCourse.get(courseId)) {
            learner.removeCompletedPrerequisite(prerequisite);
        }
    }

    @When("{string} drops {string}")
    public void dropCourse(String learnerId, String courseId) {
        recordDrop(learnerId, courseId);
    }

    @When("a learner with a blank ID requests to drop {string}")
    public void dropCourseWithBlankLearnerId(String courseId) {
        recordDrop("", courseId);
    }

    @When("{string} tries to drop {string} again")
    public void requestDropAgain(String learnerId, String courseId) {
        recordDrop(learnerId, courseId);
    }

    @Then("{string} should be enrolled in {string}")
    public void learnerShouldBeEnrolled(String learnerId, String courseId) {
        assertTrue(containsLearner(service.getEnrolledLearners(courseId), learnerId),
                learnerId + " should be enrolled in " + courseId);
    }

    @Then("{string} should have {int} available seat(s)")
    public void courseShouldHaveAvailableSeats(String courseId, int expectedSeats) {
        int actualSeats = requireCourse(courseId).getCapacity()
                - service.getEnrolledLearners(courseId).size();
        assertEquals(actualSeats, expectedSeats, "Unexpected available seats for " + courseId);
    }

    @Then("{string} should be on the waitlist for {string}")
    public void learnerShouldBeWaitlisted(String learnerId, String courseId) {
        assertTrue(containsLearner(service.getWaitlistedLearners(courseId), learnerId),
                learnerId + " should be on the waitlist for " + courseId);
    }

    @Then("the first enrollment request should succeed")
    public void firstEnrollmentShouldSucceed() {
        assertEquals(previousEnrollmentResult, RegistrationStatus.ENROLLED);
    }

    @Then("the second request should be reported as a duplicate")
    public void secondEnrollmentShouldBeDuplicate() {
        assertEquals(lastEnrollmentResult, RegistrationStatus.DUPLICATE);
    }

    @Then("{string} should be enrolled in {string} only once")
    public void learnerShouldBeEnrolledOnlyOnce(String learnerId, String courseId) {
        long matchingEnrollments = service.getEnrolledLearners(courseId).stream()
                .filter(learner -> learner.getId().equals(learnerId))
                .count();
        assertEquals(matchingEnrollments, 1L);
    }

    @Then("the drop should succeed")
    public void dropShouldSucceed() {
        assertEquals(lastDropResult, RegistrationStatus.DROPPED);
    }

    @Then("{string} should no longer be enrolled in {string}")
    public void learnerShouldNoLongerBeEnrolled(String learnerId, String courseId) {
        assertFalse(containsLearner(service.getEnrolledLearners(courseId), learnerId),
                learnerId + " should no longer be enrolled in " + courseId);
    }

    @Then("{string} should be promoted to {string}")
    public void learnerShouldBePromoted(String learnerId, String courseId) {
        assertEquals(lastDropResult, RegistrationStatus.DROPPED_AND_PROMOTED);
        learnerShouldBeEnrolled(learnerId, courseId);
    }

    @Then("{string} should remain on the waitlist for {string}")
    public void learnerShouldRemainWaitlisted(String learnerId, String courseId) {
        learnerShouldBeWaitlisted(learnerId, courseId);
    }

    @Then("the request should be rejected because prerequisites are missing")
    public void enrollmentShouldBeRejectedForMissingPrerequisites() {
        assertEquals(lastEnrollmentResult, RegistrationStatus.INELIGIBLE);
    }

    @Then("{string} should not be enrolled or waitlisted for {string}")
    public void learnerShouldNotBeEnrolledOrWaitlisted(String learnerId, String courseId) {
        assertFalse(containsLearner(service.getEnrolledLearners(courseId), learnerId));
        assertFalse(containsLearner(service.getWaitlistedLearners(courseId), learnerId));
    }

    @Then("the drop request should be reported as invalid")
    public void dropRequestShouldBeInvalid() {
        assertEquals(lastDropResult, RegistrationStatus.INVALID_REQUEST);
    }

    @Then("{string} should remain enrolled in {string}")
    public void learnerShouldRemainEnrolled(String learnerId, String courseId) {
        learnerShouldBeEnrolled(learnerId, courseId);
    }

    @Then("the first drop should succeed")
    public void firstDropShouldSucceed() {
        assertEquals(previousDropResult, RegistrationStatus.DROPPED);
    }

    @Then("the second drop should be rejected because {string} is not enrolled")
    public void secondDropShouldBeRejected(String learnerId) {
        assertEquals(lastDropResult, RegistrationStatus.NOT_ENROLLED);
        assertFalse(isEnrolledAnywhere(learnerId));
    }

    private void recordEnrollment(String learnerId, String courseId) {
        previousEnrollmentResult = lastEnrollmentResult;
        lastEnrollmentResult = service.enroll(learnerId, courseId);
    }

    private void recordDrop(String learnerId, String courseId) {
        previousDropResult = lastDropResult;
        lastDropResult = service.drop(learnerId, courseId);
    }

    private List<String> parseIds(String ids) {
        if (ids == null || ids.isBlank() || ids.equalsIgnoreCase("none")) {
            return List.of();
        }

        List<String> parsedIds = new ArrayList<>();
        for (String id : ids.split(",")) {
            String trimmedId = id.trim();
            if (!trimmedId.isEmpty()) {
                parsedIds.add(trimmedId);
            }
        }
        return parsedIds;
    }

    private boolean containsLearner(List<Learner> courseLearners, String learnerId) {
        return courseLearners.stream().anyMatch(learner -> learner.getId().equals(learnerId));
    }

    private boolean isEnrolledAnywhere(String learnerId) {
        return courses.keySet().stream()
                .anyMatch(courseId -> containsLearner(service.getEnrolledLearners(courseId), learnerId));
    }

    private Course requireCourse(String courseId) {
        Course course = courses.get(courseId);
        if (course == null) {
            throw new IllegalArgumentException("Course was not set up in this scenario: " + courseId);
        }
        return course;
    }

    private Learner requireLearner(String learnerId) {
        Learner learner = learners.get(learnerId);
        if (learner == null) {
            throw new IllegalArgumentException("Learner was not set up in this scenario: " + learnerId);
        }
        return learner;
    }
}
