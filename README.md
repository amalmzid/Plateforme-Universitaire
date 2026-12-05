# Plateforme Universitaire (SOA)

Mini-projet de la matière **Architecture SOA et services web** (LSI3, Faculté des Sciences de Sfax, 2026-2027).

L'application gère les **étudiants**, les **cours** et les **enseignants** d'une université. Elle utilise quatre technologies qui communiquent entre elles : **XML**, **SOAP**, **REST** et **RMI**.

Dépôt GitHub : _à compléter avec le lien du dépôt_

---

## 1. Ce que fait le projet

| Partie | Dossier | À quoi elle sert | Port |
| :--- | :--- | :--- | :--- |
| XML | `src/` (racine) | Fichier XML, schéma XSD, requêtes XPath, classes JAXB | - |
| Service SOAP | `universite-soap/` | Délibération d'un étudiant, validation et import d'un fichier XML | 8081 |
| Client SOAP | `universite-client/` | Programme qui appelle le service SOAP (proxy généré depuis le WSDL) | - |
| Service RMI | `universite-rmi/` | Statistiques, éligibilité à la bourse, charge d'un enseignant | 1099 |
| Service REST | `universite-rest/` | Ajouter, lire, modifier, supprimer (CRUD) dans MySQL, et interface web | 8080 |
| Base de données | `sql/` | Script de création des tables et jeu de données de test | 3306 |

### Schéma

![Architecture de la plateforme universitaire](capture/architecture_universite.png)

- Le service REST est la porte d'entrée de l'interface web.
- Pour les statistiques et la bourse, REST appelle le service RMI.
- Pour la délibération et la validation XML, REST appelle le service SOAP.
- Le service SOAP s'appuie sur le module XML.

---

## 2. Ce qu'il faut installer

| Outil | Version | Pourquoi |
| :--- | :--- | :--- |
| JDK | 17 ou plus (testé avec 21) | Compiler et lancer les programmes |
| Maven | 3.8 ou plus | Construire les modules |
| XAMPP | avec MySQL | Base de données sur le port 3306 |
| SoapUI | 5.x (facultatif) | Tester le service SOAP |
| Postman | (facultatif) | Tester le service REST |

> **Important sous Windows :** le `java` par défaut peut être une vieille version (Java 8). Dans chaque nouveau terminal PowerShell, commencez par ces trois lignes :

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
cd C:\Users\amalm\soa-project\universite-xml
```

![Configuration de Java](capture/01-environnement-java.png)

---

## 3. Installation

### Étape 1 : créer la base de données

1. Ouvrez **XAMPP** et cliquez sur **Start** à côté de **MySQL**.

![XAMPP avec MySQL démarré](capture/03-xampp-mysql.png)

2. Chargez le script `sql/universite_db.sql` :

```powershell
cmd /c "C:\xampp\mysql\bin\mysql.exe -u root --default-character-set=utf8mb4 < sql\universite_db.sql"
C:\xampp\mysql\bin\mysql.exe -u root -e "select * from universite_db.etudiant"
```

L'option `--default-character-set=utf8mb4` est nécessaire pour que les accents (par exemple « Génie ») soient bien enregistrés.

Le script crée la base `universite_db` avec trois tables et des données de test :

| Table | Contenu de test |
| :--- | :--- |
| `enseignant` | 4 enseignants (E001 à E004) |
| `cours_item` | 5 cours (C001 à C005), chacun lié à un enseignant |
| `etudiant` | 4 étudiants (S001 à S004) |

![Contenu de la base après le chargement du script](capture/02-base-de-donnees.png)

> Le script supprime et recrée les tables. Les données ajoutées à la main sont perdues si vous le relancez.

Si votre utilisateur `root` a un mot de passe, ajoutez `-p` à la commande ci-dessus, puis démarrez les services avec `-Ddb.password=...` (voir la section 6).

### Étape 2 : installer les modules partagés

Cette étape se fait une seule fois, et à chaque modification de ces deux modules. Les services Java doivent être **arrêtés** avant, sinon Windows bloque la copie des fichiers.

```powershell
mvn clean install -DskipTests
cd universite-rmi; mvn install -DskipTests; cd ..
```

![Installation du module XML](capture/04-install-module-xml.png)
![Installation du module RMI](capture/05-install-module-rmi.png)

---

## 4. Lancement

Il faut ouvrir **trois terminaux PowerShell**. Dans chacun, tapez d'abord les trois lignes de la section 2. MySQL doit être démarré. Lancez les services **dans cet ordre**.

### Terminal 1 : service RMI

```powershell
cd universite-rmi
mvn compile exec:java
```

Le message `RMI pret sur le port 1099` doit apparaître.

![Démarrage du service RMI](capture/08-demarrage-rmi.png)

### Terminal 2 : service SOAP

```powershell
cd universite-soap
mvn compile exec:exec "-Dexec.executable=$env:JAVA_HOME\bin\java.exe" "-Dexec.args=-cp %classpath com.univ.soap.Publisher"
```

Le contrat WSDL est alors disponible : http://localhost:8081/universite?wsdl

![Démarrage du service SOAP](capture/09-demarrage-soap.png)

### Terminal 3 : service REST et interface web

```powershell
cd universite-rest
mvn compile exec:java
```

L'interface est disponible sur http://localhost:8080/

![Démarrage du service REST](capture/10-demarrage-rest.png)

> Si XAMPP affiche **Tomcat** démarré, arrêtez-le : il utilise aussi le port 8080.

### Tout arrêter

```powershell
taskkill /F /IM java.exe
```

---

## 5. Les tests, partie par partie

### 5.1 XML, XSD et XPath

```powershell
mvn compile exec:java
mvn test
```

- `universite.xml` est **valide** par rapport à `universite.xsd`.
- `universite-invalide.xml` est **rejeté** : 9 erreurs détectées (grade inconnu, booléen faux, email mal écrit, moyenne supérieure à 20, référence à un enseignant qui n'existe pas).

![Validation XML et XSD](capture/06-validation-xsd.png)

Les requêtes XPath affichent les titres des cours, les étudiants actifs, les cours optionnels, les étudiants avec une moyenne d'au moins 14, ainsi que le nombre d'étudiants, la moyenne générale et le total des crédits.

![Requêtes XPath](capture/07-requetes-xpath.png)

### 5.2 Service RMI

Avec le service RMI lancé, dans un quatrième terminal :

```powershell
cd universite-rmi
& "$env:JAVA_HOME\bin\java.exe" -cp target\classes com.univ.rmi.RmiTestClient
```

Le client appelle quatre méthodes à distance : statistiques, moyenne d'une filière, bourse de S001, charge de l'enseignant E001.

![Test du client RMI](capture/12-test-rmi.png)

### 5.3 Service SOAP

**Avec SoapUI** : File, New SOAP Project, puis l'adresse du WSDL `http://localhost:8081/universite?wsdl`. Opérations disponibles : `listerEtudiants`, `getEtudiant`, `deliberer`, `xpath`, `validerEtImporterXml`.

![Test de la délibération dans SoapUI](capture/15-soapui.png)

**Avec PowerShell** :

```powershell
$body = '<s:Envelope xmlns:s="http://schemas.xmlsoap.org/soap/envelope/"><s:Body><n:deliberer xmlns:n="http://univ.com/soap"><id>S001</id></n:deliberer></s:Body></s:Envelope>'
Invoke-RestMethod -Uri http://localhost:8081/universite -Method Post -ContentType "text/xml" -Body $body
```

![Appel SOAP avec PowerShell](capture/14-test-soap-powershell.png)

Si l'identifiant n'existe pas (par exemple `X999`), le service renvoie une **SOAP Fault** avec le message « Etudiant introuvable ».

### 5.4 Client SOAP généré depuis le WSDL

Le service SOAP doit être lancé.

```powershell
cd universite-client
mvn compile exec:exec
```

Le programme liste les étudiants, délibère pour S001 et affiche la SOAP Fault pour un identifiant inconnu.

![Client SOAP](capture/17-client-soap.png)

### 5.5 Service REST

Le service REST propose ces adresses :

| Ressource | Adresse | Actions |
| :--- | :--- | :--- |
| Étudiants | `/api/etudiants` et `/api/etudiants/{id}` | GET, POST, PUT, DELETE |
| Enseignants | `/api/enseignants` et `/api/enseignants/{id}` | GET, POST, PUT, DELETE |
| Cours | `/api/cours` et `/api/cours/{id}` | GET, POST, PUT, DELETE |
| Statistiques (via RMI) | `/api/statistiques` | GET |
| Bourse (via RMI) | `/api/etudiants/{id}/bourse` | GET |
| Charge enseignant (via RMI) | `/api/enseignants/{id}/charge` | GET |
| Délibération (via SOAP) | `/api/soap/deliberation/{id}` | GET |
| Validation XML (via SOAP) | `/api/soap/valider-xml` | POST |

**Avec Postman.** Lire la liste des étudiants :

![Postman : liste des étudiants](capture/21-postman-get.png)

Créer un étudiant (code **201 Created**) :

![Postman : création réussie](capture/23-postman-201.png)

Créer un étudiant dont l'identifiant existe déjà (code **409 Conflict**) :

![Postman : conflit](capture/22-postman-409.png)

**Avec PowerShell :**

```powershell
$u = "http://localhost:8080/api/etudiants"
Invoke-RestMethod $u
Invoke-RestMethod $u -Method Post -ContentType "application/json" -Body '{"id":"S010","nom":"A","prenom":"B","email":"a@b.tn","filiere":"LSI3","dateInscription":"2026-09-01","moyenne":13}'
Invoke-RestMethod "$u/S010" -Method Put -ContentType "application/json" -Body '{"nom":"A","prenom":"B","email":"a@b.tn","filiere":"LSI3","dateInscription":"2026-09-01","moyenne":14}'
Invoke-RestMethod "$u/S010" -Method Delete
```

![Commandes REST dans PowerShell](capture/18-rest-commandes.png)
![Résultat : liste des étudiants](capture/19-rest-liste-etudiants.png)

Enseignants et cours :

```powershell
Invoke-RestMethod http://localhost:8080/api/enseignants
Invoke-RestMethod http://localhost:8080/api/cours
```

![Enseignants et cours](capture/20-rest-enseignants-cours.png)

Les appels qui passent par RMI et SOAP :

```powershell
Invoke-RestMethod http://localhost:8080/api/statistiques
Invoke-RestMethod http://localhost:8080/api/etudiants/S001/bourse
Invoke-RestMethod http://localhost:8080/api/enseignants/E001/charge
Invoke-RestMethod http://localhost:8080/api/soap/deliberation/S001
```

![Statistiques, bourse, charge et délibération](capture/24-rest-statistiques-bourse-soap.png)

Validation d'un fichier XML par le service SOAP :

```powershell
Invoke-RestMethod http://localhost:8080/api/soap/valider-xml -Method Post -ContentType "text/plain; charset=utf-8" -InFile src\main\resources\universite.xml
```

![Validation d'un fichier XML](capture/25-valider-xml.png)


### 5.6 Interface web

Ouvrez http://localhost:8080/ avec les trois services lancés. L'interface a cinq onglets :

| Onglet | Ce qu'on peut faire |
| :--- | :--- |
| Étudiants | Voir, ajouter, modifier, supprimer |
| Cours | Voir, ajouter, modifier, supprimer |
| Enseignants | Voir, ajouter, modifier, supprimer |
| Délibération et XML | Obtenir le résultat d'un étudiant (SOAP), valider un fichier XML |
| Tableau de bord | Statistiques générales et éligibilité à la bourse (RMI) |

![Onglet Étudiants](capture/28-ui-etudiants-large.png)
![Onglet Cours](capture/29-ui-cours.png)
![Onglet Enseignants](capture/30-ui-enseignants.png)
![Onglet Délibération](capture/16-ui-deliberation.png)
![Onglet Tableau de bord](capture/13-ui-tableau-de-bord.png)

Les erreurs (identifiant en double, service éteint, valeur invalide) s'affichent dans un message en bas à droite de l'écran.


## 6. Structure du projet

```text
universite-xml/
├── sql/universite_db.sql          Script de la base + jeu de test
├── src/main/resources/            universite.xml, universite.xsd, universite-invalide.xml
├── src/main/java/.../universite/  Validation XSD, XPath, classes JAXB (dossier model/)
├── universite-soap/               Service SOAP (Jakarta XML Web Services + JAXB)
├── universite-client/             Client SOAP (WSDL dans src/main/wsdl)
├── universite-rmi/                Service RMI
├── universite-rest/               Service REST (Jersey) + interface web (src/main/resources/ui)
├── capture/                       Captures d'écran des tests
├── docs/                          Exports SoapUI et Postman
└── COMMANDS.md                    Toutes les commandes en un seul fichier

```

---

## 7. Données XML

| Élément | Attributs | Contenu | Règles du schéma (XSD) |
| :--- | :--- | :--- | :--- |
| `enseignant` | `id` (`E001`) | nom, prénom, département, grade | grade : Assistant, Maître de conférences ou Professeur |
| `cours-item` | `id` (`C001`), `optionnel` | titre, département, crédits, semestre, enseignant | crédits de 1 à 30, semestre de 1 à 6, enseignant qui existe |
| `etudiant` | `id` (`S001`), `actif` | nom, prénom, email, filière, date d'inscription, moyenne | email valide, moyenne de 0 à 20 |

---

## 8. Pourquoi ces choix

| Technologie | Utilisée pour | Raison |
| :--- | :--- | :--- |
| REST + JSON | Gérer les étudiants, cours et enseignants, et l'interface web | Simple et léger, adapté à des ressources avec des adresses claires |
| SOAP + WSDL | Délibération, validation et import XML | Contrat strict, messages XML contrôlés par un schéma |
| RMI | Statistiques et calculs internes | Appel direct entre programmes Java, sans XML ni JSON |
| MySQL | Stockage | Données reliées entre elles (un cours a un enseignant) |

Lien entre les notions du cours :

| Notion | RMI | SOAP | REST |
| :--- | :--- | :--- | :--- |
| Contrat | Interface `Remote` | WSDL + XSD | Adresses HTTP + JSON |
| Proxy côté client | Stub RMI | Client généré par `wsimport` | Client HTTP (navigateur, Postman) |
| Côté serveur | Skeleton RMI | Moteur Jakarta XML WS | Jersey |
| Format des données | Binaire (`Serializable`) | XML (JAXB) | JSON |
| Protocole | JRMP (Java seulement) | SOAP sur HTTP | HTTP |

Choix techniques différents des outils conseillés : serveur Grizzly intégré à Jersey à la place de Tomcat 10, et JDBC à la place de JPA/Hibernate.
