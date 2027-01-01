package com.ttgameassistant.identity.probe;

import org.junit.jupiter.api.Test;

class FactoryProbeTest {

    @Test
    void probeFactory() throws Exception {
        Class<?> factory = Class.forName("org.testcontainers.DockerClientFactory");

        // List all static methods to find the right entry points.
        for (java.lang.reflect.Method m : factory.getDeclaredMethods()) {
            System.out.println("PROBE method: " + m);
        }

        // Try client() and see what it returns.
        try {
            Object client = factory.getMethod("client").invoke(null);
            System.out.println("PROBE client() = " + client);
            if (client != null) {
                System.out.println("PROBE client class = " + client.getClass());
            }
        } catch (Exception e) {
            System.out.println("PROBE client() threw: " + e);
        }

        // Try the docker client provider strategy path directly.
        try {
            Class<?> strategyCls = Class.forName("org.testcontainers.dockerclient.DockerClientProviderStrategy");
            java.util.List<?> strategies = (java.util.List<?>) strategyCls
                    .getDeclaredMethod("getFirstValidStrategy", java.util.List.class)
                    .invoke(null, new java.util.ArrayList<>());
            System.out.println("PROBE getFirstValidStrategy(empty) = " + strategies);
        } catch (Exception e) {
            System.out.println("PROBE getFirstValidStrategy threw: " + e);
        }
    }
}