package com.example.etatCivilPlus.declaration.application.port.out;

import java.util.List;

public interface ActTypeCatalog {
    List<ActType> findByCategory(String category);

    record ActType(String code, boolean active) {}
}
