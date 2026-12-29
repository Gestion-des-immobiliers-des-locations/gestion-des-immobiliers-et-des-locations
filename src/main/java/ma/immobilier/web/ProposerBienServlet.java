package ma.immobilier.web;

import java.io.*; import java.math.BigDecimal; import java.nio.file.*; import java.util.*;
import jakarta.ejb.EJB; import jakarta.servlet.*; import jakarta.servlet.annotation.*; import jakarta.servlet.http.*;
import ma.immobilier.domain.Utilisateur; import ma.immobilier.ejb.PublicationService;

@WebServlet("/proposer-bien") @MultipartConfig(maxFileSize=5*1024*1024,maxRequestSize=26*1024*1024)
public class ProposerBienServlet extends HttpServlet {
  @EJB private PublicationService publications;
  private Path imagesDir() throws IOException { Path dir=Path.of(System.getProperty("jboss.server.data.dir",System.getProperty("java.io.tmpdir")),"immo-images"); return Files.createDirectories(dir); }
  private Utilisateur client(HttpServletRequest req){
    HttpSession session=req.getSession(false);
    Utilisateur u=session==null?null:(Utilisateur)session.getAttribute("utilisateur");
    return u!=null && u.getRole()==ma.immobilier.domain.Role.CLIENT ? u : null;
  }
  @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException {
    Utilisateur u=client(req);
    if(u==null){resp.sendRedirect(req.getContextPath()+"/connexion");return;}
    req.setAttribute("historique",publications.historique(u));
    req.getRequestDispatcher("/WEB-INF/views/proposer-bien.jsp").forward(req,resp);
  }
  @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException {
    req.setCharacterEncoding("UTF-8"); Utilisateur user=client(req); if(user==null){resp.sendRedirect(req.getContextPath()+"/connexion");return;}
    List<String> noms=new ArrayList<>();
    try {
      for(Part photo:req.getParts()){
        if(!"image".equals(photo.getName()))continue;
        if(noms.size()>=5 || photo.getSize()==0)throw new IllegalArgumentException();
        try(InputStream in=new BufferedInputStream(photo.getInputStream())){
          in.mark(16);
          byte[] h=in.readNBytes(12);in.reset();
          if(h.length<12)throw new IllegalArgumentException();
          String ext;
          if(h[0]==-1 && h[1]==-40 && h[2]==-1)ext=".jpg";
          else if(h[0]==-119 && h[1]==80 && h[2]==78 && h[3]==71)ext=".png";
          else if(new String(h,0,4).equals("RIFF") && new String(h,8,4).equals("WEBP"))ext=".webp";
          else throw new IllegalArgumentException();
          String name=UUID.randomUUID()+ext;
          noms.add(name);
          Files.copy(in,imagesDir().resolve(name));
        }
      }
      if(noms.isEmpty())throw new IllegalArgumentException();
      publications.soumettre(user.getId(),req.getParameter("typeBien"),req.getParameter("adresse"),req.getParameter("ville"),
        new BigDecimal(req.getParameter("surface")),new BigDecimal(req.getParameter("loyer")),new BigDecimal(req.getParameter("charges")),String.join(",",noms));
    }catch(Exception e){
      for(String n:noms)Files.deleteIfExists(imagesDir().resolve(n));
      req.setAttribute("erreur","Vérifiez les champs et choisissez de 1 à 5 photos JPG, PNG ou WebP de 5 Mo maximum chacune.");
      doGet(req,resp);return;
    }
    resp.sendRedirect(req.getContextPath()+"/proposer-bien?succes=1");
  }
}
