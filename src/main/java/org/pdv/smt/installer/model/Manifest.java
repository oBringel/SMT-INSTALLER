package org.pdv.smt.installer.model;

import java.util.List;

public record Manifest(
    String baseUrl,
    List<Modulo> modules
) { }
