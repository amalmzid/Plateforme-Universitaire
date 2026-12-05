# Commandes pour tout exécuter (Windows PowerShell)

Prérequis : JDK 17+ (ici JDK 21), Maven, XAMPP (MySQL sur le port 3306).
Le `java` par défaut est Java 8 : exécuter ce bloc dans CHAQUE nouveau terminal PowerShell.

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
cd C:\Users\amalm\soa-project\universite-xml
```

Ports utilisés : MySQL 3306, RMI 1099, SOAP 8081, REST + interface web 8080.

---

## A. Préparation (une seule fois)

1. Ouvrir XAMPP et démarrer MySQL.
2. Créer la base et les données de test :

```powershell
cmd /c "C:\xampp\mysql\bin\mysql.exe -u root --default-character-set=utf8mb4 < sql\universite_db.sql"
C:\xampp\mysql\bin\mysql.exe -u root -e "select * from universite_db.etudiant"
```

3. Installer les modules partagés dans le dépôt Maven local (dans cet ordre) :

```powershell
mvn install -DskipTests                    # universite-xml (JAXB, XSD, XPath)
cd universite-rmi; mvn install -DskipTests; cd ..
```

---

## B. Module XML (XSD, XPath, JAXB, tests)

```powershell
mvn compile exec:java      # validation XSD + requêtes XPath
mvn test                   # tests JUnit
```

---

## C. Lancer tous les services (3 terminaux, dans cet ordre)

Dans chaque terminal : exécuter d'abord le bloc d'environnement en haut du fichier.

### Terminal 1 : RMI (port 1099)

```powershell
cd universite-rmi
mvn compile exec:java
# affiche : RMI pret sur le port 1099
```

### Terminal 2 : SOAP (port 8081)

```powershell
cd universite-soap
mvn compile exec:exec "-Dexec.executable=$env:JAVA_HOME\bin\java.exe" "-Dexec.args=-cp %classpath com.univ.soap.Publisher"
# WSDL : http://localhost:8081/universite?wsdl
```

### Terminal 3 : REST + interface web (port 8080)

```powershell
cd universite-rest
mvn compile exec:java
# si root a un mot de passe : mvn compile exec:java "-Ddb.user=root" "-Ddb.password=xxxx"
```

Ouvrir l'interface : http://localhost:8080/

Les onglets "SOAP" et "RMI" exigent que les terminaux 1 et 2 tournent.

---

## D. Tests (4e terminal)

### D1. Test RMI

```powershell
cd universite-rmi
& "$env:JAVA_HOME\bin\java.exe" -cp target\classes com.univ.rmi.RmiTestClient
```

### D2. Test SOAP (requête brute)

```powershell
$body = '<s:Envelope xmlns:s="http://schemas.xmlsoap.org/soap/envelope/"><s:Body><n:deliberer xmlns:n="http://univ.com/soap"><id>S001</id></n:deliberer></s:Body></s:Envelope>'
Invoke-RestMethod -Uri http://localhost:8081/universite -Method Post -ContentType "text/xml" -Body $body
```

Autres opérations : `listerEtudiants`, `getEtudiant`, `xpath`, `validerEtImporterXml`.
SOAP Fault : appeler `getEtudiant` ou `deliberer` avec un id inconnu (par exemple `X999`).
SoapUI : File > New SOAP Project, WSDL `http://localhost:8081/universite?wsdl`.

### D3. Client SOAP généré par wsimport

```powershell
cd universite-client
mvn compile exec:exec
```

### D4. Test REST : étudiants (CRUD)

```powershell
$u = "http://localhost:8080/api/etudiants"
Invoke-RestMethod $u
Invoke-RestMethod $u -Method Post -ContentType "application/json" -Body '{"id":"S010","nom":"A","prenom":"B","email":"a@b.tn","filiere":"LSI3","dateInscription":"2026-09-01","moyenne":13}'
Invoke-RestMethod "$u/S010" -Method Put -ContentType "application/json" -Body '{"nom":"A","prenom":"B","email":"a@b.tn","filiere":"LSI3","dateInscription":"2026-09-01","moyenne":14}'
Invoke-RestMethod "$u/S010" -Method Delete
```

### D5. Test REST : enseignants et cours

```powershell
Invoke-RestMethod http://localhost:8080/api/enseignants
Invoke-RestMethod http://localhost:8080/api/cours
Invoke-RestMethod http://localhost:8080/api/cours -Method Post -ContentType "application/json" -Body '{"id":"C010","titre":"Test","departement":"Informatique","credits":3,"semestre":2,"enseignantId":"E001"}'
Invoke-RestMethod http://localhost:8080/api/cours/C010 -Method Delete
```


### D6. Passerelle REST vers RMI et SOAP

```powershell
Invoke-RestMethod http://localhost:8080/api/statistiques
Invoke-RestMethod http://localhost:8080/api/etudiants/S001/bourse
Invoke-RestMethod http://localhost:8080/api/enseignants/E001/charge
Invoke-RestMethod http://localhost:8080/api/soap/deliberation/S001
```

Validation d'un fichier XML par le service SOAP :

```powershell
Invoke-RestMethod http://localhost:8080/api/soap/valider-xml -Method Post -ContentType "text/plain; charset=utf-8" -InFile src\main\resources\universite.xml
```

Avec `src\main\resources\universite-invalide.xml`, la réponse est une erreur 400 qui liste les erreurs de validation.

---

## E. Tout arrêter

```powershell
taskkill /F /IM java.exe
```

## F. Problèmes fréquents

| Symptôme | Solution |
| :--- | :--- |
| `UnsupportedClassVersionError` | `JAVA_HOME` non défini : exécuter le bloc d'environnement. |
| `Could not resolve com.univ:universite-xml` ou `universite-rmi` | Refaire l'étape A.3. |
| `Communications link failure` ou 500 sur la base | MySQL n'est pas démarré dans XAMPP. |
| 503 sur `/api/statistiques` ou `/bourse` | Le terminal 1 (RMI) ne tourne pas. |
| 503 sur `/api/soap/...` | Le terminal 2 (SOAP) ne tourne pas. |
| `Address already in use` | Un ancien service tourne encore : `taskkill /F /IM java.exe`. |




To remove currrent services and start fresh:
```powershell
taskkill /F /IM java.exe
```


Pour vérifier qui utilise le port :

netstat -ano | findstr :8081
Le dernier nombre de la ligne est l'identifiant du processus (PID). Pour le voir en détail :

tasklist /FI "PID eq <PID>"

Pour tout libérer et repartir proprement :

taskkill /F /IM java.exe
