# Zpráva o projektu - Knihovní systém

**B6B36EAR, 2025**

## 1. Popis aplikace
**Popis:** Library Management System je webová aplikace určená ke správě knihovního fondu a výpůjček knih. Umožňuje členům knihovny procházet katalog, půjčovat a vracet knihy, prodlužovat výpůjčky a přidávat komentáře. Administrátoři mají rozšířená oprávnění ke správě knih, autorů a uživatelských účtů.

**Technologie:** Spring Boot 3.x, JPA/Hibernate, PostgreSQL, Spring Security.

**Hlavní entity:** Book, Author, User, Order, Comment. 

**Architektura:** REST Controllers → Service Layer → DAO Layer s DTO mapováním. 

**Security:** ROLE_ADMIN (správa), ROLE_MEMBER (půjčování, recenze), BCrypt hesla.

**Implementované JPA techniky:** @OrderBy (Book.comments, User.orders, Author.books), @NamedQuery (Author.findByFullName, User.findByUsername), Cascade operace s orphanRemoval.

## 2. Instalace

Pro spuštění aplikace je nutné mít nainstalovaný **Maven** a **Docker**. Příkazy spouštějte v kořenovém adresáři projektu (`Semestralka`) v systému Linux.

```bash
# 1. Sestavení aplikace a vytvoření .jar souboru
mvn clean package

# 2. Vytvoření Docker image
docker build -t semestralka .

# 3. Spuštění kontejnera
docker run -p 8080:8080 semestralka
```

Po spuštění aplikace běží na adrese: http://localhost:8080/library

### Konfigurace aplikačního serveru a databáze

Aplikační server je konfigurován pomocí souboru `application.properties`. Perzistentní vrstva (JPA/Hibernate) je nastavena na strategii `update`.

### Testovací účty

Databáze se automaticky inicializuje s následujícími účty:

| Username | Heslo | Role |
|----------|-------|------|
| admin | admin | ADMIN |
| member | member | MEMBER |

### Testovací data

Inicializace dat je zajištěna hybridním přístupem:

1. **Java (`DataInitializer`):** Garantuje vytvoření kritických systémových účtů (admin, member) při startu aplikace.
2. **SQL Skript (`data.sql`):** Nachází se v `src/main/resources/data.sql` a slouží k počátečnímu naplnění databáze (Seed Data) v případě čisté instalace. (4 knihy, 4 uživatelů, 6 objednávek, 5 komentářů.)

Po pridaní seed data je potrebné aplíkáciu reštartovať v strategii `update`, pre správne fungovanie pridelovanie ID.

---

## 3. Ověření funkcionality

Pro testování REST API je připravena Postman kolekce (`docs/Library.postman_collection.json`) s 37 requesty sdruženými do 4 scénářů:

1. **USER_Logic:** Registrace → Login → Update → Delete
2. **Book_logic:** CRUD knih + autorizace (pouze admin)
3. **Order_logic:** Půjčování → Prodloužení → Vrácení + validace
4. **Comment_logic:** CRUD komentářů + moderace (member vs admin)

**Import:** Postman → File → Import → Library.postman_collection.json

Detailní popis scénářů viz [POSTMAN_DOKUMENTACE.md](Semestralka/docs/POSTMAN_DOKUMENTACE.md).

---

## 4. Zkušenosti

Práca so Spring Bootom ma prekvapila, nečakal som, koľko vecí vyrieši za mňa a ako veľmi to zjednoduší návrh celého systému. Podobne to bolo s Dockerom. Z práce som mal zafixované, že je to komplikovaná vec, ktorú vždy nastavujú iní, ale keď som to nastaviť sám, zistil som, že je to vlastne celkom jednoduchá vec (Hlavne na tejto menšej škále).
Taktiež som si v praxi vyskúšal nastavovanie DAO a JPA vrstvy, čo mi vďaka Springu išlo omnoho hladšie, než som sa pôvodne obával.
Nenarazili sme na žiadne kritické problémy, ktoré by nás zastavili. Najviac sme asi riešili testy. Nechceli sme sa spoliehať len na mockovanie, preto nastavenie testovacie prostredie tak, aby nám cez testy prechádzala autentifikácia aj DB, nebolo najjednoduchšie, ale pomocou podkladov z cvičení a iných zdrojov sme to spravili.
Okrem technológií mi tento projekt dal aj lepší prehľad o tom, ako si správne aplikáciu rozdelit do packageov, aby to dávalo zmysel aj pri väčšom projekte.

Mně osobně přinesla tato semestrální práce spoustu nového, jelikož jsem se 
Springem neměl žádné zkušenosti a téměř vše, co jsme dělali, pro mě bylo nové. 
I přesto bych řekl, že to šlo relativně bez problémů, jelikož se práce se 
Springem ukázala jako intuitivní a mohli jsme čerpat inspiraci a základ z cvičení.

Nejtěžší pro mě bylo pochopit JPA, asi proto, že mám stále mezery v Databázových 
systémech a přišlo mi zvláštní to řešit takhle v kódu. Jak již bylo zmíněno výše, 
problém také představovalo předělávání všech testů po úpravě kódu, což nám zabralo 
dost času. Nejzajímavější částí projektu pro mě byla implementace security.