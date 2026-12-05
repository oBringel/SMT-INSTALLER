package org.pdv.smt.installer.service;

import org.junit.jupiter.api.Test;
import org.pdv.smt.installer.model.Manifest;
import org.pdv.smt.service.ManifestService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ManifestServiceTest {
    @Test

    void deveCarregarManifesto() throws Exception{

        ManifestService service = new ManifestService();

        Manifest manifest = service.carregarManifesto();

        assertNotNull(manifest);

        assertNotNull(manifest.baseUrl());

        assertEquals(4, manifest.modules().size());
    }
}
