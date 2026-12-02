package cm.voyagecam.agence.infrastructure.web.dto;
import cm.voyagecam.agence.domain.model.*;
import java.util.UUID;

public record TarifCalculeResponse(UUID ligneId, ClasseBus classe, CategoriePassager categorie, int montant) {}
