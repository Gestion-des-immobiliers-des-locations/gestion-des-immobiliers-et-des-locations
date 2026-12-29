package ma.immobilier.ejb;
@jakarta.ejb.Local
public interface Paiements {
  void enregistrer(Long locationId,java.math.BigDecimal montant,String mode,String reference);
}
