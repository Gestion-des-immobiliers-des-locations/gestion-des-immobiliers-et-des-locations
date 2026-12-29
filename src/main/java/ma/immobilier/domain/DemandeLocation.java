package ma.immobilier.domain;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity @Table(name="demandes_location")
public class DemandeLocation {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @ManyToOne(optional=false) @JoinColumn(name="bien_id") private Bien bien;
  @ManyToOne(optional=false) @JoinColumn(name="locataire_id") private Utilisateur locataire;
  @Column(name="date_demande",nullable=false) private LocalDateTime dateDemande;
  @Column(nullable=false) private String statut;
  @Column(name="date_debut") private java.time.LocalDate dateDebut;
  @Column(name="montant_simule") private java.math.BigDecimal montantSimule;
  public java.time.LocalDate getDateDebut(){return dateDebut;}
  public java.math.BigDecimal getMontantSimule(){return montantSimule;}
  public java.time.LocalDate getDateEnvoi(){return dateDemande.toLocalDate();}
  public Long getId(){return id;} public Bien getBien(){return bien;} public Utilisateur getLocataire(){return locataire;} public String getStatut(){return statut;}
  public static DemandeLocation creer(Bien bien, Utilisateur locataire, java.time.LocalDate debut,java.time.LocalDate fin){ DemandeLocation d=new DemandeLocation();d.dateDebut=debut;d.dateFin=fin;d.montantSimule=prix(bien,debut,fin);d.bien=bien;d.locataire=locataire;d.dateDemande=LocalDateTime.now();d.statut="EN_ATTENTE";return d; }
  public void accepter(){statut="ACCEPTEE";} public void refuser(String motif){if(motif==null||motif.isBlank()||motif.length()>255)throw new IllegalArgumentException();motifRefus=motif.trim();statut="REFUSEE";}
  @Column(name="date_fin") private java.time.LocalDate dateFin;
  @Column(name="motif_refus") private String motifRefus;
  public String getMotifRefus(){return motifRefus;}
  public java.time.LocalDate getDateFin(){return dateFin;}
  public void annuler(){statut="ANNULEE";}
  public static java.math.BigDecimal prix(Bien b,java.time.LocalDate debut,java.time.LocalDate fin){
    if(fin==null)return b.getLoyerMensuel();
    if(!fin.isAfter(debut)||fin.getYear()>9999)throw new IllegalArgumentException();
    long mois=java.time.temporal.ChronoUnit.MONTHS.between(debut.withDayOfMonth(1),fin.withDayOfMonth(1));
    if(debut.plusMonths(mois).isAfter(fin))mois--;
    var borne=debut.plusMonths(mois);
    long jours=fin.toEpochDay()-borne.toEpochDay();
    long periode=debut.plusMonths(mois+1).toEpochDay()-borne.toEpochDay();
    return b.getLoyerMensuel().multiply(java.math.BigDecimal.valueOf(mois*periode+jours))
      .divide(java.math.BigDecimal.valueOf(periode),2,java.math.RoundingMode.HALF_UP);
  }
}
