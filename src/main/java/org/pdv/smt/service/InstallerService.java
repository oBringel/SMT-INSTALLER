package org.pdv.smt.service;

import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class InstallerService {

  public void installerAdobeAir(Path arquivo) throws IOException, InterruptedException {

    if (!Files.isRegularFile(arquivo)) {
      throw new IOException("Instalador do Adobe AIR não encontrado.");
    }

    ProcessBuilder processBuilder = new ProcessBuilder(arquivo.toAbsolutePath().toString());

    processBuilder.inheritIO();

    Process process = processBuilder.start();

    int exitCode = process.waitFor();

    if (exitCode != 0) {
      throw new IOException("Falha na instalação do Adobe AIR. Código: " + exitCode);
    }

    System.out.println("Processo de instalação do AIR concluído.");
  }

  public void instalarModulo(Path arquivo) throws IOException {
    if (!Files.isRegularFile(arquivo)) {
      throw new IOException("Arquivo não encontrado");
    }

    if (!Desktop.isDesktopSupported()) {
      throw new IOException("Desktop não suportado");
    }

    Desktop desktop = Desktop.getDesktop();

    if (!desktop.isSupported(Desktop.Action.OPEN)) {
      throw new IOException("Abertura não suportada");
    }

    desktop.open(arquivo.toFile());
  }
}
