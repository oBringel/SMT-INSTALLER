package org.pdv.smt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.pdv.smt.installer.model.Manifest;

import java.io.IOException;
import java.io.InputStream;

public class ManifestService {
    private final ObjectMapper mapper = new ObjectMapper();

    public Manifest carregarManifesto() throws IOException {

        try{
            InputStream input = getClass().getResourceAsStream("/manifest.json");

            if (input == null){
                throw new IOException("Manifesto não encontrado");
            }

            return mapper.readValue(input, Manifest.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
