package com.permadigeofani.onboarding;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = "com.permadigeofani.onboarding.steps",
        plugin = {"pretty", "html:target/cucumber-report.html", "json:target/cucumber.json"})
public class RunCucumberTest extends AbstractTestNGCucumberTests {
}
