package org.pdv.smt.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class AdobeAirService {

  private static final String ADOBE_AIR_SHA256 = "6718308E10A45176155D0ECC8458BD3606308925B91F26A7D08C148CF52C9DB3";

  private final IntegrityService integrityService = new IntegrityService();

  public boolean isAdobeAirInstalled() {

    String programFilesX86 = System.getenv("ProgramFiles(x86)");

    String programFiles = System.getenv("ProgramFiles");

    return validarRuntime(programFilesX86) || validarRuntime(programFiles);
  }

  private boolean validarRuntime(String programFiles) {

    if (programFiles == null || programFiles.isBlank()) {
      return false;
    }

    Path runtime = Path.of(programFiles, "Common Files", "Adobe AIR", "Versions", "1.0");

    Path installer = runtime.resolve("Adobe AIR Application Installer.exe");

    Path biblioteca = runtime.resolve("Adobe AIR.dll");

    return Files.isDirectory(runtime) && Files.isRegularFile(installer) && Files.isRegularFile(biblioteca);
  }

  public Path extrairInstalador() throws IOException {

    String recurso = "/installers/windows/AdobeAIRInstaller.exe";

    try (InputStream input = AdobeAirService.class.getResourceAsStream(recurso)) {

      if (input == null) {
        throw new IOException("Instalador do Adobe AIR não encontrado no projeto.");
      }

      Path pasta = Files.createTempDirectory("smt-adobe-air");

      Path instalador = pasta.resolve("AdobeAIRInstaller.exe");

      Files.copy(input, instalador, StandardCopyOption.REPLACE_EXISTING);

      return instalador;
    }
  }

  public void garantirAdobeAirInstalado(InstallerService installerService) throws IOException, InterruptedException {

    if (isAdobeAirInstalled()) {
      System.out.println("[INFO] Adobe AIR ja instalado.");
      return;
    }

    System.out.println("[INFO] Adobe AIR nao encontrado.");

    Path instalador = extrairInstalador();

    // Validar integridade antes da execucao
    integrityService.validarSha256(instalador, ADOBE_AIR_SHA256);

    installerService.installerAdobeAir(instalador);

    if (!isAdobeAirInstalled()) {
      throw new IOException("Nao foi possivel validar a instalacao do Adobe AIR.");
    }

    System.out.println("[SUCCESS] Adobe AIR instalado.");
  }
}
