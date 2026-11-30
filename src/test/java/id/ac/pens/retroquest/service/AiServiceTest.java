package id.ac.pens.retroquest.service;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class AiServiceTest {
  @Test
  void ollamaUsesNativeJsonSchemaAndReadsLocalResponse() throws Exception {
    var request = new AtomicReference<com.fasterxml.jackson.databind.JsonNode>();
    var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/api/chat",
        exchange -> {
          request.set(AiService.JSON.readTree(exchange.getRequestBody()));
          byte[] body =
              AiService.JSON.writeValueAsBytes(
                  java.util.Map.of(
                      "done",
                      true,
                      "message",
                      java.util.Map.of(
                          "content",
                          "{\"score\":85,\"feedback\":\"Enkapsulasi sesuai rubrik.\"}")));
          exchange.sendResponseHeaders(200, body.length);
          exchange.getResponseBody().write(body);
          exchange.close();
        });
    server.start();
    try {
      var ai =
          new AiService(
              "ollama",
              "http://127.0.0.1:" + server.getAddress().getPort() + "/api/chat",
              "test-model",
              "");
      assertEquals(85, ai.evaluate("class A {}", "Gunakan private", "{}").score());
      assertFalse(request.get().path("stream").asBoolean(true));
      assertEquals("object", request.get().path("format").path("type").asText());
      assertTrue(request.get().path("format").path("properties").has("score"));
      assertEquals("test-model", request.get().path("model").asText());
    } finally {
      server.stop(0);
    }
  }

  @Test
  void openAiCompatibleResponseStillWorks() throws Exception {
    var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/chat",
        exchange -> {
          var request = AiService.JSON.readTree(exchange.getRequestBody());
          assertEquals("json_object", request.path("response_format").path("type").asText());
          assertEquals("Bearer test-key", exchange.getRequestHeaders().getFirst("Authorization"));
          byte[] body =
              AiService.JSON.writeValueAsBytes(
                  java.util.Map.of(
                      "choices",
                      java.util.List.of(
                          java.util.Map.of(
                              "message",
                              java.util.Map.of(
                                  "content",
                                  "{\"score\":70,\"feedback\":\"Perbaiki dokumentasi.\"}")))));
          exchange.sendResponseHeaders(200, body.length);
          exchange.getResponseBody().write(body);
          exchange.close();
        });
    server.start();
    try {
      var ai =
          new AiService(
              "openai",
              "http://127.0.0.1:" + server.getAddress().getPort() + "/chat",
              "existing-model",
              "test-key");
      assertEquals(70, ai.evaluate("class A {}", "Tugas", "{}").score());
    } finally {
      server.stop(0);
    }
  }

  @Test
  void rejectsUnknownProviderAndNonLocalPlainHttp() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new AiService("other", "https://example.com", "model", ""));
    assertThrows(
        IllegalArgumentException.class,
        () -> new AiService("ollama", "http://example.com/api/chat", "model", ""));
  }

  @Test
  void rejectsTruncatedModelAnswer() throws Exception {
    var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/api/chat",
        exchange -> {
          byte[] body =
              AiService.JSON.writeValueAsBytes(
                  java.util.Map.of(
                      "done",
                      true,
                      "done_reason",
                      "length",
                      "message",
                      java.util.Map.of("content", "{\"score\":80}")));
          exchange.sendResponseHeaders(200, body.length);
          exchange.getResponseBody().write(body);
          exchange.close();
        });
    server.start();
    try {
      var ai =
          new AiService(
              "ollama",
              "http://127.0.0.1:" + server.getAddress().getPort() + "/api/chat",
              "test-model",
              "");
      var error =
          assertThrows(
              IllegalArgumentException.class, () -> ai.evaluate("class A {}", "Tugas", "{}"));
      assertTrue(error.getMessage().contains("terpotong"));
    } finally {
      server.stop(0);
    }
  }

  @Test
  void connectionCheckRequiresTheConfiguredModel() throws Exception {
    var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/api/tags",
        exchange -> {
          byte[] body =
              AiService.JSON.writeValueAsBytes(
                  java.util.Map.of(
                      "models", java.util.List.of(java.util.Map.of("name", "installed-model"))));
          exchange.sendResponseHeaders(200, body.length);
          exchange.getResponseBody().write(body);
          exchange.close();
        });
    server.start();
    try {
      String endpoint = "http://127.0.0.1:" + server.getAddress().getPort() + "/api/chat";
      assertTrue(
          new AiService("ollama", endpoint, "installed-model", "")
              .checkConnection()
              .contains("siap"));
      assertThrows(
          IllegalStateException.class,
          () -> new AiService("ollama", endpoint, "missing-model", "").checkConnection());
    } finally {
      server.stop(0);
    }
  }
}
