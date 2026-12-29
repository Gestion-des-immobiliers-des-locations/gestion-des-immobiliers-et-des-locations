package ma.immobilier.ejb;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class MotsDePasse {
  private static final String ALGO="PBKDF2WithHmacSHA256";
  private static final int TOURS=600000;
  private static final SecureRandom RANDOM=new SecureRandom();

  public static String encoder(String mot){
    byte[] sel=new byte[32];
    RANDOM.nextBytes(sel);
    var b64=Base64.getEncoder();
    return ALGO+":"+TOURS+":"+b64.encodeToString(sel)+":"+b64.encodeToString(derive(mot,sel,TOURS));
  }

  public static boolean verifier(String mot,String valeur){
    if(valeur==null || mot==null) return false;
    if(!valeur.startsWith("PBKDF2")) return valeur.equals(mot);
    String[] champs=valeur.split(":",-1);
    if(champs.length!=4 || !ALGO.equals(champs[0])) return false;
    try {
      int tours=Integer.parseInt(champs[1]);
      if(tours<1 || tours>2000000) return false;
      var b64=Base64.getDecoder();
      return MessageDigest.isEqual(b64.decode(champs[3]),derive(mot,b64.decode(champs[2]),tours));
    } catch(IllegalArgumentException e){return false;}
  }

  private static byte[] derive(String mot,byte[] sel,int tours){
    PBEKeySpec spec=new PBEKeySpec(mot.toCharArray(),sel,tours,256);
    try {return SecretKeyFactory.getInstance(ALGO).generateSecret(spec).getEncoded();}
    catch(GeneralSecurityException e){throw new IllegalStateException(e);}
    finally {spec.clearPassword();}
  }
}
