package ma.immobilier.web;

import java.io.*;
import java.math.BigDecimal;
import java.net.*;
import java.time.YearMonth;
import java.util.*;
import jakarta.ejb.EJB;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.immobilier.domain.*;
import ma.immobilier.ejb.GestionAdminService;
import ma.immobilier.rmi.StatistiquesRmi;

@WebServlet("/admin/statistiques")
public class StatistiquesServlet extends HttpServlet {
  @EJB private GestionAdminService gestion;

  @Override protected void doGet(HttpServletRequest q,HttpServletResponse r) throws ServletException,IOException {
    HttpSession session=q.getSession(false);
    Utilisateur u=session==null?null:(Utilisateur)session.getAttribute("utilisateur");
    if(u==null || u.getRole()!=Role.ADMIN){r.sendError(403);return;}
    r.setHeader("Cache-Control","no-store");
    Map<String,BigDecimal> revenus=new TreeMap<>();
    for(int i=5;i>=0;i--) revenus.put(YearMonth.now().minusMonths(i).toString(),BigDecimal.ZERO);
    try {
      HttpURLConnection client=(HttpURLConnection)URI.create("http://127.0.0.1:1103/bilan").toURL().openConnection(Proxy.NO_PROXY);
      client.setConnectTimeout(1500);
      client.setReadTimeout(6500);
      client.setInstanceFollowRedirects(false);
      client.setRequestProperty("Authorization","Bearer "+StatistiquesRmi.jeton());
      Properties data=new Properties();
      try(InputStream in=client.getInputStream()){data.load(in);}
      finally{client.disconnect();}
      Map<String,Long> stats=new LinkedHashMap<>();
      for(String key:new String[]{"biens","disponibles","locations","demandes"})
        stats.put(key,Long.valueOf(data.getProperty(key)));
      for(String key:data.stringPropertyNames())
        if(key.matches("[0-9]{4}-[0-9]{2}"))revenus.put(key,new BigDecimal(data.getProperty(key)));
      q.setAttribute("stats",stats);
      q.setAttribute("viaRmi",true);
    } catch(IOException | NumberFormatException | SecurityException e){
      revenus.replaceAll((k,v)->BigDecimal.ZERO);
      log("Statistiques RMI indisponibles, calcul EJB",e);
      q.setAttribute("stats",gestion.stats(u.getId()));
      for(Paiement p:gestion.paiements(u.getId()))
        revenus.merge(YearMonth.from(p.getDatePaiement()).toString(),p.getMontant(),BigDecimal::add);
    }
    q.setAttribute("revenus",revenus);
    q.setAttribute("pic",Collections.max(revenus.values()).max(BigDecimal.ONE));
    q.getRequestDispatcher("/WEB-INF/views/statistiques.jsp").forward(q,r);
  }
}
