package fr.logecampus.recherche.infrastructure;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

/**
 * Événement déjà traité (idempotence des consommateurs) ou bailleur suspendu (RG-16),
 * selon l'index ; recherche-service n'a pas d'autre base que Elasticsearch.
 */
@Document(indexName = "marqueurs")
public class MarqueurDocument {

    @Id
    private String id;
    @Field(type = FieldType.Keyword)
    private String nature;
    @Field(type = FieldType.Date)
    private Instant le;

    public MarqueurDocument() {
    }

    public MarqueurDocument(String id, String nature, Instant le) {
        this.id = id;
        this.nature = nature;
        this.le = le;
    }

    public String getId() { return id; }
    public void setId(String v) { id = v; }
    public String getNature() { return nature; }
    public void setNature(String v) { nature = v; }
    public Instant getLe() { return le; }
    public void setLe(Instant v) { le = v; }
}
