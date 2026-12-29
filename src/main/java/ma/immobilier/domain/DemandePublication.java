package ma.immobilier.domain;

import java.math.BigDecimal; import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity @Table(name="demandes_publication")
public class DemandePublication {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @ManyToOne(optional=false) @JoinColumn(name="demandeur_id") private Utilisateur demandeur;
  @Column(name="type_bien",nullable=false) private String typeBien;
  @Column(nullable=false) private String adresse; @Column(nullable=false) private String ville;
  @Column(nullable=false) private BigDecimal surface;
  @Column(name="loyer_mensuel",nullable=false) private BigDecimal loyerMensuel;
  @Column(nullable=false) private BigDecimal charges;
  @Column(name="image_path",nullable=false) private String imagePath;
  @Column(nullable=false) private String statut;
  @Column(name="motif_refus") private String motifRefus;
  @Column(name="date_demande",nullable=false) private LocalDateTime dateDemande;
  public static DemandePublication creer(Utilisateur u,String type,String adresse,String ville,BigDecimal surface,BigDecimal loyer,BigDecimal charges,String image){ DemandePublication d=new DemandePublication();d.demandeur=u;d.typeBien=type;d.adresse=adresse;d.ville=ville;d.surface=surface;d.loyerMensuel=loyer;d.charges=charges;d.imagePath=image;d.statut="EN_ATTENTE";d.dateDemande=LocalDateTime.now();return d; }
  public Long getId(){return id;} public Utilisateur getDemandeur(){return demandeur;} public String getTypeBien(){return typeBien;} public String getAdresse(){return adresse;} public String getVille(){return ville;} public BigDecimal getSurface(){return surface;} public BigDecimal getLoyerMensuel(){return loyerMensuel;} public BigDecimal getCharges(){return charges;} public String getImagePath(){return imagePath;} public String getStatut(){return statut;} public String getMotifRefus(){return motifRefus;} public void approuver(){statut="APPROUVEE";} public void refuser(String motif){statut="REFUSEE";motifRefus=motif;}
  private String galerie;
  public void setGalerie(String photos){galerie=photos;}
  public String getGalerie(){return galerie;}
  public String[] getPhotos(){return galerie==null?(imagePath==null?new String[0]:new String[]{imagePath}):galerie.split(",");}
}
