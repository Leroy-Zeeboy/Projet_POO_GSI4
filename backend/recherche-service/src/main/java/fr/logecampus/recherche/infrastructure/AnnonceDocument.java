package fr.logecampus.recherche.infrastructure;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

/**
 * Annonce indexée, reconstruite uniquement à partir des événements annonce.* et bailleur.suspendu.
 * Pas d'adresse, pas de caution, pas de photo, pas de coordonnée du bailleur (EF-01, RG-02).
 */
@Document(indexName = "annonces")
public class AnnonceDocument {

    @Id
    private String logementId;
    @Field(type = FieldType.Keyword)
    private String bailleurId;
    @Field(type = FieldType.Text)
    private String titre;
    @Field(type = FieldType.Keyword)
    private String type;
    @Field(type = FieldType.Keyword)
    private String campus;
    @Field(type = FieldType.Integer)
    private int distanceMinutes;
    @Field(type = FieldType.Long)
    private long loyerMensuelFcfa;
    @Field(type = FieldType.Boolean)
    private boolean verifie;
    @Field(type = FieldType.Boolean)
    private boolean visiteDisponible;
    @Field(type = FieldType.Integer)
    private int placesRestantes;
    @Field(type = FieldType.Keyword)
    private List<String> equipements = List.of();
    private GeoPoint position;
    @Field(type = FieldType.Keyword)
    private String statut;
    @Field(type = FieldType.Boolean)
    private boolean bailleurSuspendu;

    public String getLogementId() { return logementId; }
    public void setLogementId(String v) { logementId = v; }
    public String getBailleurId() { return bailleurId; }
    public void setBailleurId(String v) { bailleurId = v; }
    public String getTitre() { return titre; }
    public void setTitre(String v) { titre = v; }
    public String getType() { return type; }
    public void setType(String v) { type = v; }
    public String getCampus() { return campus; }
    public void setCampus(String v) { campus = v; }
    public int getDistanceMinutes() { return distanceMinutes; }
    public void setDistanceMinutes(int v) { distanceMinutes = v; }
    public long getLoyerMensuelFcfa() { return loyerMensuelFcfa; }
    public void setLoyerMensuelFcfa(long v) { loyerMensuelFcfa = v; }
    public boolean isVerifie() { return verifie; }
    public void setVerifie(boolean v) { verifie = v; }
    public boolean isVisiteDisponible() { return visiteDisponible; }
    public void setVisiteDisponible(boolean v) { visiteDisponible = v; }
    public int getPlacesRestantes() { return placesRestantes; }
    public void setPlacesRestantes(int v) { placesRestantes = v; }
    public List<String> getEquipements() { return equipements; }
    public void setEquipements(List<String> v) { equipements = v == null ? List.of() : v; }
    public GeoPoint getPosition() { return position; }
    public void setPosition(GeoPoint v) { position = v; }
    public String getStatut() { return statut; }
    public void setStatut(String v) { statut = v; }
    public boolean isBailleurSuspendu() { return bailleurSuspendu; }
    public void setBailleurSuspendu(boolean v) { bailleurSuspendu = v; }
}
