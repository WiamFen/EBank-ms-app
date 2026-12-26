# EBank-ms-app — Partie 1 : Architecture Microservices

## 1. Présentation du projet

Cette première partie du projet consiste à développer une application bancaire basée sur une architecture microservices avec Spring Boot et Spring Cloud.

L'application est composée de quatre services indépendants : Customer-Service, EBank-Service, Gateway-Service et Discovery-Service. Les deux premiers assurent la gestion des clients et des comptes bancaires. Le Gateway permet d'accéder aux services à travers un point d'entrée unique, tandis qu'Eureka assure leur découverte.

La communication entre les microservices est réalisée avec OpenFeign. Resilience4J est utilisé pour mettre en place un mécanisme de tolérance aux pannes basé sur le Circuit Breaker et une méthode de fallback.

## 2. Objectifs de la partie 1

Les objectifs définis dans l'énoncé sont les suivants :

- Développer le microservice Customer-Service.
- Développer le microservice EBank-Service.
- Assurer la communication entre les deux services avec OpenFeign.
- Mettre en place la tolérance aux pannes avec Resilience4J et le Circuit Breaker.
- Développer une Gateway pour le routage des requêtes.
- Développer un Discovery Service avec Eureka.
- Tester les services backend avec un client REST, notamment Postman, et avec Swagger UI.

## 3. Architecture du projet (Partie 1)

L'application est organisée en quatre modules indépendants.

| Service | Port | Rôle |
|---|---:|---|
| Customer-Service | 8056 | Gestion des clients |
| EBank-Service | 8057 | Gestion des comptes bancaires |
| Discovery-Service | 8761 | Enregistrement et découverte des services avec Eureka |
| Gateway-Service | 9999 | Point d'entrée et routage des requêtes |

### Architecture partie 1

![Architecture Partie 1](screenshots/Partie1/architecturePartie1.png)


Discovery-Service permet aux services de s'enregistrer auprès d'Eureka. Gateway-Service utilise la découverte des services pour effectuer le routage dynamique. EBank-Service utilise OpenFeign pour récupérer les informations du client associé à un compte bancaire.

## 4. Technologies utilisées

- **Java 21** : langage de programmation.
- **Spring Boot** : création des microservices et des API REST.
- **Spring Web** : développement des contrôleurs REST.
- **Spring Data JPA** : gestion de la persistance des entités.
- **H2 Database** : bases de données en mémoire.
- **Lombok** : réduction du code répétitif des entités Java.
- **Spring Cloud Gateway** : routage des requêtes.
- **Spring Cloud Netflix Eureka** : découverte et enregistrement des services.
- **Spring Cloud OpenFeign** : communication déclarative entre microservices.
- **Resilience4J** : tolérance aux pannes avec le Circuit Breaker et le fallback.
- **Springdoc OpenAPI / Swagger UI** : documentation et test des API REST.
- **Maven** : gestion des dépendances et construction du projet.
- **IntelliJ IDEA** : environnement de développement.

## 5. Étapes de réalisation

### 5.1. Création du projet principal

Le projet principal `EBank-ms-app` a été créé dans IntelliJ IDEA sans dépendances initiales. Les différents services ont ensuite été ajoutés sous forme de modules indépendants afin de séparer les responsabilités de l'application.

### 5.2. Développement de Customer-Service

Customer-Service constitue le premier microservice développé. Il assure la gestion des clients et expose des endpoints REST pour accéder à leurs informations.

Les principales étapes de réalisation sont :

1. Création du module Customer-Service.
2. Création des packages `entities`, `repositories`, `service` et `controller`.
3. Création de l'entité `Customer` avec ses annotations JPA et Lombok.
4. Création de `CustomerRepository`, qui étend `JpaRepository<Customer, Long>`.
5. Développement de la couche service pour regrouper les opérations métier et utiliser le repository.
6. Création de `CustomerRestController` pour exposer les endpoints REST.
7. Initialisation de quelques clients de test au démarrage de l'application.
8. Configuration du port et de la base de données H2 dans `application.properties`.
9. Ajout de la dépendance de documentation API afin d'utiliser Swagger UI.

Le service utilise une base H2 en mémoire nommée `customer-db` et fonctionne sur le port `8056`.

Principaux endpoints :

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/customers` | Récupérer la liste des clients, si cet endpoint est exposé |
| GET | `/customers/{id}` | Récupérer un client par son identifiant |

### 5.3. Développement d'EBank-Service

Le deuxième module, EBank-Service, assure la gestion des comptes bancaires.

Les étapes de réalisation reprennent l'organisation en couches appliquée au premier service :

1. Création du module EBank-Service.
2. Création des packages nécessaires, notamment `entities`, `repositories`, `service` et `controller`.
3. Création de l'entité `BankAccount` et de ses attributs.
4. Création de `BankAccountRepository` pour accéder aux comptes bancaires.
5. Développement de la couche service pour gérer les opérations sur les comptes.
6. Création du contrôleur REST pour exposer les endpoints.
7. Initialisation de données de test et configuration de la base H2.
8. Configuration du port `8057` et ajout des dépendances nécessaires.

Une classe `Customer` est également créée dans le package `model` d'EBank-Service. Contrairement à l'entité `Customer` de Customer-Service, cette classe représente les informations du client reçues à distance. Elle n'est pas une entité JPA et ne correspond pas à une table de la base de données d'EBank-Service.

L'objet client est associé à `BankAccount` pour pouvoir retourner les informations du client avec celles du compte. L'annotation `@Transient` permet à JPA d'ignorer cet attribut lors de la persistance de l'entité bancaire.

Le service utilise une base H2 en mémoire nommée `accounts-db`.

Principales opérations :

- Récupération de la liste des comptes bancaires, si l'endpoint correspondant est exposé.
- Recherche d'un compte par son identifiant.
- Création et enregistrement d'un compte bancaire.
- Récupération des informations du client associé au compte grâce à OpenFeign.

### 5.4. Création de Gateway-Service et configuration du routage statique

Gateway-Service a été créé pour fournir un point d'entrée unique vers les microservices.

Dans un premier temps, le routage statique a été configuré dans `application.yml`. Chaque route possède un identifiant, une URI de destination et un prédicat `Path`.

Les routes initiales redirigent les requêtes vers les services correspondants :

- `/customers/**` vers Customer-Service sur le port `8056`.
- `/accounts/**` vers EBank-Service sur le port `8057`.

Cette première configuration utilise directement les adresses des services. Elle constitue donc un routage statique.

### 5.5. Création de Discovery-Service avec Eureka

Afin de permettre la découverte dynamique des services, un quatrième module, Discovery-Service, a été ajouté.

Le serveur Eureka est activé avec `@EnableEurekaServer`. Sa configuration principale dans `application.properties` est la suivante :

```properties
spring.application.name=discovery-service
server.port=8761
eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
```

Les propriétés `register-with-eureka=false` et `fetch-registry=false` indiquent que le serveur Eureka ne s'enregistre pas lui-même comme client et ne récupère pas le registre comme le ferait un client Eureka.

Les services Customer-Service, EBank-Service et Gateway-Service sont ensuite configurés pour utiliser Eureka. La découverte doit être activée et l'adresse du serveur Eureka doit être renseignée dans leur configuration.

Le tableau de bord est accessible à l'adresse :

`http://localhost:8761`

Il permet de vérifier l'enregistrement des services dans le registre Eureka.

### 5.6. Mise en place du routage dynamique

Après la configuration du Discovery Service, le routage dynamique a été mis en place dans Gateway-Service.

La configuration des routes statiques a été commentée pour utiliser la découverte des services enregistrés dans Eureka. Une instance de `DiscoveryClientRouteDefinitionLocator` est déclarée dans la classe principale de Gateway-Service :

```java
@Bean
DiscoveryClientRouteDefinitionLocator routes(
        ReactiveDiscoveryClient rdc,
        DiscoveryLocatorProperties dp) {
    return new DiscoveryClientRouteDefinitionLocator(rdc, dp);
}
```

Le mécanisme de découverte permet alors à la Gateway de créer des routes à partir des services enregistrés. Les noms de services sont utilisés dans les URL, par exemple :

- `http://localhost:9999/CUSTOMER-SERVICE/customers/1`
- `http://localhost:9999/EBANK-SERVICE/accounts/{id}`

Cette configuration évite de dépendre uniquement de routes écrites manuellement vers des adresses fixes.

### 5.7. Communication entre microservices avec OpenFeign

OpenFeign a été ajouté à EBank-Service pour permettre à ce dernier d'appeler Customer-Service sans construire manuellement les requêtes HTTP.

Une interface `CustomerRestClient` a été créée dans le package `feign`. Elle déclare l'appel vers l'endpoint de récupération d'un client :

```java
@FeignClient(name = "customer-service")
public interface CustomerRestClient {

    @GetMapping("/customers/{id}")
    Customer getCustomerById(@PathVariable Long id);
}
```

Le nom logique `customer-service` permet à OpenFeign de localiser le service à l'aide du mécanisme de découverte configuré.

La fonctionnalité OpenFeign est activée dans l'application EBank-Service avec `@EnableFeignClients`.

Lorsqu'un compte bancaire est récupéré, la couche service peut appeler `CustomerRestClient` pour obtenir les informations du client associé et les inclure dans la réponse.

Cette communication conserve la séparation des responsabilités : Customer-Service gère les clients, tandis qu'EBank-Service gère les comptes bancaires.

### 5.8. Mise en place de Resilience4J

Resilience4J a été ajouté à EBank-Service pour améliorer la tolérance aux pannes lors des appels vers Customer-Service.

Le Circuit Breaker vise à limiter les appels vers un service qui rencontre des défaillances. Une méthode de fallback a également été définie pour fournir des informations par défaut lorsque les conditions de repli sont réunies.

Exemple de la méthode déclarée dans `CustomerRestClient` :

```java
@FeignClient(name = "customer-service")
public interface CustomerRestClient {

    @GetMapping("/customers/{id}")
    @CircuitBreaker(
        name = "customerService",
        fallbackMethod = "getDefaultCustomer"
    )
    Customer getCustomerById(@PathVariable Long id);

    default Customer getDefaultCustomer(Long id, Exception e) {
        return new Customer(id, "NoName", "NoEmail");
    }
}
```

En cas d'échec couvert par le mécanisme de repli, la méthode retourne un objet `Customer` avec les valeurs `NoName` et `NoEmail`.

Le comportement effectif dépend de la configuration et de l'intégration de Resilience4J. Le fallback doit donc être vérifié en provoquant une indisponibilité de Customer-Service et en contrôlant la réponse d'un endpoint d'EBank-Service qui appelle réellement `CustomerRestClient`.

## 6. Configuration et lancement de l'application

Les quatre applications doivent être lancées séparément dans IntelliJ IDEA.

Ordre de démarrage recommandé :

1. **Discovery-Service** : port `8761`.
2. **Customer-Service** : port `8056`.
3. **EBank-Service** : port `8057`.
4. **Gateway-Service** : port `9999`.

Après le démarrage, il faut vérifier que les services apparaissent dans le tableau de bord Eureka avant de tester le routage dynamique.

Les bases de données H2 sont configurées en mémoire. Les données de test peuvent donc être réinitialisées lors du redémarrage des applications.

## 7. Tests et résultats

Les tests suivants permettent de vérifier le fonctionnement des différents composants. Les captures d'écran correspondantes sont regroupées dans le dossier `screenshots/`.

### 7.1. Tests du routage statique

#### Routage vers EBank-Service

URL : `http://localhost:9999/accounts`

![Test du routage statique vers EBank-Service](screenshots/Partie1/gateway-static-accounts.png)

#### Routage vers Customer-Service

URL : `http://localhost:9999/customers`

![Test du routage statique vers Customer-Service](screenshots/Partie1/gateway-static-customers.png)

### 7.2. Découverte des services avec Eureka

URL : `http://localhost:8761`

Cette capture permet de vérifier l'enregistrement des microservices et du Gateway dans le registre Eureka.

![Tableau de bord Eureka](screenshots/Partie1/eureka-dashboard.png)

### 7.3. Tests du routage dynamique

#### Accès à Customer-Service

URL : `http://localhost:9999/CUSTOMER-SERVICE/customers/1`

![Test du routage dynamique vers Customer-Service](screenshots/Partie1/gateway-dynamic-customer.png)

#### Accès à EBank-Service

URL : `http://localhost:9999/EBANK-SERVICE/accounts/{id}`

![Test du routage dynamique vers EBank-Service](screenshots/Partie1/gateway-dynamic-account.png)

### 7.4. Tests directs de Customer-Service

#### Liste des clients

URL : `http://localhost:8056/customers`

![Liste des clients](screenshots/Partie1/customers.png)

#### Recherche d'un client par identifiant

URL : `http://localhost:8056/customers/1`

![Recherche d'un client par identifiant](screenshots/Partie1/customer-by-id.png)

### 7.5. Tests directs d'EBank-Service

#### Liste des comptes bancaires

URL : `http://localhost:8057/accounts`

![Liste des comptes bancaires](screenshots/Partie1/ebank-all-accounts.png)

#### Recherche d'un compte bancaire par identifiant

URL : `http://localhost:8057/accounts/{id}`

![Recherche d'un compte bancaire par identifiant](screenshots/Partie1/ebank-account-by-id.png)

L'identifiant présenté doit correspondre à un compte existant dans les données de test.

### 7.6. Vérification de la communication avec OpenFeign

URL : `http://localhost:9999/EBANK-SERVICE/accounts/{id}`

Cette requête permet de vérifier la récupération d'un compte bancaire et, si l'appel OpenFeign est exécuté par la couche service, l'affichage des informations du client associé.

![Communication OpenFeign et informations du client](screenshots/Partie1/openfeign-customer-info.png)

### 7.7. Vérification du fallback Resilience4J

URL : `http://localhost:9999/EBANK-SERVICE/accounts/{id}`

Pour ce test, Customer-Service est arrêté temporairement tandis qu'EBank-Service, Gateway-Service et Discovery-Service restent démarrés.

L'objectif est de vérifier que l'appel vers Customer-Service est géré par le mécanisme de tolérance aux pannes et que les informations par défaut, notamment `NoName` et `NoEmail`, sont retournées lorsque le fallback est effectivement déclenché.

![Test du fallback Resilience4J](screenshots/Partie1/resilience4j-fallback.png)

### 7.8. Documentation des API avec Swagger UI

#### Customer-Service

URL : `http://localhost:8056/swagger-ui/index.html`

![Documentation Swagger UI de Customer-Service](screenshots/Partie1/customer-swagger.png)

#### EBank-Service

URL : `http://localhost:8057/swagger-ui/index.html`

![Documentation Swagger UI d'EBank-Service](screenshots/Partie1/ebank-swagger.png)

Swagger UI permet de consulter les endpoints disponibles et, selon leur configuration, d'exécuter directement des requêtes sur les API REST.

## 8. Historique des commits

Les principales étapes de réalisation sont retracées dans l'historique Git :

1. `Initial commit: Initialize the project and create the customer-service module.`
2. `Implement customer service`
3. `Implement EBank service`
4. `Implement gateway service with routing configuration`
5. `Implement discovery service`
6. `Implement dynamic gateway routing and OpenFeign client`
7. `Integrate OpenFeign client into EBank service`
8. `Add Resilience4j circuit breaker with fallback for Customer service`
9. `Add screenshots of microservices tests`

## 9. Conclusion

Cette première partie a permis de mettre en place une architecture microservices pour une application bancaire. Customer-Service et EBank-Service assurent la séparation des responsabilités métier, tandis que Gateway-Service fournit un point d'entrée commun et que Discovery-Service facilite la découverte des services.

OpenFeign permet la communication entre les microservices, et Resilience4J apporte un mécanisme destiné à gérer les défaillances des appels distants. Enfin, les tests REST et la documentation Swagger UI permettent de vérifier et d'explorer les API développées.

Cette architecture constitue une base pour la suite du projet, qui pourra compléter les fonctionnalités métier et approfondir les mécanismes de résilience et de validation.



---

# Partie 2 : Agent IA et intégration MCP

## 10. Présentation de la partie 2

Cette deuxième partie consiste à enrichir l'application E-Bank en intégrant un agent intelligent basé sur Spring AI. L'objectif est de permettre aux utilisateurs d'interagir avec les fonctionnalités bancaires à travers une interface conversationnelle.

L'agent IA utilise les fonctionnalités exposées par les microservices Customer-Service et EBank-Service via le protocole MCP (Model Context Protocol).

Le chatbot peut ainsi accéder aux outils disponibles pour récupérer les informations des clients et de leurs comptes bancaires.

Trois modes d'interaction sont prévus : un client REST pour tester l'agent, un bot Telegram et un bot Discord.

## 11. Objectifs de la partie 2

Les objectifs de cette partie sont les suivants :

- Développer un agent IA basé sur Spring AI.
- Exposer les fonctionnalités de Customer-Service via MCP.
- Exposer les fonctionnalités d'EBank-Service via MCP.
- Connecter les outils MCP à l'agent IA.
- Tester les fonctionnalités des microservices avec un MCP Client.
- Permettre à l'agent IA de communiquer avec les microservices à travers MCP.
- Tester l'agent IA avec un client REST.
- Intégrer un chatbot Telegram.
- Intégrer un chatbot Discord.

## 12. Architecture du projet (Partie 2)

La deuxième partie introduit un nouveau microservice nommé EBank-Bot-Service, responsable de l'intégration de l'agent IA.

Ce service utilise Spring AI pour communiquer avec le modèle de langage OpenAI et MCP pour accéder aux fonctionnalités exposées par les microservices existants.

### Architecture partie 2

![Architecture Partie 2](screenshots/Partie2/architecturePartie2.png)

L'architecture repose sur les composants suivants :

- **EBank-Bot-Service :** microservice responsable de l'agent IA et de la gestion des interactions conversationnelles.
- **Spring AI :** framework utilisé pour intégrer le modèle de langage et gérer les interactions avec l'agent.
- **OpenAI :** modèle de langage utilisé pour comprendre les messages et générer les réponses.
- **MCP Client :** composant permettant à l'agent IA de découvrir et d'utiliser les outils exposés par les microservices.
- **Customer-Service :** expose les fonctionnalités relatives à la gestion des clients via MCP.
- **EBank-Service :** expose les fonctionnalités relatives aux comptes bancaires via MCP.
- **Telegram Bot :** permet aux utilisateurs d'interagir avec l'agent IA depuis Telegram.
- **Discord Bot :** fournit une autre interface conversationnelle pour accéder à l'agent.

Les microservices existants conservent leurs responsabilités métier. EBank-Bot-Service constitue une couche supplémentaire permettant d'accéder à leurs fonctionnalités à travers une interface conversationnelle.

## 13. Technologies utilisées

- **Spring AI :** intégration de l'intelligence artificielle dans l'application Spring Boot.
- **OpenAI :** modèle de langage utilisé par l'agent IA.
- **MCP (Model Context Protocol) :** protocole permettant d'exposer et d'utiliser les fonctionnalités des microservices sous forme d'outils.
- **MCP Client :** connexion aux outils MCP disponibles.
- **Telegram Bot API :** intégration du chatbot Telegram.
- **Discord Bot :** intégration du chatbot Discord.
- **Spring Boot :** développement du microservice EBank-Bot-Service.
- **Java 21 :** langage de programmation.
- **Maven :** gestion des dépendances et construction du projet.

## 14. Étapes de réalisation

### 14.1. Création d'EBank-Bot-Service

Un nouveau module Spring Boot nommé `ebank-bot-service` a été ajouté au projet.

Ce microservice constitue le point central de l'intégration de l'agent IA. Il est chargé de recevoir les messages des différents clients conversationnels, de les transmettre à l'agent et de retourner les réponses générées.

### 14.2. Intégration de Spring AI et OpenAI

Spring AI a été intégré afin de permettre à l'application de communiquer avec le modèle de langage OpenAI.

L'agent IA utilise les capacités du modèle pour comprendre les messages de l'utilisateur et déterminer les fonctionnalités nécessaires pour répondre aux demandes.

La clé API OpenAI est configurée séparément dans l'environnement d'exécution et ne doit pas être enregistrée dans le dépôt Git.

### 14.3. Exposition des fonctionnalités de Customer-Service via MCP

Les fonctionnalités de Customer-Service ont été exposées sous forme d'outils MCP.

Cette intégration permet à l'agent IA d'accéder aux opérations relatives aux clients sans modifier la responsabilité principale du microservice.

### 14.4. Exposition des fonctionnalités d'EBank-Service via MCP

Les fonctionnalités d'EBank-Service ont également été exposées via MCP.

L'agent IA peut ainsi utiliser les outils disponibles pour accéder aux informations relatives aux comptes bancaires.

### 14.5. Intégration du MCP Client dans l'agent IA

Le MCP Client permet à l'agent IA de communiquer avec les serveurs MCP exposés par les microservices.

Grâce à cette intégration, l'agent peut utiliser les outils disponibles en fonction de la demande de l'utilisateur.

### 14.6. Intégration du chatbot Telegram

Un bot Telegram a été intégré à EBank-Bot-Service.

Il permet aux utilisateurs d'envoyer des messages à l'agent IA et de recevoir ses réponses directement depuis Telegram.

### 14.7. Intégration du chatbot Discord

Un bot Discord a également été intégré à EBank-Bot-Service.

Il permet d'interagir avec le même agent IA depuis Discord et d'accéder aux fonctionnalités bancaires exposées via MCP.

## 15. Tests et résultats

Les tests de cette partie permettent de vérifier le fonctionnement de l'agent IA, la communication MCP et l'intégration des différents clients conversationnels.

Les captures correspondantes sont regroupées dans le dossier `screenshots/Partie2/`.

### 15.1. Test de l'agent IA avec un client REST

![Test de l'agent IA avec REST Client](screenshots/Partie2/agent-rest-client.png)

### 15.2. Test des outils MCP de Customer-Service

![Test des outils MCP Customer-Service](screenshots/Partie2/mcp-customer-service.png)

### 15.3. Test des outils MCP d'EBank-Service

![Test des outils MCP EBank-Service](screenshots/Partie2/mcp-ebank-service.png)

### 15.4. Test du chatbot Telegram

![Test du chatbot Telegram](screenshots/Partie2/telegram-bot.png)

### 15.5. Test du chatbot Discord

![Test du chatbot Discord](screenshots/Partie2/discord-bot.png)

## 16. Historique des commits de la partie 2

Les principales étapes de réalisation de cette partie sont retracées dans l'historique Git :

1. `Initialize Part 2: add ebank-bot service`
2. `Expose customer service tools via MCP and integrate them into AI agent`
3. `Expose EBank service tools via MCP and integrate them into AI agent`
4. `Integrate Discord and Telegram bots with AI agent`

## 17. Conclusion de la partie 2

Cette deuxième partie a permis d'enrichir l'application E-Bank avec un agent IA basé sur Spring AI.

L'utilisation de MCP permet à l'agent d'accéder aux fonctionnalités des microservices existants sans remettre en cause leur séparation des responsabilités.

L'intégration de Telegram et Discord offre plusieurs moyens d'interagir avec l'application bancaire à travers une interface conversationnelle.

Cette évolution constitue une nouvelle étape dans le développement de l'application et prépare l'intégration d'une interface frontend permettant aux utilisateurs d'accéder directement aux fonctionnalités de la plateforme.

# Partie 3 : Gestion des demandes de crédit, sécurité et intégration Telegram

## 18. Présentation de la partie 3

Cette troisième partie enrichit l'application E-Bank avec un système de gestion des demandes de crédit. Elle introduit un nouveau microservice, `credit-service`, chargé de gérer les demandes déposées par les clients et les décisions prises par les conseillers.

La sécurité des opérations est assurée par Keycloak, qui permet l'authentification des utilisateurs et la gestion des rôles. Kafka est utilisé pour la publication des événements liés aux demandes de crédit, avec un mécanisme Outbox pour assurer leur publication après l'enregistrement en base de données.

Enfin, cette partie étend l'intégration Telegram en permettant de lier un compte Telegram à un compte bancaire authentifié et d'exposer des fonctionnalités dédiées via MCP.

## 19. Objectifs de la partie 3

Les objectifs de cette partie sont les suivants :

- Développer le microservice `credit-service`.
- Permettre aux clients de déposer des demandes de crédit.
- Permettre aux conseillers de consulter les demandes et de les accepter ou de les refuser avec un motif.
- Mettre en place l'authentification et le contrôle d'accès avec Keycloak.
- Séparer les autorisations selon les rôles des utilisateurs.
- Publier les événements liés aux demandes de crédit à travers Kafka.
- Mettre en place le mécanisme Outbox pour gérer la publication des événements.
- Permettre la liaison entre un compte bancaire et un compte Telegram.
- Exposer les fonctionnalités de liaison et de gestion des crédits via MCP.

## 20. Architecture du projet (Partie 3)

Cette partie introduit deux nouveaux composants principaux : `credit-service` et l'infrastructure Kafka/Keycloak.

### Composants ajoutés

| Composant | Port | Rôle |
|---|---:|---|
| Credit-Service | 8059 | Gestion des demandes de crédit et des décisions |
| Keycloak | 8081 | Authentification et gestion des rôles |
| Kafka | 9092 | Transport des événements liés aux crédits |

Le microservice `credit-service` communique avec Keycloak pour vérifier les jetons JWT et contrôler les autorisations des utilisateurs. Il utilise également Kafka pour publier les événements métier liés aux demandes de crédit.

Le mécanisme Outbox permet d'enregistrer les événements dans la base de données avant leur publication vers Kafka.

L'intégration MCP permet au bot Telegram d'accéder aux fonctionnalités de liaison de compte et aux opérations liées aux demandes de crédit.

## 21. Technologies utilisées

- **Spring Boot** : développement du microservice Credit-Service.
- **Spring Web** : création des API REST.
- **Spring Data JPA** : gestion de la persistance des demandes et des événements.
- **H2 Database** : stockage des données du microservice.
- **Spring Security** : sécurisation des endpoints.
- **OAuth2 Resource Server** : validation des jetons JWT.
- **Keycloak** : gestion de l'authentification et des rôles.
- **Apache Kafka** : transmission des événements métier.
- **Outbox Pattern** : gestion fiable de la publication des événements.
- **MCP (Model Context Protocol)** : exposition des fonctionnalités du service au bot.
- **Swagger UI / OpenAPI** : documentation des API REST.
- **Maven** : gestion des dépendances et exécution des tests.
- **Java 21** : langage de programmation.

## 22. Étapes de réalisation

### 22.1. Création du microservice Credit-Service

Un nouveau module Spring Boot nommé `credit-service` a été ajouté au projet.

Ce microservice est responsable de la gestion des demandes de crédit. Son organisation reprend une architecture en couches, avec des packages dédiés aux entités, repositories, services, contrôleurs, configurations et DTO.

Les principales entités développées sont :

- `CreditRequest` : représente une demande de crédit.
- `CreditStatus` : définit les différents états d'une demande.
- `CreditChannel` : identifie le canal utilisé pour déposer une demande.

Les opérations métier sont regroupées dans `CreditService`, tandis que `CreditController` expose les endpoints REST.

Les demandes sont validées avant leur enregistrement. Le service prend notamment en compte les limites définies pour le montant et la durée du crédit.

### 22.2. Gestion des demandes et des décisions

Le service permet aux clients de déposer une demande de crédit et de consulter leurs propres demandes.

Les conseillers disposent de fonctionnalités supplémentaires pour consulter les demandes et prendre une décision.

Les opérations principales sont :

- Création d'une demande de crédit.
- Consultation des demandes du client connecté.
- Consultation des demandes par le conseiller.
- Consultation du tableau de bord des demandes.
- Acceptation ou refus d'une demande avec un motif.
- Consultation d'une demande selon les droits de l'utilisateur.

Le contrôle d'accès distingue les clients des conseillers afin que chaque utilisateur puisse accéder uniquement aux opérations autorisées par son rôle.

### 22.3. Mise en place de Keycloak

Keycloak a été ajouté à l'infrastructure du projet afin de gérer l'authentification et les rôles des utilisateurs.

Le serveur est accessible à l'adresse :

`http://localhost:8081`

La configuration utilise un realm nommé `ebank`.

Les rôles applicatifs permettent de distinguer les deux catégories d'utilisateurs :

- `CLIENT` : utilisateur pouvant déposer et consulter ses propres demandes.
- `CONSEILLER` : utilisateur pouvant consulter les demandes et prendre des décisions.

Le microservice `credit-service` est configuré comme OAuth2 Resource Server. Il récupère et valide les jetons JWT émis par Keycloak.

Les rôles présents dans le jeton sont ensuite utilisés par Spring Security pour autoriser ou refuser l'accès aux endpoints.

### 22.4. Mise en place de Kafka et du mécanisme Outbox

Kafka a été ajouté à l'infrastructure pour permettre la transmission des événements liés aux opérations de crédit.

Lorsqu'une demande est créée ou lorsqu'une décision est prise, un événement métier correspondant est préparé.

Pour gérer la publication des événements, le mécanisme Outbox a été mis en place.

Le principe consiste à enregistrer l'événement dans la base de données au moment de l'opération métier, puis à le publier vers Kafka après la validation de la transaction.

Les principales classes développées comprennent :

- `OutboxEvent` : représente un événement en attente de publication.
- `OutboxEventRepository` : permet d'accéder aux événements enregistrés.
- `OutboxService` : gère la publication des événements.
- `CreditEvent` : représente les données d'un événement métier.
- `Topics` : centralise les noms des topics Kafka.

Cette organisation permet de limiter le risque de perdre un événement lorsque la publication vers Kafka échoue temporairement.

### 22.5. Liaison d'un compte Telegram

L'intégration Telegram a été étendue afin de permettre à un utilisateur authentifié de lier son compte Telegram à son compte bancaire.

Le service utilise un mécanisme de code de liaison temporaire.

Les principales classes ajoutées sont :

- `TelegramLink` : représente la liaison entre un utilisateur et un compte Telegram.
- `TelegramLinkCode` : représente un code temporaire de liaison.
- `TelegramLinkService` : gère la génération et la validation des codes.
- `TelegramLinkController` : expose les endpoints REST nécessaires à la liaison et à la consultation de son état.

Cette fonctionnalité permet d'associer les interactions Telegram à un utilisateur identifié de l'application.

### 22.6. Exposition des fonctionnalités via MCP

Des outils MCP ont été ajoutés dans `credit-service` pour permettre au bot Telegram d'accéder aux fonctionnalités du service.

Les fonctionnalités exposées concernent notamment :

- La liaison d'un compte Telegram.
- La vérification de l'état de liaison.
- Les opérations liées aux demandes de crédit.
- Le suivi des demandes lorsque les outils correspondants sont disponibles.

La communication entre le bot et les outils MCP est protégée par un mécanisme de vérification de signature HMAC.

Les classes `HmacSigner` et `BotSignatureVerifier` participent à la signature et à la vérification des requêtes.

## 23. Tests et résultats

Les tests et les captures de cette partie sont regroupés dans le dossier `screenshots/Partie3/`.

### 23.1. Tests Maven de Credit-Service

Les tests unitaires du microservice ont été exécutés avec Maven.

Commande utilisée :

```powershell
.\credit-service\mvnw.cmd -f .\credit-service\pom.xml clean test
```

La capture présente le résultat de l'exécution des tests Maven.

![Résultat des tests Maven de Credit-Service](screenshots/Partie3/01-credit-service-tests.png)

### 23.2. Structure du microservice Credit-Service

La structure du code source permet de visualiser l'organisation des packages et les différentes couches du microservice.

![Structure de Credit-Service](screenshots/Partie3/02-credit-service-structure.png)

### 23.3. Documentation des API avec Swagger UI

Swagger UI permet de consulter les endpoints exposés par `credit-service` ainsi que les modèles de données utilisés par les API.

URL :

`http://localhost:8059/swagger-ui/index.html`

#### Credit Controller

![Documentation Swagger du Credit Controller](screenshots/Partie3/03-swagger-credit-controller.png)

#### Telegram Link Controller

![Documentation Swagger du Telegram Link Controller](screenshots/Partie3/04-swagger-telegram-link-controller.png)

#### Schémas des données

![Schémas OpenAPI de Credit-Service](screenshots/Partie3/05-swagger-schemas.png)

### 23.4. Configuration de Keycloak

Le serveur Keycloak est accessible à l'adresse :

`http://localhost:8081`

L'accès à la console d'administration est effectué avec le compte administrateur configuré pour l'environnement local.

#### Accès à Keycloak

![Page de connexion à Keycloak](screenshots/Partie3/06-keycloak-login.png)

#### Console d'administration

![Console d'administration Keycloak](screenshots/Partie3/07-keycloak-admin-console.png)

#### Realm EBank

Le realm `ebank` est utilisé pour la configuration des utilisateurs et des rôles de l'application.

![Realm EBank dans Keycloak](screenshots/Partie3/08-keycloak-ebank-realm.png)

#### Gestion des rôles

Les rôles applicatifs sont configurés dans le realm `ebank`.

![Rôles du realm EBank](screenshots/Partie3/09-keycloak-roles.png)

#### Utilisateurs associés aux rôles

Les captures suivantes présentent les utilisateurs associés aux rôles dans Keycloak.

![Utilisateurs associés au rôle CLIENT](screenshots/Partie3/10-keycloak-role-users-1.png)

![Utilisateurs associés au rôle CONSEILLER](screenshots/Partie3/11-keycloak-role-users-2.png)

## 24. Conclusion de la partie 3

Cette troisième partie a permis d'ajouter un système de gestion des demandes de crédit à l'application E-Bank.

Le nouveau microservice `credit-service` prend en charge la création et la gestion des demandes, ainsi que les décisions des conseillers. Keycloak assure l'authentification et la gestion des autorisations selon les rôles des utilisateurs.

L'intégration de Kafka et du mécanisme Outbox prépare la transmission des événements métier. Enfin, l'extension de MCP permet de connecter les fonctionnalités de crédit au bot Telegram et de mettre en place la liaison des comptes.

Cette évolution complète les fonctionnalités backend de l'application et prépare les prochaines étapes du projet.

---

# Partie 4 : Gestion des notifications avec Kafka

## 25. Présentation de la partie 4

Cette quatrième partie consiste à mettre en place un système de notifications pour compléter le processus de gestion des demandes de crédit.

Un nouveau microservice nommé `notification-service` a été développé. Son rôle est de recevoir les événements publiés par `credit-service` à travers Apache Kafka, puis de les transformer en notifications enregistrées dans sa propre base de données.

Lorsqu'un conseiller accepte ou refuse une demande de crédit, un événement est publié sur le topic Kafka `credit.decided`. Le microservice de notification consomme cet événement et crée une notification destinée à l'utilisateur concerné.

Le client peut ensuite consulter ses notifications, vérifier leur état de lecture et connaître le nombre de notifications non lues.

## 26. Objectifs de la partie 4

Les objectifs de cette partie sont les suivants :

- Développer le microservice `notification-service`.
- Mettre en place un consommateur Kafka pour recevoir les événements liés aux décisions de crédit.
- Exploiter les événements publiés sur le topic `credit.decided`.
- Enregistrer les notifications dans une base de données dédiée.
- Permettre à un utilisateur de consulter ses notifications.
- Permettre de marquer une notification comme lue.
- Fournir le nombre de notifications non lues.
- Tester le fonctionnement du consommateur Kafka et des endpoints REST.

## 27. Architecture du projet (Partie 4)

Cette partie introduit un nouveau microservice qui complète le fonctionnement de `credit-service`.

| Composant | Port | Rôle |
|---|---:|---|
| Credit-Service | 8059 | Gestion des demandes et publication des événements de décision |
| Kafka | 9092 | Transport des événements métier |
| Notification-Service | 8060 (interne) / 8061 (hôte) | Consommation des événements et gestion des notifications |

Le fonctionnement repose sur le principe suivant :

1. Un client dépose une demande de crédit.
2. Un conseiller accepte ou refuse cette demande.
3. `credit-service` enregistre la décision et publie un événement sur Kafka.
4. `notification-service` consomme l'événement depuis le topic `credit.decided`.
5. Une notification est créée et enregistrée dans la base de données du service.
6. Le client authentifié peut consulter ses notifications à travers les API REST.

Le consommateur Kafka utilise une configuration adaptée à l'exécution dans Docker. Il communique avec le broker à travers le listener interne `kafka:29092`, tandis que Kafka reste accessible depuis la machine hôte sur le port `9092`.

## 28. Technologies utilisées

- **Spring Boot** : développement du microservice Notification-Service.
- **Spring Web** : exposition des API REST.
- **Spring Data JPA** : gestion de la persistance des notifications.
- **H2 Database** : stockage des notifications.
- **Apache Kafka** : transmission des événements de décision.
- **Spring Kafka** : configuration du producteur et du consommateur Kafka.
- **Spring Security** : sécurisation des endpoints.
- **OAuth2 Resource Server** : validation des jetons JWT.
- **Keycloak** : authentification et gestion des rôles.
- **Docker** : conteneurisation et exécution des composants de l'infrastructure.
- **Swagger UI / OpenAPI** : documentation et consultation des API REST.
- **Maven** : gestion des dépendances et exécution des tests.
- **Java 21** : langage de programmation.

## 29. Étapes de réalisation

### 29.1. Création du microservice Notification-Service

Un nouveau module Spring Boot nommé `notification-service` a été ajouté au projet.

Ce microservice possède une organisation en couches permettant de séparer les responsabilités liées à la réception des événements, à la gestion des notifications et à l'accès aux données.

Les principales classes développées sont :

- `Notification` : représente une notification enregistrée en base de données.
- `NotificationRepository` : assure l'accès aux notifications avec Spring Data JPA.
- `NotificationService` : regroupe la logique métier de création et de consultation des notifications.
- `NotificationController` : expose les endpoints REST destinés aux utilisateurs.
- `NotificationServiceApplication` : classe principale de démarrage du microservice.

Le service utilise une base de données H2 dédiée, configurée avec une persistance sur fichier.

### 29.2. Configuration du consommateur Kafka

Le microservice utilise Spring Kafka pour recevoir les événements publiés par `credit-service`.

Un listener nommé `DecisionEventListener` a été développé pour écouter le topic :

`credit.decided`

La classe `CreditEvent` permet de représenter les informations reçues dans l'événement.

Lorsqu'un événement de décision est consommé, le listener transmet les informations nécessaires à la couche métier afin de créer une notification associée à l'utilisateur concerné.

La configuration Kafka définit notamment :

- L'adresse du broker Kafka.
- Le groupe de consommateurs `notification-service`.
- Les désérialiseurs des clés et des valeurs.
- La stratégie de lecture des messages lors du démarrage du consommateur.

### 29.3. Gestion des notifications

La couche `NotificationService` prend en charge les opérations liées aux notifications.

Elle permet notamment :

- D'enregistrer une nouvelle notification à partir d'un événement consommé.
- De récupérer les notifications associées à l'utilisateur connecté.
- De mettre à jour l'état de lecture d'une notification.
- De calculer le nombre de notifications non lues.

Les notifications sont stockées dans la base de données propre à `notification-service`, indépendamment de celle de `credit-service`.

### 29.4. Développement des API REST

La classe `NotificationController` expose les endpoints permettant aux utilisateurs de consulter et de gérer leurs notifications.

Les principales opérations sont les suivantes :

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/notifications/my` | Récupérer les notifications de l'utilisateur connecté |
| GET | `/notifications/my/unread-count` | Consulter le nombre de notifications non lues |
| PUT | `/notifications/{id}/read` | Marquer une notification comme lue |

Les endpoints sont protégés par Spring Security. L'accès aux notifications est limité à l'utilisateur authentifié concerné.

Une classe `SecurityConfig` assure la configuration de la sécurité et la validation des jetons JWT émis par Keycloak.

### 29.5. Configuration de l'infrastructure Docker

Le microservice a été intégré à l'infrastructure Docker définie dans `infra/docker-compose.yml`.

Les services Kafka, Keycloak et Notification-Service peuvent ainsi être démarrés ensemble avec Docker Compose.

Le port interne `8060` de Notification-Service est exposé sur le port `8061` de la machine hôte, afin d'éviter le conflit avec le port local déjà utilisé.

La communication entre les conteneurs utilise le réseau Docker. Le consommateur Kafka se connecte au broker à travers l'adresse `kafka:29092`.

La commande utilisée pour construire et démarrer les services est :

```powershell
docker compose -f .\infra\docker-compose.yml up -d --build
```

L'état des conteneurs peut être vérifié avec :

```powershell
docker compose -f .\infra\docker-compose.yml ps
```

Les logs du microservice permettent de suivre son démarrage et l'activité du consommateur Kafka :

```powershell
docker compose -f .\infra\docker-compose.yml logs -f notification-service
```

## 30. Tests et résultats

Les captures d'écran de cette partie sont regroupées dans le dossier `screenshots/Partie4/`.

### 30.1. Tests Maven de Notification-Service

Les tests du microservice ont été exécutés avec Maven afin de vérifier les fonctionnalités couvertes par les tests unitaires.

Commande utilisée :

```powershell
.\notification-service\mvnw.cmd -f .\notification-service\pom.xml clean test
```

![Résultat des tests Maven de Notification-Service](screenshots/Partie4/01-notification-service-tests.png)

### 30.2. Structure du microservice Notification-Service

La structure du projet présente les packages et les classes développés pour la gestion des notifications, la consommation Kafka, la sécurité et la persistance des données.

![Structure de Notification-Service](screenshots/Partie4/02-notification-service-structure.png)

### 30.3. Documentation des API avec Swagger UI

La documentation des endpoints REST est accessible à l'adresse :

`http://localhost:8061/swagger-ui/index.html`

Elle permet de consulter les opérations disponibles dans `NotificationController` et les modèles de données associés.

![Documentation Swagger du Notification Controller](screenshots/Partie4/03-notification-service-controller.png)

### 30.4. Vérification des logs du consommateur Kafka

Les logs du conteneur Notification-Service permettent de suivre le démarrage du microservice et l'activité du consommateur Kafka.

Ils sont consultés avec la commande :

```powershell
docker compose -f .\infra\docker-compose.yml logs -f notification-service
```

![Logs du consommateur Kafka](screenshots/Partie4/04-kafka-consumer-logs.png)

### 30.5. Résultats des notifications

Cette capture présente le résultat de la consultation des notifications à travers l'API REST. Elle permet de visualiser les notifications retournées par le microservice après leur enregistrement.

![Résultats des notifications](screenshots/Partie4/05-notifications-results.png)

## 31. Conclusion de la partie 4

Cette quatrième partie a permis d'ajouter un système de notifications à l'application E-Bank à travers un nouveau microservice indépendant.

L'intégration de Kafka permet de transmettre les événements liés aux décisions de crédit de manière asynchrone. Le consommateur développé dans `notification-service` traite ces événements et enregistre les notifications dans une base de données dédiée.

Les API REST permettent ensuite aux utilisateurs de consulter leurs notifications, de les marquer comme lues et de connaître le nombre de notifications non lues.

Cette évolution complète le processus de gestion des demandes de crédit en ajoutant un mécanisme de notification découplé des opérations métier.