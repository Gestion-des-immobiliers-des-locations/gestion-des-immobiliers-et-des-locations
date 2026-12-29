package ma.immobilier.ejb;
@jakarta.ejb.Local
public interface Journal {
  void journaliser(String action,String details);
}
