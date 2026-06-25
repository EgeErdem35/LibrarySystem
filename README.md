# LibrarySystem

LibrarySystem, Spring Boot ve PostgreSQL kullanılarak geliştirilmiş basit bir kütüphane REST API projesidir.

Bu proje ile yazar ve kitap kayıtları üzerinde CRUD işlemleri yapılabilir. Her kitap bir yazara bağlıdır. Bir yazarın birden fazla kitabı olabilir.

## Kullanılan Teknolojiler

- Java 17
- Maven
- Spring Boot
- Spring Web
- Spring Data JPA
- PostgreSQL Driver
- Validation
- Docker
- PostgreSQL

Bu projede Lombok kullanılmamıştır. Constructor, getter ve setter metotları elle yazılmıştır.

## Proje Yapısı

```text
src
└── main
    ├── java
    │   └── com
    │       └── ege
    │           └── librarysystem
    │               ├── controller
    │               ├── dto
    │               ├── entity
    │               ├── exception
    │               ├── repository
    │               ├── service
    │               └── LibrarySystemApplication.java
    └── resources
        └── application.properties
```

Katmanların görevleri:

- `controller`: HTTP isteklerini karşılar.
- `service`: İş kurallarını ve asıl uygulama mantığını içerir.
- `repository`: Veritabanı işlemlerini yapar.
- `entity`: Veritabanı tablolarını temsil eder.
- `dto`: API'ye gelen ve API'den dönen veri modellerini tutar.
- `exception`: Hata sınıflarını ve global hata yönetimini içerir.

## Veritabanı Yapısı

Projede iki ana entity vardır:

### Author

Yazar bilgisini temsil eder.

Alanlar:

- `id`
- `firstName`
- `lastName`
- `birthDate`
- `nationality`

### Book

Kitap bilgisini temsil eder.

Alanlar:

- `id`
- `title`
- `publicationYear`
- `category`
- `available`
- `pageCount`
- `author`

## Entity İlişkisi

Bir yazarın birden fazla kitabı olabilir.

```text
Author 1 ---- * Book
```

Yani:

- One Author can have many Books.
- One Book belongs to only one Author.
- `books` tablosunda foreign key olarak `author_id` tutulur.

## Docker ile PostgreSQL Kullanımı

Projede PostgreSQL'i Docker üzerinden çalıştırmak için `docker-compose.yml` dosyası vardır.

PostgreSQL container'ını başlatmak için proje klasöründe şu komutu çalıştır:

```powershell
docker compose up -d
```

Çalışan container'ları görmek için:

```powershell
docker ps
```

Container adı:

```text
librarysystem-postgres
```

PostgreSQL portu:

```text
5432
```

Veritabanı adı:

```text
librarysystem
```

Container'ı durdurmak için:

```powershell
docker compose down
```

Veritabanı verilerini tamamen silmek için:

```powershell
docker compose down -v
```

Not: `docker-compose.yml` içindeki `POSTGRES_PASSWORD` değeri ile `application.properties` içindeki `spring.datasource.password` değeri aynı olmalıdır.

## PostgreSQL Ayarları

Veritabanı bağlantısı şu dosyadan yapılır:

```text
src/main/resources/application.properties
```

Örnek ayarlar:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/librarysystem
spring.datasource.username=postgres
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

`spring.jpa.hibernate.ddl-auto=update` ayarı sayesinde Spring Boot tabloları otomatik oluşturur veya günceller.

Bu yüzden `authors` ve `books` tablolarını elle oluşturmak gerekmez.

## Projeyi Çalıştırma

Önce PostgreSQL container'ını başlat:

```powershell
docker compose up -d
```

Sonra Spring Boot uygulamasını çalıştır:

```powershell
mvn spring-boot:run
```

Uygulama varsayılan olarak şu adreste çalışır:

```text
http://localhost:8080
```

## Web UI Kullanimi

Uygulama calistiktan sonra web arayuzu su adresten acilir:

```text
http://localhost:8080/
```

UI uzerinden su islemler yapilabilir:

- User olusturma
- Admin veya user olarak login olma
- Kitap katalogunu goruntuleme ve arama
- User olarak kitap odunc alma ve iade etme
- User'in kendi loan kayitlarini goruntuleme
- Admin olarak yazar ve kitap ekleme
- Admin olarak tum, aktif ve gecikmis loan kayitlarini goruntuleme

Varsayilan admin kullanicisi uygulama acilisinda otomatik olusturulur. Admin bilgileri `src/main/resources/application.properties` icindeki `app.admin.*` alanlarindan degistirilebilir.

## API Response Formatı

Tüm başarılı cevaplar şu formatta döner:

```json
{
  "success": true,
  "message": "Message text",
  "data": {}
}
```

Hatalı cevaplar da aynı yapıyı kullanır:

```json
{
  "success": false,
  "message": "Error message",
  "data": null
}
```

## Author Endpointleri

### Yeni Yazar Ekleme

```http
POST /api/authors
```

Postman URL:

```text
http://localhost:8080/api/authors
```

Body:

```json
{
  "firstName": "Sabahattin",
  "lastName": "Ali",
  "birthDate": "1907-02-25",
  "nationality": "Turkish"
}
```

Başarılı cevap:

```json
{
  "success": true,
  "message": "Author created successfully",
  "data": {
    "id": 1,
    "firstName": "Sabahattin",
    "lastName": "Ali",
    "birthDate": "1907-02-25",
    "nationality": "Turkish"
  }
}
```

### Tüm Yazarları Listeleme

```http
GET /api/authors
```

Postman URL:

```text
http://localhost:8080/api/authors
```

### ID ile Yazar Getirme

```http
GET /api/authors/{authorId}
```

Örnek:

```text
http://localhost:8080/api/authors/1
```

### Yazar Güncelleme

```http
PUT /api/authors/{authorId}
```

Örnek:

```text
http://localhost:8080/api/authors/1
```

Body:

```json
{
  "firstName": "Sabahattin",
  "lastName": "Ali",
  "birthDate": "1907-02-25",
  "nationality": "Turkey"
}
```

### Yazar Silme

```http
DELETE /api/authors/{authorId}
```

Örnek:

```text
http://localhost:8080/api/authors/1
```

Önemli kural:

Bir yazara ait kitap varsa yazar silinemez. Önce o yazara ait kitaplar silinmelidir.

Bu durumda dönen hata:

```json
{
  "success": false,
  "message": "This author has books. Delete the books first.",
  "data": null
}
```

## Book Endpointleri

### Yeni Kitap Ekleme

```http
POST /api/books
```

Postman URL:

```text
http://localhost:8080/api/books
```

Body:

```json
{
  "title": "Kuyucaklı Yusuf",
  "publicationYear": 1937,
  "category": "Novel",
  "available": true,
  "pageCount": 220,
  "authorId": 1
}
```

Not: Kitap eklemek için önce bir yazar eklenmiş olmalıdır. `authorId`, var olan bir yazarın `id` değeridir.

Başarılı cevap:

```json
{
  "success": true,
  "message": "Book created successfully",
  "data": {
    "id": 1,
    "title": "Kuyucaklı Yusuf",
    "publicationYear": 1937,
    "category": "Novel",
    "available": true,
    "pageCount": 220,
    "author": {
      "id": 1,
      "firstName": "Sabahattin",
      "lastName": "Ali",
      "birthDate": "1907-02-25",
      "nationality": "Turkish"
    }
  }
}
```

### Tüm Kitapları Listeleme

```http
GET /api/books
```

Postman URL:

```text
http://localhost:8080/api/books
```

### ID ile Kitap Getirme

```http
GET /api/books/{bookId}
```

Örnek:

```text
http://localhost:8080/api/books/1
```

### Kitap Güncelleme

```http
PUT /api/books/{bookId}
```

Örnek:

```text
http://localhost:8080/api/books/1
```

Body:

```json
{
  "title": "Kuyucaklı Yusuf",
  "publicationYear": 1937,
  "category": "Classic Novel",
  "available": false,
  "pageCount": 230,
  "authorId": 1
}
```

### Kitap Silme

```http
DELETE /api/books/{bookId}
```

Örnek:

```text
http://localhost:8080/api/books/1
```

## Validation Kuralları

### AuthorRequest

- `firstName`: Boş olamaz.
- `lastName`: Boş olamaz.
- `birthDate`: Geçmiş bir tarih olmalıdır.
- `nationality`: Boş olamaz.

### BookRequest

- `title`: Boş olamaz.
- `publicationYear`: Boş olamaz ve negatif olamaz.
- `category`: Boş olamaz.
- `available`: İsteğe bağlıdır. Gönderilmezse `true` kabul edilir.
- `pageCount`: Boş olamaz ve minimum 1 olmalıdır.
- `authorId`: Boş olamaz.

Validation hatası örneği:

```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "title": "Title is required",
    "pageCount": "Page count must be at least 1"
  }
}
```

## Hata Yönetimi

Projede global hata yönetimi vardır.

Kullanılan exception sınıfları:

- `ResourceNotFoundException`
- `BadRequestException`
- `GlobalExceptionHandler`

### Kayıt Bulunamazsa

Örnek:

```http
GET /api/books/999
```

Dönen cevap:

```json
{
  "success": false,
  "message": "Book not found with id: 999",
  "data": null
}
```

HTTP status:

```text
404 Not Found
```

### Hatalı İstek

Örnek:

Bir yazara ait kitap varken yazarı silmeye çalışmak.

HTTP status:

```text
400 Bad Request
```

## Postman ile Test Sırası

Projeyi test etmek için önerilen sıra:

1. PostgreSQL container'ını başlat.
2. Spring Boot uygulamasını çalıştır.
3. `POST /api/authors` ile yazar oluştur.
4. Cevaptaki `data.id` değerini not al.
5. `POST /api/books` ile kitap oluştururken `authorId` alanına bu değeri yaz.
6. `GET /api/authors` ile yazarları listele.
7. `GET /api/books` ile kitapları listele.
8. `PUT /api/books/{bookId}` ile kitap güncelle.
9. `DELETE /api/authors/{authorId}` deneyerek yazar silme kuralını test et.
10. Önce kitabı sil, sonra yazarı sil.

## Örnek Test Akışı

Yazar ekle:

```http
POST http://localhost:8080/api/authors
```

Kitap ekle:

```http
POST http://localhost:8080/api/books
```

Tüm kitapları getir:

```http
GET http://localhost:8080/api/books
```

Kitabı sil:

```http
DELETE http://localhost:8080/api/books/1
```

Yazarı sil:

```http
DELETE http://localhost:8080/api/authors/1
```

## Faydalı Komutlar

Projeyi derlemek:

```powershell
mvn clean compile
```

Projeyi çalıştırmak:

```powershell
mvn spring-boot:run
```

Docker PostgreSQL'i başlatmak:

```powershell
docker compose up -d
```

Docker PostgreSQL'i durdurmak:

```powershell
docker compose down
```

Logları görmek:

```powershell
docker logs librarysystem-postgres
```

## Kısa Özet

Bu proje ile:

- Yazar eklenebilir, listelenebilir, güncellenebilir ve silinebilir.
- Kitap eklenebilir, listelenebilir, güncellenebilir ve silinebilir.
- Her kitap bir yazara bağlanır.
- Kitabı olan yazar silinemez.
- API cevapları standart `ApiResponse` formatında döner.
- Hatalar merkezi olarak yönetilir.
- PostgreSQL Docker üzerinden çalıştırılabilir.

## Auth, JWT ve Odunc Alma Akisi

Uygulama acilista varsayilan bir admin kullanicisi olusturur:

```text
email: admin@mail.com
password: 123456
```

Bu degerler `src/main/resources/application.properties` icindeki `app.admin.*` alanlarindan degistirilebilir.

### User kaydi

```http
POST /api/auth/register
```

```json
{
  "name": "Test User",
  "email": "user@mail.com",
  "password": "123456"
}
```

### Login

Admin ve user ayni endpoint ile giris yapar:

```http
POST /api/auth/login
```

```json
{
  "email": "admin@mail.com",
  "password": "123456"
}
```

Basarili cevapta `data.token` alanindaki JWT degeri sonraki korumali isteklerde su header ile gonderilir:

```http
Authorization: Bearer jwt-token
```

Swagger UI icinde de `Authorize` butonuna `Bearer jwt-token` formatinda girilebilir.

### Yetki kurallari

Herkese acik endpointler:

```text
GET /api/books
GET /api/books/{bookId}
GET /api/authors
GET /api/authors/{authorId}
POST /api/auth/login
POST /api/auth/register
```

Sadece `ADMIN`:

```text
POST /api/books
PUT /api/books/{bookId}
DELETE /api/books/{bookId}
POST /api/authors
PUT /api/authors/{authorId}
DELETE /api/authors/{authorId}
GET /api/admin/loans
GET /api/admin/loans/active
GET /api/admin/loans/overdue
```

Sadece `USER`:

```text
POST /api/books/{bookId}/borrow
POST /api/books/{bookId}/return
GET /api/users/me/loans
```

### Odunc alma kurallari

- Kitap `available = true` olmalidir.
- User ayni kitabi aktif olarak zaten almamis olmalidir.
- User ayni anda en fazla 3 aktif kitap alabilir.
- User'in gecikmis teslimi varsa yeni kitap alamaz.
- Varsayilan teslim suresi 14 gundur.
