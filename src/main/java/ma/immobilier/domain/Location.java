package ma.immobilier.domain;

import java.math.BigDecimal; import java.time.LocalDate;
import jakarta.persistence.*;

@Entity @Table(name="locations")
public class Location {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @ManyToOne(optional=false) @JoinColumn(name="bien_id") private Bien bien;
  @ManyToOne(optional=false) @JoinColumn(name="locataire_id") private Utilisateur locataire;
  @Column(name="date_debut", nullable=false) private LocalDate dateDebut;
  @Column(name="date_fin") private LocalDate dateFin;
  @Column(name="loyer_mensuel", nullable=false) private BigDecimal loyerMensuel;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private StatutLocation statut;
  public Long getId(){return id;} public Bien getBien(){return bien;} public Utilisateur getLocataire(){return locataire;}
  public LocalDate getDateDebut(){return dateDebut;} public StatutLocation getStatut(){return statut;}
  public static Location active(Bien b, Utilisateur l, LocalDate debut){ Location x=new Location(); x.bien=b;x.locataire=l;x.dateDebut=debut;x.loyerMensuel=b.getLoyerMensuel();x.statut=StatutLocation.ACTIVE;return x; }
  public LocalDate getDateFin(){return dateFin;}
  public BigDecimal getLoyerMensuel(){return loyerMensuel;}
  public void setDateFin(LocalDate fin){dateFin=fin;}
  public void terminer(){
    if(statut!=StatutLocation.ACTIVE || dateDebut.isAfter(LocalDate.now())) throw new IllegalStateException();
    statut=StatutLocation.TERMINEE;
    if(dateFin==null || dateFin.isAfter(LocalDate.now()))dateFin=LocalDate.now();
  }
}
