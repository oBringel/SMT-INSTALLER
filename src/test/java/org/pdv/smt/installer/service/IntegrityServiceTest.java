package org.pdv.smt.installer.service;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.pdv.smt.service.IntegrityService;

class IntegrityServiceTest {

  @TempDir Path pastaTemporaria;

  private final IntegrityService integrityService = new IntegrityService();

  private static final String HASH_ESPERADO = "ba7816bf8f01cfea414140de5dae2223" + "b00361a396177a9cb410ff61f20015ad";

  @Test
  void deveCalcularSha256Corretamente() throws IOException {

    Path arquivo = pastaTemporaria.resolve("teste.txt");

    Files.writeString(arquivo, "abc");

    String resultado = integrityService.calcularSha256(arquivo);

    assertEquals(HASH_ESPERADO, resultado);
  }

  @Test
  void deveAceitarArquivoIntegro() throws IOException {

    Path arquivo = pastaTemporaria.resolve("teste.txt");

    Files.writeString(arquivo, "abc");

    assertDoesNotThrow(() -> integrityService.validarSha256(arquivo, HASH_ESPERADO));
  }

  @Test
  void deveRejeitarArquivoAdulterado() throws IOException {

    Path arquivo = pastaTemporaria.resolve("teste.txt");

    Files.writeString(arquivo, "abc");

    // Simular adulteracao do arquivo
    Files.writeString(arquivo, "conteudo alterado");

    assertThrows(IOException.class, () -> integrityService.validarSha256(arquivo, HASH_ESPERADO));
  }

  @Test
  void deveRejeitarArquivoInexistente() {

    Path arquivo = pastaTemporaria.resolve("inexistente.txt");

    assertThrows(IOException.class, () -> integrityService.calcularSha256(arquivo));
  }

  @Test
  void deveAceitarHashEmMaiusculo() throws IOException {

    Path arquivo = pastaTemporaria.resolve("teste.txt");

    Files.writeString(arquivo, "abc");

    assertDoesNotThrow(() -> integrityService.validarSha256(arquivo, HASH_ESPERADO.toUpperCase()));
  }
}
