package cm.santeconnect.facturation.domain;

import java.math.BigDecimal;

public record RepartitionMutuelle(BigDecimal partMutuelle, BigDecimal partPatient) {}
