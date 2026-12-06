package com.example.etatCivilPlus.paiement.infrastructure.adapter.out.feign;

import com.example.etatCivilPlus.clients.ActeClient;
import com.example.etatCivilPlus.clients.InterserviceCalls;
import com.example.etatCivilPlus.paiement.application.port.out.ActLookup;
import org.springframework.stereotype.Component;

@Component
public class ActLookupAdapter implements ActLookup {
    private final ActeClient acteClient;

    public ActLookupAdapter(ActeClient acteClient) {
        this.acteClient = acteClient;
    }

    @Override
    public ActView findById(String acteId) {
        ActeClient.ActeView view = InterserviceCalls.call("acte-service", () -> acteClient.getById(acteId));
        return new ActView(view.id(), view.citoyenId(), view.numeroNational(), view.immuable(),
                view.statutValidite(), view.numero(), view.type(), view.date());
    }
}
