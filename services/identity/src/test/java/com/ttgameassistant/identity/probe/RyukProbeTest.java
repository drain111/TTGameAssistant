package com.ttgameassistant.identity.probe;

import org.junit.jupiter.api.Test;

class RyukProbeTest {

    @Test
    void probeRyuk() throws Exception {
        // What does TestcontainersConfiguration resolve for the pieces that matter?
        Class<?> cfgCls = Class.forName("org.testcontainers.utility.TestcontainersConfiguration");
        Object cfg = cfgCls.getMethod("getInstance").invoke(null);

        System.out.println("PROBE environmentSupportsReuse = " + cfgCls.getMethod("environmentSupportsReuse").invoke(cfg));
        System.out.println("PROBE ryukTimeout = " + cfgCls.getMethod("getRyukTimeout").invoke(cfg));
        System.out.println("PROBE clientPingTimeout = " + cfgCls.getMethod("getClientPingTimeout").invoke(cfg));

        // Does the Docker client itself work? (This is what GenericContainer.start uses.)
        try {
            Class<?> factory = Class.forName("org.testcontainers.DockerClientFactory");
            Object client = factory.getMethod("client").invoke(null);
            System.out.println("PROBE DockerClientFactory.client() = " + client);
            // Try to ping via the client
            Object dockerClient = client.getClass().getMethod("getDockerClient").invoke(client);
            System.out.println("PROBE getDockerClient = " + dockerClient);
        } catch (Exception e) {
            System.out.println("PROBE DockerClientFactory failed: " + e);
            Throwable c = e;
            while (c.getCause() != null) c = c.getCause();
            System.out.println("PROBE root cause: " + c);
        }
    }
}