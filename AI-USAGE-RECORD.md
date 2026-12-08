# AI USE RECORD
Tools: Github co-pilot CLI and Chat, IntelliJ IDE

---

## Entry 1:

Understanding the task.
I pasted below prompt in github co-pilot CLI and asked it to undertand and explain the requirements, suggest test scenarios and state assumptions and gaps

####Prompt used:
> I have an assessment to build a small course registration feature.
I am familiar with Java and BDD testing but I am new to backend services.
I want to use Java, Maven, Cucumber and TestNG.
The application should support:
> 1. Enrolling learners in a course.
2. Adding learners to a waitlist when the course is full.
3. Dropping an enrolled learner.
4. Promoting the earliest eligible learner from the waitlist.
5. Preventing duplicate enrollment.
   Please first explain the assessment requirements in simple terms.
   Also identify the test scenarios I should cover.
   State the prerequisite and waitlist assumptions, including what happens when an ineligible learner reaches the front of the queue
   Do not create any files or write code yet. I want to understand the requirements first.

####AI response (summary):
> It explained requirements in simple terms, suggested assumptions, list of scenarios to cover.

####Decision:
> Partially Accepted, It did not consider gaps and ambiguities for test scenarios as it was not provided with full document.

####Verification:
> Checked with full pdf document provided.

## Entry 2:
Creates a plan for our framework using given Acceptance Criteria given.
####Prompt used:
> I want to create this project using Java, Maven, Cucumber and TestNG.
I am a beginner in backend service development.
Please prepare a simple step-by-step implementation plan.
I want to:
1. Create a basic Java Maven project.
2. Create a simple course registration service.
3. Store course and learner information in memory using Java collections.
4. Write BDD scenarios using Cucumber.
5. Connect the scenarios to Java step definitions.
6. Execute the tests using TestNG.
   Please explain what files we need and their purpose.
   Do not write code yet. Keep the project simple and avoid unnecessary frameworks.

####AI response (summary):
It gave choices:
> To create new project or modify existing project. - I went with new Project
Go with the specified rules or different rules- I went with different rules and gave Acceptance criteria provided in PDF
What promotion should do with an ineligible learner at the waitlist front, and how the service should report invalid/duplicate operations. How should operations report outcomes?  How result should be displayed.

####Decision:
> - EDITED
- PARTIALLY ACCEPTED- It was ambigous and I provided specific solution to it's question example: What about  Ineligible learner at waitlist? - Solution provided- skip them so they can be considered again for future when eligible.
- Accepted plan created by copilot.

####Verification:
> Checked with full pdf document provided and Google for standard practice on how result can be displayed.

## Entry 3:
Create the Maven project
####Prompt used:
> Please create a basic Maven project for my course registration assessment.
Use:
- Java 17
- Maven
- Cucumber
- TestNG
  I want to use Cucumber with TestNG for BDD automation.
  Please create the required folder structure and pom.xml.
  Do not add Selenium, database connections or unnecessary dependencies.
  Explain each dependency in simple terms.
  After creating the files, show me the project structure.

####AI response (summary):
> GitHub Copilot CLI suggested the maven project structure, required dependencies and configuration for running cucumber scenarios with testNG

####Decision:
> Partially Accepted- copilot was unable to run mvn command.

####Verification:
> 1. Checked pom.xml dependencies
2. Verified the java version
3. Checked Maven- requires fix as copilot was unable to run mvn command
4. Open the project in IntelliJ IDEA.

## Entry 4:
Fixing maven issue
####Prompt used:
> Fix mvn command not running. Debug  why it couldn’t run Maven and fix the issue.

####AI response (summary):
>1.  GitHub Copilot CLI asked for approval to access Apache maven url and Fetched downloads.
2. It  Installed verified Maven and validated project.
3. Verifed path and maven worked.
4. Maven issue was fixed successfully.

####Decision:
> Partially Accepted- Allowed all the approvals for current session only for security reason.

####Verification:
> I ran 'mvn -version' on terminal and verified maven install.

## Entry 5:
Create the Java service.
The data is temporary and will be lost when the program stops. This is acceptable for the assessment's fallback option.

####Prompt used:
> - Now help me create the course registration service.
    I am new to backend services, so please keep the Java code simple.
    The service should:
    Allow learners to enroll if seats are available.
    Add eligible learners to the waitlist when the course is full.
    Allow enrolled learners to drop the course.
    Promote the earliest eligible learner when a seat becomes available.
    Prevent duplicate enrollment and duplicate waitlist entries.
    Prevent learners who do not meet prerequisites from enrolling.
    Use simple Java classes and ArrayList or other basic Java collections to store the information in memory.
    Please explain each class and method before implementing it.
    Do not use a database, Spring Boot or any frontend.

> **2nd Prompt after REJECT:**
Use LinkedHashSet to preserves exact insertion order, no duplicates and safe removal for learners and continue where you left

####AI response (summary):
> 1. Suggested usage of ArrayList for both enrolled and waitlist.
2. GitHub Copilot CLI generated the java classes and methods required to implement the course registration using java collections.
3. All Scenarios PASSED:
   mvn clean test  completed successfully: 3 TestNG tests passed, with 0 failures.

####Decision:
> **PARTIALLY ACCEPTED**
1. **REJECT: usage of ArrayList**, instead recommended **use of LinkedHashSet to preserves exact insertion order, no duplicates and safe removal.**
2. **ACCEPT:** other changes.

####Verification:
> 1. Check enrollement when deats are available.
2. Check waitlist when seats are full.
3. Check duplicate enrollment is not allowed.
4. Check course dropping.
5. Check FIFO
6. Check ineligible learners.

## Entry 6:
Create the Cucumber feature file
####Prompt used:
> Please create a Cucumber feature file named CourseRegistration.feature.
Write simple Given, When and Then scenarios for:
1. Successful enrollment when seats are available.
2. Adding a learner to the waitlist when the course is full.
3. Preventing duplicate enrollment.
4. Successfully dropping a learner.
5. Promoting the first eligible learner from the waitlist.
6. Preventing enrollment when prerequisites are not met.
7. Handling invalid drop requests.
8. Handling repeated drop requests.
   Use simple business language in the scenarios.
   Do not write Java step definitions yet.
   Please explain what each scenario verifies.

> **2nd PROMPT after REJECT: **
Feature file should use Background for repeated starting steps, datatable for repeated steps inside scenarios, then continue where you left.

####AI response (summary):
>1.  GitHub Copilot CLI Copilot suggested Gherkin scenarios using Given, When and Then steps for the main registration and waitlist operations.
2. It Improvised based on provided suggestion, added Background and used datatables.

####Decision:
> PARTIALLY ACCEPTED:
Feature file should use Background for repeated starting steps, datatable for repeated steps inside scenarios.
Accepted other suggestions and code.

####Verification:
> 1. Scenarios have been validated against the acceptance criteria.
2. Positive and negative scenarios were confirmed.
3. The anticipated outcomes for each scenario were identified.
4. Prerequisites for failed scenario and waitlisting promotion scenarios were reviewed.

## Entry 7:
Create Java step definitions
####Prompt used:
> Now create Java step definitions for the CourseRegistration.feature file.
I am using Cucumber with TestNG.
Connect each Given, When and Then step to the course registration service we created.
Please:
- Keep the code simple.
- Reuse the service methods.
- Use assertions to verify actual and expected results.
- Avoid duplicate code wherever possible.
  Explain how the feature file steps are connected to Java methods.
  Do not use Selenium.

####AI response (summary):
> GitHub Copilot CLI was able to suggest step definitions which link the Gherkin files to the service code.

####Decision:
> ACCEPTED

####Verification:
>1.  I confirmed that all Gherkin steps had associated step definitions.
2. I identified that the correct service methods were being invoked.
3. I analysed the assertions.
4. I also ensured that each scenario could be run separately.

## Entry 8:
Create the TestNG runner
####Prompt used:
> Please create a Cucumber TestNG runner class for this project.
Use AbstractTestNGCucumberTests.
Configure it to execute the CourseRegistration.feature file.
Generate a Cucumber HTML report after execution.
Please explain how TestNG executes the Cucumber scenarios.

####AI response (summary):
> GitHub Copilot CLI created a TestNG runner class which extends 'AbstractTestNGCucumberTests’ and has the correct Cucumber settings.

####Decision:
> ACCEPTED

####Verification:
>1. Check the runner settings were appropriate.
2. Check the features could be found.
3. Check HTML reporting was produced for the tests.

## Entry 9:
Reviewing Tests
####Prompt used:
> Please review the Cucumber scenarios and Java step definitions.
Check whether I have covered all the important scenarios from the assessment.
Also check:
- Course capacity should never exceed the limit.
- Duplicate enrollment should not create another record.
- Waitlist order should be maintained.
- The correct learner should be promoted.
- Ineligible learners should not be promoted.
- Invalid drops should not affect the course.
- Repeated drops should return a clear result.
  Please identify missing test scenarios and explain why they are needed.
  Do not make changes to the code yet. Show me the findings first.

####AI response (summary):
> GitHub Copilot CLI advised additional negative and boundary scenarios so as to further enhance the scenarios.

####Decision:
> ACCEPTED
Suggested Missing or Gaps in negative scenarios.

####Verification:
> Scenarios were cross-referenced with the assignment.

## Entry 10:
Create the design specification

####Prompt used:
> Please create a simple design specification for my course registration project.
Include:
1. What the service does.
2. The Java classes used.
3. How enrollment works.
4. How dropping works.
5. How waitlist promotion works.
6. How course capacity is maintained.
7. How duplicate requests are handled.
8. What assumptions I made.
9. Limitations of the implementation.
   Use simple language suitable for someone who is new to backend development.
   Make sure the document describes the actual code I implemented. Do not include features that are not present.

####AI response (summary):
> GitHub Copilot CLI suggested a structured design document covering the application architecture, business rules, workflows and limitations.

####Decision:
> ACCEPTED

####Verification:
> 1. Checked that all business rules were accurately documented.
2. Verified that assumptions and limitations were clearly mentioned.

## Entry 11:
Create README.md file

####Prompt used:
> Please create a README.md file explaining how to run my course registration project.
Include:
- Required software.
- Java and Maven versions.
- Steps to setup GitHub Copilot CLI
- Commands and used interactive manual approval used in project such as /ide, /resume etc.
- Project structure.
- How to execute the tests.
- Where to find the test report.
- Known limitations.
  Keep the instructions simple enough for another person to follow.

####AI response (summary):
> GitHub Copilot CLI suggested a README structure with application details, setup instructions, execution commands and limitations.

####Decision:
> ACCEPTED

####Verification:
> Checked that the project overview matched the implemented functionality.

## Entry 12:
Debug and Resolving GIT issue

####Prompt used:
> I ran mvn clean test, git status and git diff and encountered an error.
Please analyse the error and explain its cause in simple terms.
Suggest the required fix.

####AI response (summary):
> GitHub Copilot CLI suggested to add project to .git directory

####Decision:
> ACCEPTED

####Verification:
> Checked project was in local or git.

## Entry 13: Configuring Git for the Project

#### Prompt used:
> 1. Help me configure Git for my existing Java Maven project.
2. Check whether Git is initialised, create a suitable `.gitignore` file and explain how to stage and commit the project.
3.  Explain how to configure my Git username and email.
4.  Guide me through creating an initial commit.
5. Guide me through creating a new **public GitHub repository** named `CourseWaitlist`.
6. Connect my local project to the GitHub repository.
7. Push the project to GitHub.
8. Verify that the repository is public and that the uploaded files are visible.

#### AI response (summary):
> GitHub Copilot CLI suggested initialising Git in the project directory and creating a `.gitignore` file to exclude unnecessary files such as the Maven `target` folder and IntelliJ-generated files and Configured it to github.

#### Decision:
> ACCEPTED

#### Reason:
> The suggested configuration was suitable for a Java Maven project and helped keep unnecessary generated files out of the repository.

#### Verification:
> Checked the `.gitignore` file.
> Ran `git status` to review the files that would be included in the commit.
> Confirmed that important files such as source code, test files, `pom.xml` and Maven Wrapper files were not excluded.
> Confirmed Project files were pushed to Git.