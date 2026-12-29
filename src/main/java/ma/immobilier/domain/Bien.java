package ma.immobilier.domain;

import java.math.BigDecimal;
import jakarta.persistence.*;

@Entity @Table(name="biens")
public class Bien {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @ManyToOne(optional=false) @JoinColumn(name="proprietaire_id") private Utilisateur proprietaire;
  @Column(nullable=false, unique=true) private String reference;
  @Column(nullable=false) private String adresse; @Column(nullable=false) private String ville;
  @Column(name="type_bien", nullable=false) private String typeBien;
  @Column(nullable=false) private BigDecimal surface;
  @Column(name="loyer_mensuel", nullable=false) private BigDecimal loyerMensuel;
  @Column(nullable=false) private BigDecimal charges;
  @Column(name="image_path") private String imagePath;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private StatutBien statut;
  public Long getId(){return id;} public String getReference(){return reference;} public String getAdresse(){return adresse;} public Long getProprietaireId(){return proprietaire.getId();}
  public String getVille(){return ville;} public String getTypeBien(){return typeBien;} public BigDecimal getSurface(){return surface;}
  public BigDecimal getCharges(){return charges;} public BigDecimal getLoyerMensuel(){return loyerMensuel;} public StatutBien getStatut(){return statut;}
  public String getImagePath(){return imagePath;}
  public void setStatut(StatutBien statut){this.statut=statut;}
  public void modifier(String adresse,String ville,String type,BigDecimal surface,BigDecimal loyer,BigDecimal charges){this.adresse=adresse;this.ville=ville;this.typeBien=type;this.surface=surface;this.loyerMensuel=loyer;this.charges=charges;}
  public static Bien creerParAdmin(Utilisateur proprietaire,String reference,String adresse,String ville,String type,BigDecimal surface,BigDecimal loyer,BigDecimal charges){Bien b=new Bien();b.proprietaire=proprietaire;b.reference=reference;b.modifier(adresse,ville,type,surface,loyer,charges);b.statut=StatutBien.DISPONIBLE;return b;}
  public static Bien publier(Utilisateur proprietaire, DemandePublication d){ Bien b=new Bien();b.proprietaire=proprietaire;b.reference="PROP-"+System.currentTimeMillis();b.adresse=d.getAdresse();b.ville=d.getVille();b.typeBien=d.getTypeBien();b.surface=d.getSurface();b.loyerMensuel=d.getLoyerMensuel();b.charges=d.getCharges();b.imagePath=d.getImagePath();b.galerie=d.getGalerie();b.statut=StatutBien.DISPONIBLE;return b; }
  private String galerie;
  public void setGalerie(String photos){galerie=photos;}
  public String getGalerie(){return galerie;}
  public String[] getPhotos(){return galerie==null?(imagePath==null?new String[0]:new String[]{imagePath}):galerie.split(",");}
}
