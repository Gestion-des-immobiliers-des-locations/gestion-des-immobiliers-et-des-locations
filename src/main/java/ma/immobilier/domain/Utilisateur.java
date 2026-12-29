package ma.immobilier.domain;

import jakarta.persistence.*;

@Entity @Table(name = "utilisateurs")
public class Utilisateur {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable=false, unique=true) private String login;
  @Column(name="mot_de_passe", nullable=false) private String motDePasse;
  @Column(name="nom_complet", nullable=false) private String nomComplet;
  @Column(nullable=false, unique=true) private String email;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private Role role;
  public static Utilisateur client(String nom,String login,String email,String hash){
    Utilisateur u=new Utilisateur();
    u.nomComplet=nom; u.login=login; u.email=email;
    u.motDePasse=hash; u.role=Role.CLIENT;
    return u;
  }
  public Long getId(){ return id; } public String getLogin(){ return login; } public String getMotDePasse(){ return motDePasse; }
  public String getNomComplet(){ return nomComplet; } public Role getRole(){ return role; }
  private boolean actif=true;
  public boolean isActif(){return actif;}
  public void setActif(boolean valeur){actif=valeur;}
  public String getEmail(){return email;}
  public void modifier(String nom,String mail,String hash){
    nomComplet=nom;email=mail;if(hash!=null)motDePasse=hash;
  }
}
