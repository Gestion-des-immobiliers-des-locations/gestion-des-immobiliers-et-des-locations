package ma.immobilier.rmi;

import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayOutputStream;
import java.net.InetSocketAddress;
import java.rmi.registry.LocateRegistry;
import java.util.Properties;

/** Client RMI autonome. WildFly ne reçoit que des nombres au format Properties. */
public final class StatistiquesClient {
  public static void main(String[] args)throws Exception{
    System.setProperty("sun.rmi.transport.tcp.responseTimeout","5000");
    HttpServer http=HttpServer.create(new InetSocketAddress("127.0.0.1",1103),8);
    http.createContext("/bilan",exchange->{
      try(exchange){
        String cle=StatistiquesRmi.jeton();
        if(cle.isBlank() || !"GET".equals(exchange.getRequestMethod()) ||
           !("Bearer "+cle).equals(exchange.getRequestHeaders().getFirst("Authorization"))){
          exchange.sendResponseHeaders(403,-1);return;
        }
        ByteArrayOutputStream resultat=new ByteArrayOutputStream();
        try{
          var registre=LocateRegistry.getRegistry("127.0.0.1",StatistiquesRmi.PORT);
          var service=(StatistiquesRmi)registre.lookup(StatistiquesRmi.NOM);
          var bilan=service.consulter(cle);
          Properties donnees=new Properties();
          bilan.indicateurs().forEach((k,v)->donnees.setProperty(k,v.toString()));
          bilan.revenus().forEach((k,v)->donnees.setProperty(k,v.toPlainString()));
          donnees.store(resultat,null);
        }catch(Exception e){
          System.err.println("Erreur RMI : "+e.getClass().getSimpleName());
          exchange.sendResponseHeaders(503,-1);return;
        }
        exchange.getResponseHeaders().set("Cache-Control","no-store");
        exchange.sendResponseHeaders(200,resultat.size());
        resultat.writeTo(exchange.getResponseBody());
      }
    });
    http.createContext("/terminer",exchange->{
      try(exchange){
        String cle=StatistiquesRmi.jeton();
        if(cle.isBlank() || !"POST".equals(exchange.getRequestMethod()) ||
           !("Bearer "+cle).equals(exchange.getRequestHeaders().getFirst("Authorization"))){
          exchange.sendResponseHeaders(403,-1);return;
        }
        int statut;
        try(var in=new java.io.DataInputStream(exchange.getRequestBody())){
          long id=in.readLong();
          String login=in.readUTF(),mot=in.readUTF();
          var service=RmiClientAgent.service();
          SessionRmi session=service.authentifier(login,mot);
          service.terminer(session.jeton(),id);
          statut=204;
        }catch(ServiceRmiException e){statut=409;}
         catch(Exception e){statut=503;}
        exchange.sendResponseHeaders(statut,-1);
      }
    });
    http.start();
    System.out.println("Client RMI prêt sur 127.0.0.1:1103");
  }
}
