## Endpointy

---

### 1. Autentizace (Authentication)

| Metoda | URL | Popis | Vstupní data (Body) | Oprávnění |
| --- | --- | --- | --- | --- |
| `POST` | `/login` | Přihlášení uživatele. | `username`, `password` | Veřejné |
| `GET` | `/logout` | Odhlášení uživatele. | *(žádná)* | Přihlášený |
| `POST` | `/register` | Registrace nového čtenáře. | `username`, `email`, `password`, `firstName`, `lastName` | Veřejné |

---

### 2. Uživatelé (UserController)

| Metoda | URL | Popis | Vstupní data (Body) | Oprávnění |
| --- | --- | --- | --- | --- |
| `GET` | `/users` | Získá seznam všech uživatelů. | *(žádná)* | **ADMIN** |
| `GET` | `/users/{userId}/comments` | Získá všechny komentáře konkrétního uživatele. | *(žádná)* | **ADMIN** |
| `GET` | `/users/{userId}/orders` | Získá historii výpůjček uživatele. | *(žádná)* | **ADMIN** |
| `GET` | `/users/{userId}/orders/active` | Získá pouze aktivní výpůjčky uživatele. | *(žádná)* | **ADMIN** |
| `PUT` | `/users/{userId}/promote` | Povýší uživatele na administrátora. | *(žádná)* | **ADMIN** |
| `DELETE` | `/users/{userId}` | Smaže konkrétního uživatele. | *(žádná)* | **ADMIN** |
| `PUT` | `/update` | Aktualizuje profil aktuálně přihlášeného uživatele. | `firstName`, `lastName`, `email`,`password`  | Přihlášený |
| `DELETE` | `/terminate` | Smaže účet aktuálně přihlášeného uživatele. | *(žádná)* | Přihlášený |

---

### 3. Knihy (BookController)

Hlavní část aplikace – katalog knih.

| Metoda | URL | Popis | Vstupní data (Body) | Oprávnění |
| --- | --- | --- | --- | --- |
| `GET` | `/books` | Získá seznam všech knih v katalogu. | *(žádná)* | Veřejné |
| `GET` | `/books/{id}` | Získá detail konkrétní knihy. | *(žádná)* | Veřejné |
| `POST` | `/books` | Vytvoří novou knihu. | `title`, `isbn`, `description`, `totalCopies`, `authors` (seznam), `genres` (seznam) | **ADMIN** |
| `PUT` | `/books/{id}` | Aktualizuje údaje existující knihy. | `title`, `isbn`, `description`, `totalCopies`, `authors`, `genres` | **ADMIN** |
| `DELETE` | `/books/{id}` | Odstraní knihu z katalogu. | *(žádná)* | **ADMIN** |
| `POST` | `/books/{id}/borrow` | Vypůjčí knihu (vytvoří objednávku). | `days` (počet dní) | Přihlášený |
| `GET` | `/books/{id}/comments` | Zobrazí komentáře k dané knize. | *(žádná)* | Veřejné |
| `POST` | `/books/{id}/comments` | Přidá nový komentář k dané knize. | `text` | Přihlášený |
| `GET` | `/books/{id}/comments/{commentId}` | Získá konkrétní komentář. | *(žádná)* | Veřejné |
| `PUT` | `/books/{id}/comments/{commentId}` | Upraví text komentáře. | `text` | Vlastník |
| `DELETE` | `/books/{id}/comments/{commentId}` | Smaže komentář. | *(žádná)* | Vlastník / Admin |
| `GET` | `/books/{id}/orders` | Zobrazí historii výpůjček dané knihy. | *(žádná)* | **ADMIN** |
| `GET` | `/books/{id}/orders/active` | Zobrazí aktivní výpůjčky dané knihy. | *(žádná)* | **ADMIN** |

---

### 4. Výpůjčky (OrderController)

| Metoda | URL | Popis | Vstupní data (Body) | Oprávnění |
| --- | --- | --- | --- | --- |
| `GET` | `/orders` | Zobrazí seznam objednávek (Admin vidí vše, User jen své). | *(žádná)* | Přihlášený |
| `GET` | `/orders/active` | Zobrazí pouze aktivní (nevrácené) objednávky. | *(žádná)* | Přihlášený |
| `PUT` | `/orders/{orderId}/return` | Vrátí půjčenou knihu (ukončí objednávku). | *(žádná)* | Přihlášený |
| `PUT` | `/orders/{orderId}/extend` | Prodlouží dobu výpůjčky. | `days` (počet dní navíc) | Přihlášený |
| `GET` | `/orders/overdue` | Získá seznam objednávek po termínu vrácení. | *(žádná)* | **ADMIN** |

---

### 5. Autoři (AuthorController)

| Metoda | URL | Popis | Vstupní data (Body) | Oprávnění |
| --- | --- | --- | --- | --- |
| `GET` | `/authors` | Seznam všech autorů. | *(žádná)* | Veřejné |
| `GET` | `/authors/{authorId}/books` | Seznam knih od konkrétního autora. | *(žádná)* | Veřejné |
| `POST` | `/authors` | Vytvoří nového autora. | `firstName`, `lastName`, `books` (seznam názvů) | **ADMIN** |
| `PUT` | `/authors/{authorId}` | Upraví údaje autora. | `firstName`, `lastName`, `books` | **ADMIN** |
| `DELETE` | `/authors/{authorId}` | Smaže autora. | *(žádná)* | **ADMIN** |

---

### 6. Žánry (GenreController)

| Metoda | URL | Popis | Vstupní data (Body) | Oprávnění |
| --- | --- | --- | --- | --- |
| `GET` | `/genres` | Získá seznam všech dostupných žánrů. | *(žádná)* | Veřejné |
| `GET` | `/genres/{genre}` | Získá seznam knih patřících do daného žánru. | *(žádná)* | Veřejné |

---

### 7. Komentáře (CommentController)

| Metoda | URL | Popis | Vstupní data (Body) | Oprávnění |
| --- | --- | --- | --- | --- |
| `GET` | `/comments` | Admin vidí všechny komentáře, člen jen své. | *(žádná)* | Přihlášený |
| `PUT` | `/comments/{commentId}` | Upraví text komentáře. | `text` | Přihlášený |
| `DELETE` | `/comments/{commentId}` | Smaže komentář. | *(žádná)* | Přihlášený |
