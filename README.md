# Raportti

## Ohjelman toiminta
Ohjelman logiikka on jakautunut 4 osaan.
1. Deck.java joka käsittelee korttipakan luonnin, sekoituksen ja järjestämisen. Lisäksi Deck.javan sisällä on kortin implementaatio enumeja ja recordia hyödyntäen.
2. HandType.java joka toteuttaa enumilla eri tulokset pelatuille käsille.
3. Evaluator.java joka arvioi käden sisällön ja palauttaaa HandTypen jolla päästään käsiksi saatuihin pisteisiin.
4. CardGame.java joka hoitaa pelin logiikan aloitukselle, korttien vaihdolle, lopetukselle, käden luominen ja järjestäminen sekä tarvittavat getterit ja setterit. 

Graaffinen osuus on toteutettu JavaFX kirjastolla ja sen koodi on täysin App.java sisällä.


### Deck
Suurimmilta osin saman tyylinen kun kurssilla käyty esimerkit, mutta käyttäen enumia arvolle ja maalle ja käyttäen recordia eikä luokkaa.

Yhdistin konstuktorin ja pakan luonti, koska en usko että tarvitsisit tyhjää korttipakkaa luonnin yhteydessä.

Kaikki tietorakenteen operaation onnistuvat sisäänrakennetuilla metodeilla kuten sort hyödyntäen Comparator .comparing .thencomparing, shuffle, remove ja add

### HandType ja Evaluator
HandType on tosiaan yksinkertainen enum toteutus käsi tyypeistä ja niiden antamista pisteistä.
Evaluator tekee työn itse käden tunnistukseen hyödyntäen streamejä ja mappejä tarkistamaan onko suoria, yhtä maata tai pareja.

Suoran tarkistuksessa riippuen toteutatko Ace korkea vai Ace matala defaulttina joudut tekemään poikkeukselle eri tarkistuksen. 
Tein Ace default korkea, joten muille riitti tarkistaa onko ekan ja vikan käsikortin ero 4 ja poikkeuselle erillinen tarkistus että Ace on 2-4 korttien mukana.

### CardGame
ArrayList kädelle siihen korttien lisäys pakasta Deck deal metodilla.
Discardaus set metodilla johon valitut indexit ja uusi deal kutsu.

Getterit ja setterit mm. kädelle, creditille, betille

Käden järjestäminen maan tai arvon mukaan jälleen comparing ja thencomparing avulla.

### App.java GUI
Luo tarvitut GUI elementit, buttonien toiminnot jotka kutsuvat logiikka puolen metodeita, hakee gettereistä tekstit labeleille ja käden kortit.

Hoitaa myös valittujen korttien vaihdon antaen valitut indeksit discard metodille. Käden järjestäminen kun kortit on valittu pitää ne myös valittuna sorttauksen jälkeen.

## Mitä opin 

- Opin lisää javan eri työkalujen käytöstä
- Opin käyttämään javan sisäänrakennettuja käsittely tapoja tietorakenteille erilaisiin tarpeisiin pelissä.
- Enumien hyödyntäminen ja niiden avulla helppo järjestäminen.

## Generatiivisen tekoälyn käyttö
Käytin tekoälyä pelin GUI:n luomiseen sekä projektin luonnin virheiden korjaukseen, koska minulla ei ollut aiempaa kokemusta Javan eri build työkaluista tai JavaFX kirjastosta.