package ma.immobilier.rmi;
import java.rmi.registry.LocateRegistry;
import java.time.LocalDate;

/** Client console réservé à un administrateur. */
public final class RmiClientAgent {
  public static LocationRmiService service()throws Exception{
    return (LocationRmiService)LocateRegistry.getRegistry("127.0.0.1",StatistiquesRmi.PORT).lookup("LocationRmiService");
  }
  public static void main(String[] args)throws Exception{
    if(args.length!=3 || System.console()==null){
      System.out.println("Console : RmiClientAgent idBien idClient AAAA-MM-JJ");return;
    }
    var distant=service();
    var session=distant.authentifier(System.console().readLine("Login admin : "),new String(System.console().readPassword("Mot de passe : ")));
    if("oui".equals(System.console().readLine("Créer une location directe sans paiement ? (oui/non) ")))
      System.out.println("Contrat "+distant.creerLocation(session.jeton(),Long.parseLong(args[0]),Long.parseLong(args[1]),LocalDate.parse(args[2])));
  }
}
