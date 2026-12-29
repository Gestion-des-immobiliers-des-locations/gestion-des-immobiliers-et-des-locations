<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html><html lang="fr"><head><meta name="viewport" content="width=device-width, initial-scale=1"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Créer un compte | ImmoGestion</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css"></head>
<body class="auth-page"><main class="auth-shell"><section class="auth-panel">
<a class="brand brand-dark" href="accueil"><span class="brand-mark">⌂</span>ImmoGestion</a>
<h1>Créer mon compte</h1>
<c:if test="${not empty erreur}"><div role="alert" class="alert alert-error"><c:out value="${erreur}"/></div></c:if>
<form method="post" action="inscription">
<div class="field"><label for="nom">Nom complet</label><input id="nom" name="nom" type="text" autocomplete="name" required value="<c:out value='${param.nom}'/>" maxlength="120" ></div>
<div class="field"><label for="email">Adresse e-mail</label><input id="email" name="email" type="email" autocomplete="email" required value="<c:out value='${param.email}'/>" maxlength="120" ></div>
<div class="field"><label for="login">Identifiant</label><input id="login" name="login" type="text" autocomplete="username" required value="<c:out value='${param.login}'/>" pattern="[a-zA-Z0-9_.\-]{3,50}" placeholder="3 à 50 caractères, sans espace" ></div>
<div class="field"><label for="motDePasse">Mot de passe</label><input id="motDePasse" name="motDePasse" type="password" autocomplete="new-password" required minlength="8" maxlength="128" placeholder="8 caractères minimum"></div>
<div class="field"><label for="confirmation">Confirmer le mot de passe</label><input id="confirmation" name="confirmation" type="password" autocomplete="new-password" required minlength="8" maxlength="128" placeholder="8 caractères minimum"></div>
<button class="btn btn-full">Créer mon compte</button></form>
<p>Déjà inscrit ? <a class="back-link" href="connexion">Se connecter</a></p></section>
<aside class="auth-aside"><h2>Louer ou proposer un logement</h2><p>Un seul compte suffit. Pour publier une annonce, ajoutez une photo et les caractéristiques du bien. L’administrateur examine chaque demande avant sa mise en ligne.</p></aside></main></body></html>
