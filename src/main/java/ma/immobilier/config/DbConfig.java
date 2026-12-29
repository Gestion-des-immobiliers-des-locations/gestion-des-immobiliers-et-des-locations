package ma.immobilier.config;

/** Paramètres JDBC utilisés uniquement par le serveur RMI. Ne pas versionner de secrets réels. */
public final class DbConfig {
  private DbConfig() {}
  public static final String URL = System.getenv().getOrDefault("IMMO_DB_URL", "jdbc:mysql://127.0.0.1:3306/immobilier_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
  public static final String USER = System.getenv().getOrDefault("IMMO_DB_USER", "immobilier_app");
  public static final String PASSWORD = lire();
  private static String lire(){
    String valeur=System.getenv("IMMO_DB_PASSWORD");
    if(valeur!=null)return valeur;
    try{return java.nio.file.Files.readString(java.nio.file.Path.of(System.getProperty("user.home"),".immo-db-password")).stripTrailing();}
    catch(java.io.IOException e){throw new IllegalStateException("Définir IMMO_DB_PASSWORD");}
  }
}
