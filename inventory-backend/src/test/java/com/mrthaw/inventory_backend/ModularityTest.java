package com.mrthaw.inventory_backend;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

public class ModularityTest {

    private final ApplicationModules applicationModules = ApplicationModules.of(InventoryBackendApplication.class);

    @Test
    void verifyModules() {
        applicationModules.verify();
    }
}
