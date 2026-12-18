# Design Pattern Adapter – Java

Ce projet présente une implémentation du **patron de conception Adapter** (Adaptateur) en Java. Il permet de brancher sur une unité centrale conçue pour le **VGA** des périphériques qui n'offrent qu'une interface **HDMI**, grâce à un adaptateur qui convertit les appels de l'un vers l'autre.

Le projet présente les deux variantes classiques du pattern : l'**adaptateur d'objet** (par composition) et l'**adaptateur de classe** (par héritage).

## Sommaire

- [Objectif du projet](#objectif-du-projet)
- [Principe du pattern Adapter](#principe-du-pattern-adapter)
- [Organisation du projet](#organisation-du-projet)
- [Architecture et diagramme de classes](#architecture-et-diagramme-de-classes)
- [Rôle des classes](#rôle-des-classes)
- [Fonctionnement de l'adaptateur](#fonctionnement-de-ladaptateur)
- [Technologies et prérequis](#technologies-et-prérequis)
- [Lancer le projet](#lancer-le-projet)
- [Exemples de test](#exemples-de-test)
- [Ajouter un périphérique HDMI](#ajouter-un-périphérique-hdmi)

---

## Objectif du projet

L'objectif est de montrer comment faire collaborer deux interfaces **incompatibles** sans modifier le code existant. L'unité centrale ne sait envoyer un message qu'à un périphérique `Vga`, en lui transmettant une `String`. Or certains périphériques, comme la télévision, n'implémentent que l'interface `Hdmi`, qui attend un tableau d'octets.

Plutôt que de modifier `UniteCentral` ou `TV`, on intercale un **adaptateur** qui se présente comme un `Vga` vers l'unité centrale et traduit chaque appel vers un `Hdmi`.

## Principe du pattern Adapter

Le pattern **Adapter** est un patron structurel qui consiste à :

1. identifier l'interface attendue par le client (la cible, ici `Vga`) ;
2. identifier la classe existante à réutiliser, dont l'interface est incompatible (ici `Hdmi`) ;
3. créer un adaptateur qui implémente l'interface cible ;
4. faire convertir par l'adaptateur les appels reçus, puis les déléguer à la classe adaptée.

Il existe deux façons de réaliser l'adaptateur :

| Variante | Principe | Classe du projet |
|---|---|---|
| Adaptateur d'objet | L'adaptateur **contient** une référence vers l'objet adapté (composition). | `HdmiVgaAdapter` |
| Adaptateur de classe | L'adaptateur **hérite** de la classe adaptée (héritage). | `HdmiVgaAdapterH` |

## Organisation du projet

```text
DesignPattern_Adapter/
├── pom.xml
└── src/
    └── main/
        └── java/
            ├── computer/
            │   ├── Vga.java
            │   ├── Hdmi.java
            │   ├── Ecran.java
            │   ├── VideoProjecteur.java
            │   ├── TV.java
            │   ├── SuperVP.java
            │   ├── UniteCentral.java
            │   └── adapter/
            │       ├── HdmiVgaAdapter.java
            │       └── HdmiVgaAdapterH.java
            └── org/
                └── moussaoui/
                    └── Main.java
```

## Architecture et diagramme de classes

```mermaid
classDiagram
    class Vga {
        <<interface>>
        +print(String message)
    }
    class Hdmi {
        <<interface>>
        +view(byte[] data)
    }
    class UniteCentral {
        -Vga vga
        +setVGA(Vga vga)
        +print(String message)
    }
    class Ecran {
        +print(String message)
    }
    class VideoProjecteur {
        +print(String message)
    }
    class TV {
        +view(byte[] data)
    }
    class SuperVP {
        +print(String message)
        +view(byte[] data)
    }
    class HdmiVgaAdapter {
        -Hdmi hdmi
        +setHdmi(Hdmi hdmi)
        +print(String message)
    }
    class HdmiVgaAdapterH {
        +print(String message)
    }

    Vga <|.. Ecran
    Vga <|.. VideoProjecteur
    Vga <|.. SuperVP
    Vga <|.. HdmiVgaAdapter
    Vga <|.. HdmiVgaAdapterH
    Hdmi <|.. TV
    Hdmi <|.. SuperVP
    TV <|-- HdmiVgaAdapterH
    UniteCentral o--> Vga : utilise
    HdmiVgaAdapter o--> Hdmi : adapte
```

## Rôle des classes

| Classe | Responsabilité |
|---|---|
| `Vga` | Interface cible attendue par l'unité centrale : `print(String message)`. |
| `Hdmi` | Interface à adapter : `view(byte[] data)`. |
| `UniteCentral` | Client. Envoie un message encadré par des `+` au périphérique `Vga` courant. |
| `Ecran` | Périphérique VGA. Affiche le message encadré par `Ecran`. |
| `VideoProjecteur` | Périphérique VGA. Affiche le message encadré par `VP`. |
| `TV` | Périphérique HDMI uniquement. Reçoit des octets et affiche le message encadré par `TV`. |
| `SuperVP` | Périphérique **double** : implémente à la fois `Vga` et `Hdmi`. |
| `HdmiVgaAdapter` | Adaptateur d'objet : convertit la `String` en octets et appelle `hdmi.view()`. |
| `HdmiVgaAdapterH` | Adaptateur de classe : hérite de `TV` et implémente `Vga`. |
| `Main` | Enchaîne les scénarios de test. |

### Relations entre les classes

- `Ecran`, `VideoProjecteur` et `SuperVP` implémentent `Vga` et peuvent donc être branchés directement sur `UniteCentral`.
- `TV` n'implémente que `Hdmi` : elle ne peut pas être branchée directement.
- `HdmiVgaAdapter` implémente `Vga` et possède une référence vers un `Hdmi`.
- `HdmiVgaAdapterH` hérite de `TV` et implémente `Vga` : il devient à la fois une télévision et un périphérique VGA.

## Fonctionnement de l'adaptateur

L'adaptateur d'objet reçoit un message texte, le convertit en octets, puis le transmet au périphérique HDMI :

```java
public class HdmiVgaAdapter implements Vga {
    private Hdmi hdmi;

    @Override
    public void print(String message) {
        System.out.println("/////////////// ADAPTER ///////////////");
        byte[] data = message.getBytes();
        hdmi.view(data);
        System.out.println("/////////////// ADAPTER ///////////////");
    }

    public void setHdmi(Hdmi hdmi) {
        this.hdmi = hdmi;
    }
}
```

La version par héritage fait la même conversion, mais s'appuie sur `super.view(data)` au lieu d'une référence :

```java
public class HdmiVgaAdapterH extends TV implements Vga {

    @Override
    public void print(String message) {
        System.out.println(" ====== Adapter ======= ");
        byte[] data = message.getBytes();
        super.view(data);
        System.out.println(" ====== / Adapter ======= ");
    }
}
```

### Schéma du fonctionnement

```mermaid
flowchart TD
    A["uniteCentral.print(message)"] --> B["vga.print(message)"]
    B --> C["HdmiVgaAdapter.print(message)"]
    C --> D["message.getBytes()"]
    D --> E["hdmi.view(data)"]
    E --> F["TV : new String(data) puis affichage"]
```

## Technologies et prérequis

- **Java 21**
- **Maven** pour la configuration du projet
- Un IDE Java, par exemple IntelliJ IDEA, ou un terminal avec le JDK et Maven installés

Le projet utilise les propriétés Maven `maven.compiler.source` et `maven.compiler.target` configurées sur la version `21`.

## Lancer le projet

Depuis la racine du projet :

```bash
mvn clean compile
```

Lancer ensuite la classe `org.moussaoui.Main` depuis l'IDE, ou depuis le terminal après compilation :

```bash
java -cp target/classes org.moussaoui.Main
```

Le programme exécute tous les scénarios à la suite, puis se termine (`Process finished with exit code 0`).

## Exemples de test

Les captures ci-dessous, réalisées dans IntelliJ IDEA, correspondent aux étapes successives du développement. La sortie de l'unité centrale est toujours encadrée par des lignes de `+`.

### Test 1 : périphériques VGA classiques

`Ecran` puis `VideoProjecteur` sont branchés directement sur `UniteCentral`, car ils implémentent déjà `Vga`.

![Capture de l'exécution avec l'écran et le vidéoprojecteur](assets/execution-1-ecran-projecteur.png)

- Le message `Bonjour` apparaît d'abord entre les lignes `Ecran`.
- Il apparaît ensuite entre les lignes `VP`.
- Aucun adaptateur n'est nécessaire.

### Test 2 : adaptation d'une TV HDMI

Une `TV`, qui n'implémente que `Hdmi`, est branchée grâce à `HdmiVgaAdapter`.

![Capture de l'exécution avec l'adaptateur HDMI vers VGA](assets/execution-2-adaptateur-hdmi.png)

- Le message `bonjour GLSID` est converti en octets par l'adaptateur.
- La `TV` reconstruit le texte et l'affiche, ce qui est visible par l'emboîtement des lignes `ADAPTER` et `TV`.

### Test 3 : périphérique double `SuperVP`

`SuperVP` implémente à la fois `Vga` et `Hdmi` : il se branche directement sur `UniteCentral`.

![Capture de l'exécution avec SuperVP en mode VGA](assets/execution-3-super-vp-vga.png)

- Le message `Hello` est affiché entre les lignes `SUPER VP Vga`.
- Le périphérique utilise sa méthode `print()` : aucun adaptateur n'intervient.

### Test 4 : exécution complète

![Capture de l'exécution complète du programme](assets/execution-4-execution-complete.png)

- Le message `Test` passe par `HdmiVgaAdapter` et la `TV`.
- Le même `SuperVP` est ensuite utilisé en **mode HDMI** : branché dans `HdmiVgaAdapter`, il affiche `bonsoir` entre les lignes `Super VP HDMI`, le tout encadré par `ADAPTER` puis par les `+` de l'unité centrale.

Un même périphérique peut donc être utilisé de deux façons : directement par son interface VGA, ou via l'adaptateur par son interface HDMI.

> **Remarque sur le scénario actuel de `Main`** : pour `bonjour GLSID` et `Test`, `print()` est appelé directement sur l'adaptateur et non sur `uniteCentral`, c'est pourquoi ces deux sorties ne sont pas encadrées par les `+`. De plus, après `uniteCentral.setVGA(hdmiVgaAdapterH)`, l'appel suivant est fait sur `hdmiVgaAdapter` (l'adaptateur d'objet), donc les lignes ` ====== Adapter ======= ` de `HdmiVgaAdapterH` n'apparaissent pas dans la sortie. Pour tester l'adaptateur de classe, il suffit d'appeler `uniteCentral.print("Test")` à cet endroit.

## Ajouter un périphérique HDMI

Pour brancher un nouveau périphérique HDMI sur l'unité centrale :

1. Créer une classe qui implémente l'interface `Hdmi`.
2. Implémenter la méthode `view(byte[] data)`.
3. Le confier à un `HdmiVgaAdapter` avec `setHdmi()`.
4. Brancher l'adaptateur sur `UniteCentral` avec `setVGA()`.

Exemple :

```java
package computer;

public class Moniteur4K implements Hdmi {
    @Override
    public void view(byte[] data) {
        System.out.println("**** Moniteur 4K ****");
        System.out.println(new String(data));
        System.out.println("**** Moniteur 4K ****");
    }
}
```

```java
HdmiVgaAdapter adapter = new HdmiVgaAdapter();
adapter.setHdmi(new Moniteur4K());
uniteCentral.setVGA(adapter);
uniteCentral.print("Bienvenue");
```

Ni `UniteCentral` ni `HdmiVgaAdapter` ne sont modifiés : l'adaptateur sert pour tout périphérique `Hdmi`.

---

## Auteur

**Wahiba Moussaoui**

- GitHub : [wahiba155](https://github.com/wahiba155)
- Dépôt du projet : [DesignPattern_Adapter](https://github.com/wahiba155/DesignPattern_Adapter)
