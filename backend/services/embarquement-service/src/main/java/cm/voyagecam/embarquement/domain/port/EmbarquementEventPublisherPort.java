package cm.voyagecam.embarquement.domain.port;
import cm.voyagecam.embarquement.domain.model.EmbarquementPassager;

public interface EmbarquementEventPublisherPort {
    void publierPassagerEmbarque(EmbarquementPassager passager);
}
