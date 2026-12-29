<%@ page contentType="text/html;charset=UTF-8" %><%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html><html lang="fr"><head><meta name="viewport" content="width=device-width, initial-scale=1"><title>Mon espace | ImmoGestion</title><link rel="stylesheet" href="assets/app.css"></head>
<body><header class="topbar"><div class="topbar-inner"><a class="brand" href="accueil">ImmoGestion</a><nav class="nav"><a href="accueil">Accueil</a><a href="accueil?favoris=1#catalogue">♥ Favoris</a><a href="mes-demandes">Mes demandes</a><a href="proposer-bien#suivi">Mes publications</a><a href="espace">Mon espace</a><a class="outline" href="deconnexion">Déconnexion</a></nav></div></header>
<main class="page"><c:if test="${param.echec eq 1}"><div class="alert alert-error">Action impossible. Vérifiez les informations et réessayez.</div></c:if><p class="eyebrow">Mon espace</p><h1 class="heading">Bonjour, <c:out value="${sessionScope.utilisateur.nomComplet}"/></h1>
<c:if test="${param.ok eq '1'}"><p class="alert alert-success">Profil mis à jour.</p></c:if>
<details class="surface insight" ${param.echec eq '1' ? 'open' : ''}><summary>Modifier mon profil et mon mot de passe</summary>
<form class="filters" method="post" action="espace"><input type="hidden" name="csrf" value="${sessionScope.csrf}">
<label>Nom complet<input name="nom" maxlength="120" required value="<c:out value='${sessionScope.utilisateur.nomComplet}'/>"></label>
<label>E-mail<input type="email" maxlength="120" name="email" required value="<c:out value='${sessionScope.utilisateur.email}'/>"></label>
<label>Mot de passe actuel<input name="actuel" type="password" required autocomplete="current-password"></label>
<label>Nouveau (facultatif)<input type="password" name="nouveau" minlength="8" maxlength="128" autocomplete="new-password"></label>
<label>Confirmer le nouveau<input type="password" name="confirmation" autocomplete="new-password"></label>
<button name="action" value="profil" class="btn">Enregistrer</button></form></details>
<h2>Mes contrats de location</h2>
<section class="surface table-wrap"><table class="properties"><tr><th>Bien</th><th>Début</th><th>Fin</th><th>Loyer mensuel</th><th>Statut</th></tr>
<c:forEach items="${contrats}" var="l"><tr><td><c:out value="${l.bien.adresse}"/></td><td>${l.dateDebut}</td><td><c:out value="${l.dateFin}" default="Non définie"/></td><td>${l.loyerMensuel} DH</td><td>${l.statut}</td></tr></c:forEach>
<c:if test="${empty contrats}"><tr><td colspan="5">Aucun contrat pour le moment.</td></tr></c:if></table></section>
<h2>Mes paiements</h2><section class="surface table-wrap"><table class="properties"><tr><th>Bien</th><th>Date</th><th>Montant</th><th>Mode</th></tr>
<c:forEach items="${paiements}" var="p"><tr><td><c:out value="${p.location.bien.adresse}"/></td><td>${p.datePaiement}</td><td>${p.montant} DH</td><td><c:out value="${p.mode}"/></td></tr></c:forEach>
<c:if test="${empty paiements}"><tr><td colspan="4">Aucun paiement enregistré.</td></tr></c:if></table></section></main></body></html>
