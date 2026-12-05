package org.pdv.smt.service;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class DownloadService {
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    public Path download(String url, String nomeArquivo)
            throws IOException, InterruptedIOException, InterruptedException {
        Path pasta = Files.createTempDirectory("smt-installer");
        Path destino = pasta.resolve(nomeArquivo);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofMinutes(5))
                .GET()
                .build();

        HttpResponse<Path> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofFile(destino)
        );

        if (response.statusCode() != 200){
            Files.deleteIfExists(destino);

            throw new IOException(
              "Erro no download: " + response.statusCode()
            );
        }
        return destino;
    }
}
