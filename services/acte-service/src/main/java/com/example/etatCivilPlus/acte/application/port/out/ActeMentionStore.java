package com.example.etatCivilPlus.acte.application.port.out;

import com.example.etatCivilPlus.acte.domain.model.ActeMention;

public interface ActeMentionStore {
    ActeMention save(ActeMention mention);
}
