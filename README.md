# TP 15 — Conteneurisation avec Docker
Projet ma.ens:springdocker — Java 17, Spring Boot 3.2.1, Spring Web, JPA, MySQL, Lombok (dépendance déclarée), Actuator. API de démonstration : catalogue de produits.

## 1. Préparer le JAR
Avec JDK 17 et Maven :
```bash
mvn clean package
```
Le fichier target/springdocker-0.0.1-SNAPSHOT.jar est également fourni : le Dockerfile peut être construit directement sans Maven. Le JAR fourni a été compilé avec ECJ et assemblé au format exécutable Spring Boot.

## 2. Construire l'image et exécuter un conteneur seul
```bash
docker build -t ens/springdocker:1.0 .
docker images
docker run -d -p 8080:8080 --name spring-app -e SPRING_PROFILES_ACTIVE=local ens/springdocker:1.0
docker ps
docker logs -f spring-app
```
Ouvrir http://localhost:8080 et http://localhost:8080/actuator/health. Ctrl+C quitte le suivi des logs.
Le profil local utilise H2 uniquement pour permettre de démarrer le conteneur isolé sans MySQL.
```bash
docker stop spring-app
docker rm spring-app
```

## 3. Lancer Spring Boot et MySQL dans deux conteneurs
```bash
docker compose up -d --build
docker compose ps
docker compose logs -f spring-app
```
Le service MySQL utilise demo_db et le volume mysql-data. L'application utilise le nom DNS mysql-db, pas localhost. Le healthcheck MySQL et depends_on.condition: service_healthy évitent un démarrage prématuré. Les ports hôte 8080 et 3306 doivent être libres. MySQL est exposé uniquement sur 127.0.0.1.
Mot de passe 1234 réservé à l'exercice, configurable avec .env (voir .env.example). Ne pas utiliser cette configuration root en production. Les identifiants MySQL initiaux ne sont pas modifiés automatiquement sur un volume existant.

## 4. Vérifier les données
Ouvrir http://localhost:8080, saisir un produit, puis consulter /api/products. /api/status indique le véritable moteur de base de données.
```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/api/status
curl -X POST http://localhost:8080/api/products -H 'Content-Type: application/json' -d '{"name":"Clavier USB","price":120}'
curl http://localhost:8080/api/products
docker compose down
docker compose up -d
curl http://localhost:8080/api/products
```
Attendre le démarrage de l'application avant chaque requête. Sous PowerShell, utiliser curl.exe ou l'interface web. Les données doivent survivre à down/up. Ne pas faire down -v si l'on souhaite conserver les données. Le script tests/test-compose.sh automatise le contrôle de persistance sur une installation de test dédiée, depuis Bash/WSL.

## 5. Arrêt
```bash
docker compose down
```

## 6. Test local sans Docker
```bash
java -jar target/springdocker-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
```
H2 persiste dans ./data/demo_db.mv.db. Le profil par défaut utilise MySQL, comme demandé.

## Validation dans l'environnement de préparation
Docker et un serveur MySQL ne sont pas installés : le déploiement Docker/MySQL n'a pas été exécuté. La configuration Compose a été analysée comme YAML et les éléments clés ont été vérifiés statiquement. Le JAR Spring Boot fourni a été compilé hors Maven (ECJ) et exécuté avec H2 : démarrage, API, validation des entrées et persistance après redémarrage ont été testés. Voir tests/results.txt. Les captures séparées illustrent les tests réels en profil H2, pas Docker. Le test Compose est fourni pour exécution sur une machine équipée de Docker.
<img width="687" height="429" alt="image" src="https://github.com/user-attachments/assets/6398fdf5-4dac-4b19-905a-2f0427484e3e" />
<img width="669" height="204" alt="image" src="https://github.com/user-attachments/assets/50dadc26-36d7-4e6e-bbde-a137375979fb" />
