package com.ttgameassistant.identity.probe;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.Properties;

class DockerEnvProbeTest {

    @Test
    void probe() {
        System.out.println("PROBE DOCKER_HOST env = " + System.getenv("DOCKER_HOST"));
        System.out.println("PROBE docker.host prop = " + System.getProperty("docker.host"));
        System.out.println("PROBE DOCKER_HOST prop = " + System.getProperty("DOCKER_HOST"));
        System.out.println("PROBE TESTCONTAINERS_DOCKER_CLIENT_STRATEGY = " + System.getenv("TESTCONTAINERS_DOCKER_CLIENT_STRATEGY"));

        // What does Testcontainers actually resolve?
        try {
            Class<?> cfg = Class.forName("org.testcontainers.utility.TestcontainersConfiguration");
            Object instance = cfg.getMethod("getInstance").invoke(null);
            System.out.println("PROBE resolved docker host via TC config = " +
                    cfg.getMethod("getEnvVarOrUserProperty", String.class, String.class)
                            .invoke(instance, "docker.host", null));
            System.out.println("PROBE resolved strategy class name = " +
                    cfg.getMethod("getDockerClientStrategyClassName").invoke(instance));
        } catch (Exception e) {
            System.out.println("PROBE could not read TC config: " + e);
        }

        // Check what URI Testcontainers builds for the npipe strategy
        try {
            Class<?> npipe = Class.forName("org.testcontainers.dockerclient.NpipeSocketClientProviderStrategy");
            Object strategy = npipe.getDeclaredConstructor().newInstance();
            Object transport = npipe.getMethod("getTransportConfig").invoke(strategy);
            System.out.println("PROBE npipe transport config = " + transport);
        } catch (Exception e) {
            System.out.println("PROBE npipe strategy error: " + e);
        }
    }
}