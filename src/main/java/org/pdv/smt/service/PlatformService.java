package org.pdv.smt.service;

import org.pdv.smt.installer.model.Architecture;
import org.pdv.smt.installer.model.OperatingSystem;

import java.util.Locale;

public class PlatformService {

    public OperatingSystem detectarSistema (){
        String os = System.getProperty("os.name", "")
                .toLowerCase(Locale.ROOT);

        if (os.startsWith("windows")) {
            return OperatingSystem.WINDOWS;
        }

        if (os.contains("linux")) {
            return OperatingSystem.LINUX;
        }

        if (os.contains("mac") || os.contains("darwin")) {
            return OperatingSystem.MACOS;
        }

        return OperatingSystem.UNKNOWN;
    }

    public Architecture detectarArquitetura(){
        String arch = System.getProperty("os.arch", "")
                .toLowerCase(Locale.ROOT);

        return switch (arch) {

            case "amd64", "x86_64" -> Architecture.X64;

            case "x86", "i386", "i486", "i586", "i686"
                    -> Architecture.X86;

            case "aarch64", "arm64" -> Architecture.ARM64;

            case "arm", "armv7", "armv7l"
                    -> Architecture.ARM32;

            default -> Architecture.UNKNOWN;

        };
    }

}
