package org.pdv.smt.service;

import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class InstallerService {

    public void installerAdobeAir() throws IOException {
        ProcessBuilder processBuilder = new ProcessBuilder(
                "C:\\SMT\\AdobeAIRInstaller.exe"
        );
        processBuilder.start();
    }
    public void instalarModulo(Path arquivo) throws IOException{
        if (!Files.isRegularFile(arquivo)){
            throw new IOException("Arquivo não encontrado");
        }

        if (!Desktop.isDesktopSupported()) {
            throw new IOException("Desktop não suportado");
        }

        Desktop desktop = Desktop.getDesktop();

        if (!desktop.isSupported(Desktop.Action.OPEN)){
            throw new IOException("Abertura não suportada");
        }

        desktop.open(arquivo.toFile());
    }
}
