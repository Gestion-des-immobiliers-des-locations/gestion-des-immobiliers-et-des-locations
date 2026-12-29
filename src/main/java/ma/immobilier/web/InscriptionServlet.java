package ma.immobilier.web;

import java.io.IOException;
import jakarta.ejb.EJB;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.immobilier.ejb.AuthentificationService;

@WebServlet("/inscription")
public class InscriptionServlet extends HttpServlet {
  @EJB private AuthentificationService auth;

  protected void doGet(HttpServletRequest q,HttpServletResponse r) throws ServletException,IOException {
    q.getRequestDispatcher("/WEB-INF/views/inscription.jsp").forward(q,r);
  }

  protected void doPost(HttpServletRequest q,HttpServletResponse r) throws ServletException,IOException {
    q.setCharacterEncoding("UTF-8");
    String nom=champ(q,"nom"), login=champ(q,"login"), email=champ(q,"email");
    String pwd=q.getParameter("motDePasse");
    String erreur;
    if(nom.isBlank() || nom.length()>120 || !login.matches("[a-zA-Z0-9_.-]{3,50}")
        || email.length()>120 || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
      erreur="Vérifiez votre nom, votre adresse e-mail et votre identifiant.";
    else if(pwd==null || pwd.isBlank() || pwd.length()<8 || pwd.length()>128)
      erreur="Choisissez un mot de passe de 8 à 128 caractères.";
    else if(!pwd.equals(q.getParameter("confirmation")))
      erreur="Les mots de passe ne correspondent pas.";
    else try {
      if(auth.inscrire(nom,login,email,pwd)){
        r.sendRedirect(q.getContextPath()+"/connexion?inscrit=1");
        return;
      }
      erreur="Cet identifiant ou cette adresse e-mail est déjà utilisé.";
    } catch(jakarta.ejb.EJBException e){
      erreur="Inscription impossible. Vérifiez vos informations et réessayez.";
    }
    q.setAttribute("erreur",erreur);
    doGet(q,r);
  }

  private String champ(HttpServletRequest q,String key){
    return java.util.Objects.toString(q.getParameter(key),"").strip();
  }
}
