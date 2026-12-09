# TP Microservices — Guide IntelliJ IDEA et Docker

Architecture du projet :

- **Eureka Server** : registre des services, port `8766`
- **MS Student** : gestion des étudiants, port `8087` (et seconde instance optionnelle sur `8089`)
- **MS Reservation** : gestion des réservations et appel de Student avec OpenFeign, port `8088`
- **API Gateway** : point d’entrée HTTP, port `9501`
- **H2** : base en mémoire, indépendante pour chaque microservice / instance

Java 21 est requis. Le projet utilise Spring Boot 4.1.1 et Spring Cloud 2025.1.5.

## 1. Ouvrir le projet dans IntelliJ IDEA

1. Décompresser `microservices-docker.zip` dans un dossier de travail.
2. Dans IntelliJ : **File > Open** puis sélectionner le dossier racine `microservices-docker` (celui qui contient les quatre dossiers et `docker-compose.yml`).
3. Si IntelliJ demande le type de projet, choisir **Maven**. Ouvrir chaque `pom.xml` comme projet Maven si nécessaire (clic droit > **Add as Maven Project**).
4. Dans **File > Project Structure > Project**, choisir un JDK **21** pour le Project SDK et le language level.
5. Ouvrir la fenêtre **Maven** et cliquer sur **Reload All Maven Projects**. Attendre le téléchargement des dépendances.
6. Vérifier que les quatre modules apparaissent dans l’arborescence Maven.

> Important : le dossier racine n’est pas un cinquième microservice. Chaque dossier possède son propre `pom.xml` et sa propre classe `*Application`.

## 2. Lancer avec le bouton Run d’IntelliJ (sans Docker)

Les configurations ont été adaptées pour que `localhost:8766` soit utilisé par défaut hors Docker. Il n’est donc pas nécessaire d’ajouter le profil `local`.

Démarrer les applications **dans cet ordre**, et laisser chaque fenêtre Run active :

1. `eureka-server/src/main/java/org/example/eureka/EurekaServerApplication.java`
2. `ms-student-service/src/main/java/org/example/student/StudentServiceApplication.java`
3. `ms-reservation-service/src/main/java/org/example/reservation/ReservationServiceApplication.java`
4. `api-gateway/src/main/java/org/example/gateway/ApiGatewayApplication.java`

Pour chaque classe : ouvrir le fichier, cliquer sur le triangle vert à côté de `main`, puis **Run**. Attendre le message `Started ...` avant de lancer le service suivant. Au premier lancement, Maven peut prendre quelques minutes pour télécharger les bibliothèques.

### Démarrer une deuxième instance Student (facultatif)

Pour démontrer le load balancing :

1. Aller dans **Run > Edit Configurations**.
2. Dupliquer la configuration `StudentServiceApplication` (icône Copy).
3. Nommer la copie `StudentService-8089`.
4. Dans **Environment variables**, ajouter `SERVER_PORT=8089`.
5. Dans **Modify options**, activer si nécessaire **Allow multiple instances** (ou désactiver l’option de single instance selon la version IntelliJ).
6. Exécuter cette deuxième configuration.

Ne pas démarrer deux fois Student sur le port `8087` : la seconde instance doit utiliser `8089`.

## 3. Vérifier que les services fonctionnent

Ouvrir dans le navigateur :

| Adresse | Résultat attendu |
|---|---|
| http://localhost:8766 | Tableau de bord Eureka |
| http://localhost:8766/actuator/health | `status: UP` |
| http://localhost:8087/students | Liste JSON des étudiants |
| http://localhost:8087/actuator/health | `status: UP` |
| http://localhost:8088/reservations | Liste JSON des réservations |
| http://localhost:8088/actuator/health | `status: UP` |
| http://localhost:9501/actuator/health | `status: UP` |
| http://localhost:9501/actuator/gateway/routes | Routes déclarées de la Gateway |
| http://localhost:9501/api/students | Liste des étudiants via la Gateway |
| http://localhost:9501/api/reservations | Liste des réservations via la Gateway |

Sur Eureka, les applications attendues sont `MS-STUDENT-SERVICE`, `MS-RESERVATION-SERVICE` et `API-GATEWAY`. Si deux instances Student sont démarrées, Student doit avoir deux instances enregistrées.

### Console H2 (visualiser les données)

- Student : http://localhost:8087/h2-console
- Reservation : http://localhost:8088/h2-console

Sur l’écran H2, utiliser :

| Champ | Valeur |
|---|---|
| Driver Class | `org.h2.Driver` |
| JDBC URL | `jdbc:h2:mem:studentdb` (Student) ou `jdbc:h2:mem:reservationdb` (Reservation) |
| User Name | `sa` |
| Password | laisser vide |

Cliquer sur **Connect**, puis exécuter `SELECT * FROM STUDENT;` ou `SELECT * FROM RESERVATION;`. Les données sont en mémoire : elles sont recréées au redémarrage.

## 4. Tester les opérations REST

Dans IntelliJ, créer un fichier `tests.http` à la racine et y coller les requêtes ci-dessous. Cliquer sur **Run** au-dessus de chaque requête. On peut aussi utiliser Postman.

```http
### Lister les étudiants
GET http://localhost:9501/api/students

### Obtenir un étudiant
GET http://localhost:9501/api/students/1

### Créer un étudiant
POST http://localhost:9501/api/students
Content-Type: application/json

{
  "nom": "Ben Ali",
  "prenom": "Sami",
  "email": "sami@example.com",
  "dateNaissance": "2003-04-15"
}

### Lister les réservations
GET http://localhost:9501/api/reservations

### Créer une réservation pour l'étudiant 1 (appel OpenFeign)
POST http://localhost:9501/api/reservations?studentId=1&yearUniv=2026-2027&startDate=2026-10-10&endDate=2026-10-20

### Tester étudiant inexistant : réponse attendue 404
POST http://localhost:9501/api/reservations?studentId=99&yearUniv=2026-2027&startDate=2026-10-10&endDate=2026-10-20

### Tester quelle instance Student répond via Gateway
GET http://localhost:9501/api/students/instance

### Tester OpenFeign et le load balancing depuis Reservation
GET http://localhost:9501/api/reservations/instance-test
```

Les dates doivent respecter le format `AAAA-MM-JJ`. Pour que les appels Gateway fonctionnent, les services cibles doivent être démarrés et enregistrés dans Eureka.

## 5. Lancer avec Docker Compose (alternative)

Il ne faut pas lancer simultanément les mêmes services depuis IntelliJ et Docker, car ils utilisent les mêmes ports. Arrêter d’abord les applications lancées dans IntelliJ.

Depuis un terminal placé dans le dossier racine du projet :

```powershell
docker compose up --build
```

Arrêter :

```powershell
docker compose down
```

Consulter les journaux :

```powershell
docker compose logs -f
docker compose logs -f ms-student-1
```

En Docker, `EUREKA_URL=http://eureka-server:8766/eureka/` est défini par Compose. Hors Docker, la valeur par défaut est `http://localhost:8766/eureka/`.

## 6. Problèmes fréquents

- **Port déjà utilisé** : arrêter l’ancien processus dans IntelliJ ou Docker. Ports du projet : `8766`, `8087`, `8089`, `8088`, `9501`.
- **`UnknownHostException: eureka-server` en lançant dans IntelliJ** : vérifier que les `application.properties` utilisent bien `localhost` par défaut et recharger Maven / redémarrer l’application.
- **Student / Reservation absent d’Eureka** : vérifier que Eureka est déjà démarré et consulter la console Run du service concerné.
- **Gateway retourne 503** : attendre 15 à 30 secondes après le démarrage, puis vérifier que les services sont enregistrés dans Eureka.
- **OpenFeign ne trouve pas Student** : vérifier que `ms-student-service` est enregistré et que le starter `spring-cloud-starter-loadbalancer` est bien présent dans les POM de Gateway et Reservation.
- **Erreur de version Java** : utiliser JDK 21 dans IntelliJ et vérifier `mvn -version` dans le terminal.
- **Erreur Maven / dépendances rouges** : dans Maven, faire **Reload All Maven Projects** ; vérifier la connexion Internet au premier téléchargement.

## 7. Ordre de lancement à retenir

`Eureka → Student → Reservation → Gateway`

Pour un premier test, lancer une seule instance Student. Ajouter la seconde instance sur `8089` uniquement après validation du fonctionnement de base.
