# Course Registration Design

## 1. What the service does

The course registration service keeps course and learner information in memory. It lets a learner enroll in a course, join its waitlist if the course is full, and drop an enrollment. When a learner drops, the service checks the waitlist and may promote someone to the open seat.

The project is a Java service with Cucumber and TestNG tests. It does not expose a web API.

## 2. Java classes

| Class | Purpose |
|---|---|
| `Course` | Stores a course ID, its seat capacity, prerequisite course IDs, enrolled learners, and waitlist. It checks whether seats are available and whether a learner has completed the prerequisites. |
| `Learner` | Stores a learner ID and the IDs of courses they have completed. |
| `CourseRegistrationService` | Stores courses and learners and implements adding, enrolling, dropping, waitlisting, and promotion. |
| `RegistrationStatus` | Names the outcomes of service operations, such as `ENROLLED`, `WAITLISTED`, `DUPLICATE`, `INELIGIBLE`, `DROPPED`, and `NOT_ENROLLED`. |

The test code consists of `CourseRegistration.feature` for business scenarios, `CourseRegistrationSteps` to connect those scenarios to the service, `CourseRegistrationCucumberTest` to run Cucumber with TestNG, and `CourseRegistrationServiceTest` for direct service tests.

## 3. How enrollment works

The service looks up the learner and course by ID. Both must already have been added to the service. It then:

1. Rejects blank IDs as `INVALID_REQUEST` and unknown IDs as `NOT_FOUND`.
2. Returns `DUPLICATE` if the learner is already enrolled or waiting for that course.
3. Returns `INELIGIBLE` if the learner has not completed every prerequisite.
4. Enrolls the learner and returns `ENROLLED` if a seat is available.
5. Otherwise adds the eligible learner to the waitlist and returns `WAITLISTED`.

## 4. How dropping works

The service rejects a blank ID as `INVALID_REQUEST`, returns `NOT_FOUND` if the learner or course is unknown, and returns `NOT_ENROLLED` if the learner is not enrolled in that course.

For an enrolled learner, it removes the enrollment and checks the waitlist for a promotion. If a learner is promoted, the result is `DROPPED_AND_PROMOTED`; if no one can be promoted, the result is `DROPPED`.

## 5. How waitlist promotion works

The waitlist is an insertion-ordered `LinkedHashSet`, so learners are checked in the order they joined. The service scans the waitlist and promotes the first learner who currently meets all prerequisites. That learner is removed from the waitlist and enrolled.

An ineligible learner is skipped but remains on the waitlist in the same relative order. If nobody waiting is eligible, the seat remains open.

## 6. How course capacity is maintained

Before enrolling a learner, the service checks whether the number of enrolled learners is below the course capacity. If it is, the learner is enrolled; if not, an eligible learner is waitlisted. A drop removes an enrollment before promoting at most one learner into the open seat.

This maintains capacity for normal, sequential service calls. The service does not synchronize concurrent requests, so two simultaneous requests for the last seat are not guaranteed to be safe.

## 7. How duplicate requests are handled

Learners and courses are stored in `LinkedHashSet`s and are considered equal by ID. A learner already enrolled or already on the waitlist cannot be added to either list again; another enrollment request returns `DUPLICATE`. Adding a learner or course with an ID already registered also returns `DUPLICATE`.

After dropping a course, a learner is no longer enrolled or waitlisted for it and may request enrollment again, subject to eligibility and capacity.

## 8. Assumptions

- Course IDs and learner IDs identify records; IDs must not be blank.
- A course has a fixed capacity of at least one seat.
- Prerequisites are represented by course IDs, and a learner is eligible only after completing all prerequisites listed for the course.
- A course with no prerequisites is open to any registered learner.
- Eligible learners join the waitlist in arrival order. Ineligible registration requests are rejected rather than waitlisted.
- Waitlist eligibility is checked again when a seat opens. Ineligible learners stay in the queue and can be considered on a later promotion.
- Each Cucumber scenario starts with a fresh, empty in-memory service.

## 9. Limitations

- All information is held in memory and is lost when the process ends.
- There is no database, web service, frontend, authentication, or notification system.
- The service is not thread-safe; it does not prevent concurrent requests from racing for the same last seat.
- A learner becoming eligible does not trigger a promotion by itself. Promotion is checked when an enrolled learner drops.
- The service has no operations for changing course capacity, removing a learner from the waitlist, or cancelling an enrollment request other than dropping an enrollment.
- Course query methods return snapshots of enrolled and waitlisted learners. Querying an unknown or blank course ID throws `IllegalArgumentException`.
