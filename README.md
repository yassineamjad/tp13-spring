# TP 13 : Intégration OAuth2 (Google ou Keycloak)

Le projet regroupe les TP formulaire personnalisé, comptes persistants, API JWT et Keycloak.

Lancez `mvn test` puis configurez `LAB_READER_PASSWORD` et `LAB_ADMIN_PASSWORD` avant de lancer l’application. Les noms des comptes de TP sont `reader` et `admin`. Le formulaire est disponible à `http://127.0.0.1:18029/login`.

- Par défaut, les comptes de formulaire sont en mémoire et leurs mots de passe sont encodés avec BCrypt.
- Le profil `jpa` stocke les comptes et leurs rôles en base. Configurez `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` pour une base MySQL dédiée.
- Envoyez `username` et `password` à `POST /api/auth/login` puis utilisez le jeton Bearer sur `/api/profile` ou `/api/admin`. La clé de signature est éphémère pour ce TP, ce qui invalide les jetons au redémarrage.
- Pour Keycloak, créez un realm `mliaedu`, un client confidentiel `mliaedu-spring` et un utilisateur de test. Enregistrez `http://127.0.0.1:18029/login/oauth2/code/keycloak` comme URI de redirection. Configurez `KEYCLOAK_CLIENT_SECRET`, puis lancez `mvn spring-boot:run -Dspring-boot.run.profiles=oidc`. Le lien Keycloak apparaît sur le formulaire.
