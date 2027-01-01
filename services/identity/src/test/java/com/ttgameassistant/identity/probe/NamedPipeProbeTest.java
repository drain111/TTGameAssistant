package com.ttgameassistant.identity.probe;

import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;

class NamedPipeProbeTest {

    @Test
    void probeNamedPipe() throws Exception {
        // 1) Does the named pipe exist and is it openable from a plain JVM?
        Path pipe = Path.of("\\\\.\\pipe\\docker_engine");
        System.out.println("PROBE pipe exists = " + Files.exists(pipe));

        try (Socket socket = new Socket()) {
            // java.net.Socket cannot open a named pipe directly; use RandomAccessFile
            // on the pipe path instead (Windows named pipes support file semantics).
            java.io.RandomAccessFile raf = new java.io.RandomAccessFile(pipe.toFile(), "rw");
            System.out.println("PROBE RandomAccessFile opened pipe = true");
            // Write a minimal Docker ping request and read the response.
            String req = "GET /_ping HTTP/1.1\r\nHost: docker_engine\r\n\r\n";
            raf.write(req.getBytes());
            raf.seek(0);
            byte[] buf = new byte[512];
            int n = raf.read(buf);
            System.out.println("PROBE read " + n + " bytes: " + new String(buf, 0, Math.max(0, n)));
            raf.close();
        } catch (Exception e) {
            System.out.println("PROBE pipe open failed: " + e);
        }

        // 2) What does docker-java's NamedPipeSocket do? Check the class exists.
        try {
            Class<?> c = Class.forName("com.github.dockerjava.transport.NamedPipeSocket");
            System.out.println("PROBE NamedPipeSocket class = " + c);
        } catch (ClassNotFoundException e) {
            System.out.println("PROBE NamedPipeSocket NOT on classpath");
        }
    }
}