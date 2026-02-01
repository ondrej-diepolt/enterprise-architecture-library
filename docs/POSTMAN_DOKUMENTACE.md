## 1. Testovací scénaře
Připravené dotazy v Postmanu se nacházejí v souboru `/Semestralka/docs/Library.postman_collection.json`
Dotazy je nutné importovat do aplikace Postman.


### 1. Scénář: Správa uživatelů (USER_Logic)

* **Registrace:** Vytvoření uživatele `test_user_A`.
* **Login:** Ověření přihlášení s novými údaji.
* **Update:** Změna jména a hesla uživatele.
* **Integrita:** Odhlášení a opětovné přihlášení (původní jméno, nové heslo).
* **Delete:** Smazání uživatele.

### 2. Scénář: Správa knih a autorů (Book_logic)

* **Admin login:** Přihlášení `admin/admin`.
* **Create:** Vytvoření autora a knihy (Total: 10, Available: 7).
* **Update:** Úprava parametrů knihy.
* **Verifikace (GET):** Kontrola uložení změn.
* **Delete & Kaskáda:** Smazání knihy a ověření jejího zmizení ze seznamu autora.

### 3. Scénář: Výpůjční proces (Order_logic)

* **Borrow:** Výpůjčka knihy na 14 dní (`member`).
* **Kontrola:** Ověření v seznamu aktivních výpůjček.
* **Extend (Fail):** Test prodloužení o 31 dní (očekávána chyba).
* **Extend (Pass):** Test prodloužení o 10 dní (validní).
* **Return:** Vrácení knihy.
* **Historie:** Kontrola přesunu do historie objednávek.

### 4. Scénář: Komentáře a Moderace (Comment_logic)

* **Member:** Přidání komentáře s chybou a zobrazení seznamu.
* **Update:** Oprava textu (PUT) a kontrola změny u knihy.
* **Admin:** Přihlášení a zobrazení všech komentářů.
* **Delete:** Smazání nevhodného komentáře adminem.
* **Verifikace:** Kontrola zmizení komentáře ze systému i detailu knihy.

---

## 2 Konfigurace aplikačního serveru a databáze

Aplikační server je konfigurován pomocí souboru `application.properties`. Perzistentní vrstva (JPA/Hibernate) je nastavena na strategii `update`.

Inicializace dat je zajištěna hybridním přístupem:

1. **Java (`DataInitializer`):** Garantuje vytvoření kritických systémových účtů (admin, member) při startu aplikace.
2. **SQL Skript (`data.sql`):** Nachází se v `src/main/resources/data.sql` a slouží k počátečnímu naplnění databáze (Seed Data) v případě čisté instalace.

### Testovací účty

Databáze obsahuje předpřipravené účty pro obě role v systému (ADMIN, MEMBER), které slouží pro akceptační testování.

| Username | Heslo | Role |
| --- | --- | --- |
| **admin** | `admin` | **ADMIN** |
| **member** | `member` | **MEMBER** |

### Seed Data 

Pro demonstraci funkčnosti jsou v systému připraveny následující entity:

#### 1. Knihy

*Seznam dostupných titulů (Název – Autor):*

* **1984** – George Orwell
* **Harry Potter and the Philosopher's Stone** – J.K. Rowling
* **Foundation** – Isaac Asimov
* **Murder on the Orient Express** – Agatha Christie

#### 2. Uživatelé

*Seznam uživatelů a jejich oprávnění (Username – Role):*

* `admin` – **ROLE_ADMIN**
* `member` – **ROLE_MEMBER**
* `john_doe` – **ROLE_MEMBER**
* `emma_reader` – **ROLE_MEMBER**
* `charles_b` – **ROLE_MEMBER**
* `luna_l` – **ROLE_MEMBER**

#### 3. Orders 

*Historie a aktuální stav výpůjček (Kniha – Uživatel – Stav):*

* **1984** – `john_doe` – Nevráceno (Aktivní)
* **Harry Potter...** – `emma_reader` – Nevráceno (Aktivní)
* **Foundation** – `charles_b` – Nevráceno (Aktivní)
* **Harry Potter...** – `luna_l` – Vráceno
* **1984** – `john_doe` – Vráceno
* **Murder on the Orient Express** – `emma_reader` – Vráceno

#### 4. Comments

*Kdo komentoval jakou knihu (Kniha – Uživatel):*

* **1984** – `john_doe`, `luna_l`
* **Harry Potter...** – `emma_reader`
* **Foundation** – `charles_b`
* **Murder on the Orient Express** – `luna_l`

