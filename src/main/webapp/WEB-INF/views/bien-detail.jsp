<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="fr"><head><meta name="viewport" content="width=device-width, initial-scale=1"><title>${bien.reference} | ImmoGestion</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css"></head>
<body><header class="topbar"><div class="topbar-inner"><a class="brand" href="${pageContext.request.contextPath}/accueil"><span class="brand-mark">⌂</span>ImmoGestion</a><c:choose><c:when test="${sessionScope.utilisateur.role eq 'CLIENT'}"><nav class="nav"><a href="accueil">Accueil</a><a href="accueil?favoris=1#catalogue">♥ Favoris</a><a href="mes-demandes">Mes demandes</a><a href="proposer-bien#suivi">Mes publications</a><a href="espace">Mon espace</a><a class="outline" href="deconnexion">Déconnexion</a></nav></c:when><c:otherwise><nav class="nav"><c:if test="${sessionScope.utilisateur.role eq 'CLIENT'}"><a class="outline" href="${pageContext.request.contextPath}/mes-demandes">Mes demandes</a></c:if><a href="${pageContext.request.contextPath}/accueil">Accueil</a><c:choose><c:when test="${empty sessionScope.utilisateur}"><a class="outline" href="${pageContext.request.contextPath}/connexion">Connexion</a></c:when><c:otherwise><a class="outline" href="${pageContext.request.contextPath}/deconnexion">Déconnexion</a></c:otherwise></c:choose></nav></c:otherwise></c:choose></div></header>
<main class="page"><c:if test="${param.echec eq 1}"><div class="alert alert-error">Action impossible. Vérifiez les informations et réessayez.</div></c:if><p><a class="back-link" href="${pageContext.request.contextPath}/accueil">← Retour aux biens</a></p><section class="detail-layout"><div><div class="detail-photo"><c:if test="${not empty bien.imagePath}"><img src="${pageContext.request.contextPath}/images-biens/${bien.imagePath}" alt="Photo du bien"></c:if><span>⌂</span><em>${bien.typeBien}</em></div><div class="photos"><c:forEach items="${bien.photos}" var="photo"><button type="button" onclick="document.querySelector('.detail-photo img').src=this.firstElementChild.src"><img src="images-biens/${photo}" alt="Afficher la photo"></button></c:forEach></div></div><section class="detail-card surface"><p class="eyebrow"><c:out value="${bien.ville}"/></p><h1><c:out value="${bien.adresse}"/></h1><p class="detail-reference">Référence : ${bien.reference}</p><div class="detail-facts"><div><strong>${bien.surface} m²</strong><span>Surface</span></div><div><strong>${bien.typeBien}</strong><span>Type de bien</span></div><div><strong>${bien.charges} DH</strong><span>Charges</span></div></div><div class="price-box"><span>Loyer mensuel</span><strong>${bien.loyerMensuel} DH</strong></div><div class="alert alert-success" style="display:${param.succes eq '1' ? 'block' : 'none'}">Votre demande a été envoyée à l’administrateur.</div><div class="alert alert-error" style="display:${param.erreur eq '1' ? 'block' : 'none'}">Vérifiez la date et le loyer. Une demande peut déjà être en attente pour ce bien.</div>
<c:choose>
<c:when test="${empty sessionScope.utilisateur}"><a class="btn btn-link" href="connexion">Se connecter pour louer</a></c:when>
<c:when test="${sessionScope.utilisateur.role eq 'CLIENT' and sessionScope.utilisateur.id ne bien.proprietaireId and param.succes ne '1'}">
<form method="post" action="${pageContext.request.contextPath}/demande-location" style="display:grid;gap:14px">
<input type="hidden" name="jeton" value="${sessionScope.jetonLocation}">
<input type="hidden" name="bienId" value="${bien.id}">
<input type="hidden" name="montant" id="montant">
<label for="debut"><strong>Début de la location</strong></label>
<input type="date" id="debut" name="debut" min="${aujourdhui}" required style="padding:12px;border:1px solid #bdd0df;border-radius:9px;width:100%;box-sizing:border-box">
<label for="fin">Date de départ (non facturée)</label><input type="date" id="fin" name="fin" required>
<small>Hors charges. Les mois incomplets sont facturés au prorata. Aucun débit réel.</small>
<strong id="prix">Choisissez les deux dates</strong>
<button id="payer" disabled class="btn btn-full" name="simulation" value="oui">Simuler le paiement et envoyer</button>
<script>
const debut=document.querySelector('#debut'),fin=document.querySelector('#fin'),payer=document.querySelector('#payer');
function calcul(){
 const a=debut.valueAsDate,b=fin.valueAsDate;
 payer.disabled=true;
 document.querySelector('#prix').textContent='Choisissez deux dates valides';
 if(!a)return;
 fin.min=new Date(+a+86400000).toISOString().slice(0,10);
 if(!b||b<=a)return;
 const borne=n=>Date.UTC(a.getUTCFullYear(),a.getUTCMonth()+n,Math.min(a.getUTCDate(),new Date(Date.UTC(a.getUTCFullYear(),a.getUTCMonth()+n+1,0)).getUTCDate()));
 let n=12*(b.getUTCFullYear()-a.getUTCFullYear())+b.getUTCMonth()-a.getUTCMonth();
 if(borne(n)>b)n--;
 const periode=(borne(n+1)-borne(n))/86400000,jours=(b-borne(n))/86400000;
 const total=(Math.round(Math.round(${bien.loyerMensuel}*100)*(n*periode+jours)/periode)/100).toFixed(2);
 document.querySelector('#montant').value=total;
 document.querySelector('#prix').textContent='Total simulé · '+total+' DH';
 payer.disabled=false;
}
debut.oninput=fin.oninput=calcul;calcul();
</script>
</form></c:when></c:choose></section></section></main></body></html>
