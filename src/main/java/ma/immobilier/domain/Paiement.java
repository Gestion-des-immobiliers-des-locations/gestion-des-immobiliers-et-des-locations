package ma.immobilier.domain;

import java.math.BigDecimal; import java.time.LocalDate;
import jakarta.persistence.*;

@Entity @Table(name="paiements")
public class Paiement {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @ManyToOne(optional=false) @JoinColumn(name="location_id") private Location location;
  @Column(nullable=false) private BigDecimal montant;
  @Column(name="date_paiement", nullable=false) private LocalDate datePaiement;
  @Column(nullable=false) private String mode;
  @Column(name="reference_paiement", nullable=false, unique=true) private String referencePaiement;
  public static Paiement of(Location l, BigDecimal montant, String mode, String reference){ Paiement p=new Paiement();p.location=l;p.montant=montant;p.datePaiement=LocalDate.now();p.mode=mode;p.referencePaiement=reference;return p; }
  public Location getLocation(){return location;} public BigDecimal getMontant(){return montant;} public LocalDate getDatePaiement(){return datePaiement;} public String getMode(){return mode;}
}
