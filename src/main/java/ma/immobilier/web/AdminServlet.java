package ma.immobilier.web;

import java.io.*; import java.math.BigDecimal;
import jakarta.ejb.EJB; import jakarta.servlet.*; import jakarta.servlet.annotation.WebServlet; import jakarta.servlet.http.*;
import ma.immobilier.domain.*; import ma.immobilier.ejb.GestionAdminService;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
 @EJB private GestionAdminService gestion;
 private Utilisateur admin(HttpServletRequest r){return r.getSession(false)==null?null:(Utilisateur)r.getSession(false).getAttribute("utilisateur");}
 @Override protected void doGet(HttpServletRequest q,HttpServletResponse r)throws ServletException,IOException{Utilisateur a=admin(q);if(a==null||a.getRole()!=Role.ADMIN){r.sendError(403);return;}q.setAttribute("stats",gestion.stats(a.getId()));q.setAttribute("users",gestion.utilisateurs(a.getId()));q.setAttribute("biens",gestion.biens(a.getId()));q.setAttribute("contrats",gestion.contrats(a.getId()));q.getRequestDispatcher("/WEB-INF/views/admin.jsp").forward(q,r);}
 @Override protected void doPost(HttpServletRequest q,HttpServletResponse r)throws IOException{Utilisateur a=admin(q);if(a==null||a.getRole()!=Role.ADMIN){r.sendError(403);return;}try{String action=q.getParameter("action");if("retirer".equals(action))gestion.retirerBien(a.getId(),Long.parseLong(q.getParameter("bienId")));else if("ajouter".equals(action))gestion.ajouterBien(a.getId(),Long.parseLong(q.getParameter("proprietaireId")),q.getParameter("reference"),q.getParameter("adresse"),q.getParameter("ville"),q.getParameter("type"),new BigDecimal(q.getParameter("surface")),new BigDecimal(q.getParameter("loyer")),new BigDecimal(q.getParameter("charges")));}catch(Exception e){r.sendRedirect(q.getContextPath()+"/admin?echec=1");return;}r.sendRedirect(q.getContextPath()+"/admin");}
}
