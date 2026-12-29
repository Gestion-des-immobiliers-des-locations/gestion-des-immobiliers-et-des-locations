package ma.immobilier.web;

import java.io.IOException;
import jakarta.ejb.EJB; import jakarta.servlet.*; import jakarta.servlet.annotation.WebServlet; import jakarta.servlet.http.*;
import ma.immobilier.domain.Utilisateur; import ma.immobilier.ejb.AuthentificationService;

@WebServlet("/connexion")
public class ConnexionServlet extends HttpServlet {
  @EJB private AuthentificationService auth;
  @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException {
    Utilisateur user=auth.verifier(req.getParameter("login"),req.getParameter("motDePasse"));
    if(user==null){ req.setAttribute("erreur","Identifiants invalides."); req.getRequestDispatcher("/WEB-INF/views/connexion.jsp").forward(req,resp); return; }
    req.getSession().invalidate(); HttpSession session=req.getSession(true); session.setAttribute("utilisateur",user); resp.sendRedirect(req.getContextPath()+(user.getRole().name().equals("ADMIN")?"/admin":"/accueil"));
  }
  @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException { req.getRequestDispatcher("/WEB-INF/views/connexion.jsp").forward(req,resp); }
}
