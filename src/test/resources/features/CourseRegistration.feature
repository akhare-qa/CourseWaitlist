Feature: Course registration
  Learners can register for courses, join a waitlist, and drop a course.

  Background:
    Given the registration system starts empty

  Scenario: Enroll when seats are available
    Given the following course is available:
      | course      | capacity | prerequisites |
      | Java Basics | 2        | none          |
    And the following learners are registered:
      | learner | completed prerequisites |
      | Ava     | none                    |
    When "Ava" enrolls in "Java Basics"
    Then "Ava" should be enrolled in "Java Basics"
    And "Java Basics" should have 1 available seat

  Scenario: Join the waitlist when the course is full
    Given the following course is available:
      | course      | capacity | prerequisites |
      | Java Basics | 1        | none          |
    And the following learners are registered:
      | learner | completed prerequisites |
      | Ava     | none                    |
      | Ben     | none                    |
    When "Ava" enrolls in "Java Basics"
    And "Ben" enrolls in "Java Basics"
    Then "Ava" should be enrolled in "Java Basics"
    And "Ben" should be on the waitlist for "Java Basics"
    And "Java Basics" should have 0 available seats

  Scenario: Prevent duplicate enrollment
    Given the following course is available:
      | course      | capacity | prerequisites |
      | Java Basics | 2        | none          |
    And the following learners are registered:
      | learner | completed prerequisites |
      | Ava     | none                    |
    When "Ava" enrolls in "Java Basics"
    And "Ava" requests enrollment in "Java Basics" again
    Then the first enrollment request should succeed
    And the second request should be reported as a duplicate
    And "Ava" should be enrolled in "Java Basics" only once

  Scenario: Drop an enrolled learner
    Given the following course is available:
      | course      | capacity | prerequisites |
      | Java Basics | 1        | none          |
    And the following learners are registered:
      | learner | completed prerequisites |
      | Ava     | none                    |
    When "Ava" enrolls in "Java Basics"
    And "Ava" drops "Java Basics"
    Then the drop should succeed
    And "Ava" should no longer be enrolled in "Java Basics"
    And "Java Basics" should have 1 available seat

  Scenario: Promote the first eligible learner from the waitlist
    Given the following course is available:
      | course        | capacity | prerequisites |
      | Advanced Java | 1        | Java Basics   |
    And the following learners are registered:
      | learner | completed prerequisites |
      | Ava     | Java Basics             |
      | Ben     | Java Basics             |
      | Cleo    | Java Basics             |
    When "Ava" enrolls in "Advanced Java"
    And "Ben" enrolls in "Advanced Java"
    And "Cleo" enrolls in "Advanced Java"
    And "Ben" no longer meets the prerequisites for "Advanced Java"
    And "Ava" drops "Advanced Java"
    Then "Cleo" should be promoted to "Advanced Java"
    And "Ben" should remain on the waitlist for "Advanced Java"

  Scenario: Reject enrollment when prerequisites are not met
    Given the following course is available:
      | course        | capacity | prerequisites |
      | Advanced Java | 1        | Java Basics   |
    And the following learners are registered:
      | learner | completed prerequisites |
      | Ben     | none                    |
    When "Ben" tries to enroll in "Advanced Java"
    Then the request should be rejected because prerequisites are missing
    And "Ben" should not be enrolled or waitlisted for "Advanced Java"

  Scenario: Reject a drop request with a blank learner ID
    Given the following course is available:
      | course      | capacity | prerequisites |
      | Java Basics | 1        | none          |
    And the following learners are registered:
      | learner | completed prerequisites |
      | Ava     | none                    |
    When "Ava" enrolls in "Java Basics"
    And a learner with a blank ID requests to drop "Java Basics"
    Then the drop request should be reported as invalid
    And "Ava" should remain enrolled in "Java Basics"

  Scenario: Reject a repeated drop request
    Given the following course is available:
      | course      | capacity | prerequisites |
      | Java Basics | 1        | none          |
    And the following learners are registered:
      | learner | completed prerequisites |
      | Ava     | none                    |
    When "Ava" enrolls in "Java Basics"
    And "Ava" drops "Java Basics"
    And "Ava" tries to drop "Java Basics" again
    Then the first drop should succeed
    And the second drop should be rejected because "Ava" is not enrolled
