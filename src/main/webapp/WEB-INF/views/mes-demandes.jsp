<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html><html lang="fr"><head><meta name="viewport" content="width=device-width, initial-scale=1"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Mes demandes | ImmoGestion</title><link rel="stylesheet" href="assets/app.css">
<style>
.request{display:grid;grid-template-columns:150px 1fr auto;align-items:center;gap:22px;padding:20px;margin:16px 0}
.request img{width:100%;height:116px;object-fit:cover;border-radius:12px}
.request h2{font-size:19px;margin:6px 0}.request p{margin:5px 0}
.request small{color:#526781}.decision{border-radius:20px;padding:8px 14px;font-weight:600;background:#fff2ce;color:#815500;justify-self:start}
.ACCEPTEE{background:#dcf7ed;color:#12654c}.REFUSEE{background:#ffe5e9;color:#99283c}
@media(max-width:720px){.request{grid-template-columns:1fr;gap:12px}.request img{height:180px}.topbar-inner,.nav{flex-wrap:wrap}}
</style></head><body>
<header class="topbar"><div class="topbar-inner"><a class="brand" href="accueil"><span class="brand-mark">⌂</span>ImmoGestion</a>
<c:choose><c:when test="${sessionScope.utilisateur.role eq 'CLIENT'}"><nav class="nav"><a href="accueil">Accueil</a><a href="accueil?favoris=1#catalogue">♥ Favoris</a><a href="mes-demandes">Mes demandes</a><a href="proposer-bien#suivi">Mes publications</a><a href="espace">Mon espace</a><a class="outline" href="deconnexion">Déconnexion</a></nav></c:when><c:otherwise><nav class="nav"><a href="accueil">Accueil</a><a href="proposer-bien">Proposer un bien</a><a class="outline" href="deconnexion">Déconnexion</a></nav></c:otherwise></c:choose></div></header>
<main class="page"><c:if test="${param.echec eq 1}"><div class="alert alert-error">Action impossible. Vérifiez les informations et réessayez.</div></c:if><p class="eyebrow">Espace client</p><h1 class="heading">Mes demandes de location</h1>
<c:if test="${empty demandes}"><section class="surface empty">Vous n’avez pas encore envoyé de demande de location.</section></c:if>
<c:forEach items="${demandes}" var="d">
<article class="surface request">
<div><c:if test="${not empty d.bien.imagePath}"><img src="images-biens/<c:out value='${d.bien.imagePath}'/>" alt=""></c:if></div>
<div><small>Envoyée le ${d.dateEnvoi} · <c:out value="${d.bien.reference}"/></small>
<h2><c:out value="${d.bien.typeBien}"/> à <c:out value="${d.bien.ville}"/></h2>
<p><c:out value="${d.bien.adresse}"/></p>
<p>Début souhaité · <strong><c:out value="${d.dateDebut}" default="Non renseigné"/></strong></p>
<c:if test="${not empty d.montantSimule}"><small>Paiement simulé · ${d.montantSimule} DH ${d.statut eq 'REFUSEE' or d.statut eq 'ANNULEE' ? '(annulé)' : ''}</small></c:if>
<c:if test="${not empty d.dateFin}"><p>Départ · ${d.dateFin}</p></c:if>
<c:if test="${not empty d.motifRefus}"><p>Motif du refus · <c:out value="${d.motifRefus}"/></p></c:if>
<c:if test="${d.statut eq 'EN_ATTENTE'}"><form action="espace" method="post" onsubmit="return confirm('Confirmer cette action ?')">
<input type="hidden" name="csrf" value="${sessionScope.csrf}"><input type="hidden" name="id" value="${d.id}">
<input type="hidden" name="favoris" value="${param.favoris eq '1' ? '1' : '0'}">
<button class="btn" name="action" value="annuler">Annuler ma demande</button></form></c:if>
</div><span class="decision ${d.statut}">${d.statut eq 'ACCEPTEE' ? 'Acceptée' : (d.statut eq 'REFUSEE' ? 'Refusée' : (d.statut eq 'ANNULEE' ? 'Annulée' : 'En attente'))}</span>
</article></c:forEach>
<a class="back-link" href="accueil#catalogue">← Voir les biens disponibles</a></main></body></html>
