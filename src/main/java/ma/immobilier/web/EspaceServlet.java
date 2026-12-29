package ma.immobilier.web;

import java.io.*;
import java.util.*;
import jakarta.ejb.EJB;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import ma.immobilier.domain.*;
import ma.immobilier.ejb.EspaceService;

@WebServlet("/espace")
public class EspaceServlet extends HttpServlet {
  @EJB private EspaceService espace;
  @Override protected void doGet(HttpServletRequest q,HttpServletResponse r)throws ServletException,IOException{
    Utilisateur u=(Utilisateur)q.getSession().getAttribute("utilisateur");
    if(u==null || u.getRole()!=Role.CLIENT){r.sendError(403);return;}
    r.setHeader("Cache-Control","no-store");
    q.setAttribute("contrats",espace.contrats(u.getId()));
    q.setAttribute("paiements",espace.paiements(u.getId()));
    q.getRequestDispatcher("/WEB-INF/views/espace.jsp").forward(q,r);
  }
  private void terminer(Utilisateur admin,Long contrat,String mot)throws IOException {
    if(admin.getRole()!=Role.ADMIN || mot==null || mot.isBlank() || mot.length()>128)throw new IllegalArgumentException();
    var client=(java.net.HttpURLConnection)java.net.URI.create("http://127.0.0.1:1103/terminer")
        .toURL().openConnection(java.net.Proxy.NO_PROXY);
    client.setConnectTimeout(1500);
    client.setReadTimeout(8500);
    client.setInstanceFollowRedirects(false);
    client.setRequestMethod("POST");
    client.setDoOutput(true);
    client.setRequestProperty("Authorization","Bearer "+ma.immobilier.rmi.StatistiquesRmi.jeton());
    try{
      try(var out=new DataOutputStream(client.getOutputStream())){
        out.writeLong(contrat);out.writeUTF(admin.getLogin());out.writeUTF(mot);
      }
      int code=client.getResponseCode();
      if(code==409)throw new IllegalArgumentException();
      if(code!=204)throw new IOException("Service indisponible");
    }finally{client.disconnect();}
  }
  @Override protected void doPost(HttpServletRequest q,HttpServletResponse r)throws IOException{
    Utilisateur u=(Utilisateur)q.getSession().getAttribute("utilisateur");
    if(u==null || !q.getSession().getAttribute("csrf").equals(q.getParameter("csrf"))){r.sendError(403);return;}
    String action=q.getParameter("action");
    String page=u.getRole()==Role.ADMIN?"admin":"annuler".equals(action)?"mes-demandes":"profil".equals(action)?"espace":"accueil";
    String suite="1".equals(q.getParameter("favoris"))?"&favoris=1":"";
    try{
      if("terminer".equals(action)){
        terminer(u,Long.valueOf(q.getParameter("id")),q.getParameter("confirmationAdmin"));
      }else if("profil".equals(action)){
        if(!q.getParameter("nouveau").equals(q.getParameter("confirmation")))throw new IllegalArgumentException();
        espace.profil(u.getId(),q.getParameter("nom").strip(),q.getParameter("email").strip(),q.getParameter("actuel"),q.getParameter("nouveau"));
      }else espace.agir(u.getId(),action,Long.valueOf(q.getParameter("id")));
    }catch(IOException ex){r.sendRedirect(page+"?rmi=erreur");return;}
    catch(RuntimeException ex){r.sendRedirect(page+"?echec=1"+suite);return;}
    r.sendRedirect(page+"?ok=1"+suite+(page.equals("accueil")?"#catalogue":""));
  }
}
