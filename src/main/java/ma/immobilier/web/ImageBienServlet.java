package ma.immobilier.web;

import java.io.*; import java.nio.file.*; import jakarta.servlet.annotation.WebServlet; import jakarta.servlet.http.*;

@WebServlet("/images-biens/*")
public class ImageBienServlet extends HttpServlet {
  @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws IOException { String n=req.getPathInfo()==null?"":req.getPathInfo().replaceFirst("^/",""); if(!n.matches("[A-Za-z0-9_.-]+")){resp.sendError(404);return;} Path f=Path.of(System.getProperty("jboss.server.data.dir",System.getProperty("java.io.tmpdir")),"immo-images",n); if(!Files.isRegularFile(f)){resp.sendError(404);return;} resp.setContentType(Files.probeContentType(f));resp.setHeader("Cache-Control","public, max-age=86400");Files.copy(f,resp.getOutputStream()); }
}
