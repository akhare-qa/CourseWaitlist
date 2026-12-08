package com.example.courseregistration;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features/CourseRegistration.feature",
        glue = "com.example.courseregistration",
        plugin = {
                "pretty",
                "html:target/cucumber-report.html"
        },
        monochrome = true
)
public class CourseRegistrationCucumberTest extends AbstractTestNGCucumberTests {
}
