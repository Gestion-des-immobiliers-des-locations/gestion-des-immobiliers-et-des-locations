package ma.immobilier.web;

import java.io.*;
import java.util.*;
import jakarta.ejb.EJB;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import ma.immobilier.domain.*;
import ma.immobilier.ejb.EspaceService;

@WebFilter("/*")
public class CompteFiltre extends HttpFilter {
  @EJB private EspaceService espace;
  @Override protected void doFilter(HttpServletRequest q,HttpServletResponse r,FilterChain chain)throws IOException,ServletException{
    String path=q.getServletPath();
    if(path.startsWith("/assets")||path.startsWith("/images-biens")){chain.doFilter(q,r);return;}
    q.setCharacterEncoding("UTF-8");
    HttpSession s=q.getSession();
    if(s.getAttribute("csrf")==null)s.setAttribute("csrf",UUID.randomUUID().toString());
    Utilisateur u=(Utilisateur)s.getAttribute("utilisateur");
    if(u!=null && !path.equals("/connexion")){
      if(q.getUserPrincipal()==null || !u.getLogin().equals(q.getUserPrincipal().getName()) || !q.isUserInRole(u.getRole().name())){
        s.invalidate();r.sendRedirect(q.getContextPath()+"/connexion");return;
      }
      u=espace.compte(u.getId());
      if(u==null || !u.isActif()){s.invalidate();r.sendRedirect(q.getContextPath()+"/connexion");return;}
      s.setAttribute("utilisateur",u);
      if(u.getRole()==Role.CLIENT && path.equals("/accueil"))q.setAttribute("favoris",espace.favoris(u.getId()));
    }
    if("POST".equals(q.getMethod()) && Set.of("/admin","/admin/modifier-bien","/paiements","/demandes-publication","/proposer-bien").contains(path)){
      try{
        if(!s.getAttribute("csrf").equals(q.getParameter("csrf"))){r.sendError(403);return;}
      }catch(IllegalStateException ex){r.sendError(413);return;}
    }
    chain.doFilter(q,r);
  }
}
