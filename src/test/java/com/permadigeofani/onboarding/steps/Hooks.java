package com.permadigeofani.onboarding.steps;

import com.permadigeofani.onboarding.server.DemoServer;
import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;
import io.restassured.RestAssured;

import java.io.IOException;

public class Hooks {
    private static DemoServer server;

    @BeforeAll
    public static void startServer() throws IOException {
        server = new DemoServer(Boolean.getBoolean("bug"));
        RestAssured.baseURI = server.start();
    }

    @AfterAll
    public static void stopServer() {
        if (server != null) {
            server.stop();
        }
    }
}
