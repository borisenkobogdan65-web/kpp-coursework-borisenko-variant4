# Інформаційна система бронювання та видачі бібліотечних видань

Курсова робота з дисципліни «Кросплатформене програмування», варіант №4.
Автор: Борисенко Богдан Григорович, група 203-ТН.

Клієнт–серверна система для ведення каталогу видань і реєстру читачів, оформлення бронювань
та обліку видач. Основні сутності: **Видання (Edition)**, **Читач (Reader)**,
**Бронювання (Reservation)**, **Видача (Loan)**. Через JavaFX-клієнт можна переглядати дані,
виконувати CRUD, змінювати стан бронювання (CREATED → CONFIRMED → READY → COMPLETED),
бачити автоматично обчислений індекс пріоритету та імпортувати каталог видань із CSV.

## Технології

Java 21, Maven, JavaFX 21.0.2, Servlet API 4.0.1 (Apache Tomcat 9.x), JDBC / MySQL Connector/J 9.7.0,
Jackson 2.18.2, JUnit 5.11.4, Git.

## Структура

```
database.sql          – схема БД library і початкові демонстраційні дані
server/               – Maven WAR: Servlet → Service → DAO → JDBC
  src/test/java/      – JUnit 5 тести (CourseworkTest)
client/               – Maven JavaFX-клієнт (HTTP/JSON, без JDBC)
  sample-data/        – editions.csv для фонового імпорту
```

Маршрут даних: `JavaFX → HttpLibraryClient → HTTP/JSON → Servlet → Service → DAO → JDBC → MySQL`.

## Підготовка БД

1. Запустіть MySQL (наприклад, XAMPP) і відкрийте phpMyAdmin.
2. Імпортуйте `database.sql` — він **перестворює** базу `library` (таблиці `edition`, `reader`,
   `reservation`, `loan`) і додає початкові записи. Не запускайте його поверх даних, які хочете зберегти.
3. У `server/src/main/java/.../DBUtil.java` перевірте URL, користувача й пароль локальної MySQL
   (за замовчуванням `jdbc:mysql://localhost:3306/library`). Свої паролі до Git не додавайте.

## Запуск сервера

```
cd server
mvn clean test
mvn clean package
```

Скопіюйте `server/target/library-server.war` у `webapps` Apache Tomcat 9.x і запустіть Tomcat.
Перевірка: <http://localhost:8080/library-server/editions> має повернути JSON-масив.

## Запуск JavaFX-клієнта

MySQL і Tomcat мають бути запущені.

```
cd client
mvn javafx:run
```

Запускати потрібно саме з каталогу `client`: шлях до CSV відносний (`sample-data/editions.csv`).

## Тести

```
cd server
mvn clean test
```

10 модульних тестів JUnit 5 у `server/src/test/java`: розрахунок F1 та інтегрального показника,
дозволені й заборонений переходи станів бронювання, валідація Edition і Reservation.
Тести не потребують MySQL, Tomcat чи JavaFX.

## CSV-імпорт

Файл: `client/sample-data/editions.csv` (UTF-8, роздільник `;`, 6 полів):

```
title;author;publication_year;total_copies;available_copies;demand_score
```

У JavaFX відкрийте вкладку «Видання» й натисніть «Імпортувати CSV». Імпорт виконує
`ImportEditionsTask` у фоновому потоці, прогрес показують `ProgressBar` і `Label`, записи
додаються через HTTP-сервер, а не напряму в MySQL. Некоректні рядки пропускаються з
попередженням у Logger; неправильний заголовок, відсутній файл чи недоступний сервер дають помилку.

**Увага:** автоматичного захисту від дублікатів немає — повторний імпорт додасть ті самі видання ще раз.
Перед повторним запуском відновіть БД із `database.sql`.
