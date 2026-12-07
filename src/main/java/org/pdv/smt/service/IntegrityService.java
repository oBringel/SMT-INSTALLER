package org.pdv.smt.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class IntegrityService {

  public String calcularSha256(Path arquivo) throws IOException {

    if (!Files.isRegularFile(arquivo)) {
      throw new IOException("Arquivo nao encontrado.");
    }

    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");

      try (InputStream input = Files.newInputStream(arquivo)) {

        byte[] buffer = new byte[8192];
        int bytesLidos;

        while ((bytesLidos = input.read(buffer)) != -1) {
          digest.update(buffer, 0, bytesLidos);
        }
      }

      return HexFormat.of().formatHex(digest.digest());

    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("Algoritmo SHA-256 indisponivel.", e);
    }
  }

  public void validarSha256(Path arquivo, String hashEsperado) throws IOException {

    String hashCalculado = calcularSha256(arquivo);

    if (!hashCalculado.equalsIgnoreCase(hashEsperado)) {
      throw new IOException("Falha de integridade: SHA-256 divergente.");
    }

    System.out.println("[SUCCESS] Integridade validada.");
  }
}
