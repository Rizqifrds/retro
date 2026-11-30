package id.ac.pens.retroquest.service;

import id.ac.pens.retroquest.config.AppConfig;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.Set;

/** Starts the optional local model server when a feature first needs it. */
final class OllamaRuntime {
  private OllamaRuntime() {}

  static synchronized void start(URI endpoint) throws Exception {
    if (endpoint.getPort() != 11434
        || !Set.of("localhost", "127.0.0.1", "[::1]", "::1").contains(endpoint.getHost()))
      throw new IllegalStateException("Server Ollama tidak dapat dihubungi pada " + endpoint + ".");
    var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build();
    var health =
        HttpRequest.newBuilder(endpoint.resolve("/api/tags"))
            .timeout(Duration.ofSeconds(2))
            .GET()
            .build();
    if (responds(client, health)) return;
    String executable = AppConfig.get().value("ai.command", "");
    if (executable.isBlank()) {
      String packaged = System.getProperty("jpackage.app-path");
      Path base =
          packaged == null
              ? Path.of("").toAbsolutePath()
              : Path.of(packaged).toAbsolutePath().getParent();
      Path portable = base.resolve(".tools/ollama/ollama.exe");
      executable = Files.isRegularFile(portable) ? portable.toString() : "ollama";
    }
    Path logs = AppConfig.get().dataDirectory().resolve("ai");
    Files.createDirectories(logs);
    try {
      new ProcessBuilder(executable, "serve")
          .redirectOutput(ProcessBuilder.Redirect.appendTo(logs.resolve("ollama.log").toFile()))
          .redirectErrorStream(true)
          .start();
    } catch (IOException e) {
      throw new IllegalStateException("Ollama belum terpasang. Jalankan scripts/setup-ai.ps1.", e);
    }
    for (int attempt = 0; attempt < 30; attempt++) {
      if (responds(client, health)) return;
      Thread.sleep(500);
    }
    throw new IllegalStateException("Ollama belum siap. Periksa log pada " + logs + ".");
  }

  private static boolean responds(HttpClient client, HttpRequest request)
      throws InterruptedException {
    try {
      return client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode() == 200;
    } catch (IOException e) {
      return false;
    }
  }
}
