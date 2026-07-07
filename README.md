# LibrarySystem

LibrarySystem; Spring Boot, Spring Security, JWT ve PostgreSQL ile geliştirilmiş bir kütüphane REST API uygulamasıdır. Uygulama; yazar ve kitap yönetimi, kullanıcı kaydı, kimlik doğrulama, rol bazlı yetkilendirme ve ödünç alma işlemlerini destekler.

## Teknolojiler

- Java 17
- Spring Boot 3.3
- Spring Web
- Spring Data JPA
- Spring Security ve JWT
- Jakarta Validation
- PostgreSQL
- Maven
- Docker Compose
- Lombok
- MapStruct
- Springdoc OpenAPI / Swagger UI

> Proje Java 17 hedefler. Yerel geliştirme ve Maven komutları için JDK 17 veya JDK 21 kullanılması önerilir. Lombok ve MapStruct annotation processing ayarları Maven üzerinden yapılandırılmıştır.

## Mimari

Uygulama katmanlı bir yapıya sahiptir:

- `controller`: HTTP isteklerini karşılar ve API cevaplarını oluşturur.
- `service`: İş kurallarını ve uygulama akışını yürütür.
- `repository`: JPA üzerinden veritabanı işlemlerini gerçekleştirir.
- `entity`: PostgreSQL tablolarını temsil eder.
- `dto/request`: API'ye gelen ve doğrulanan istek modellerini içerir.
- `dto/response`: API'den dönen veri modellerini içerir.
- `mapper`: Entity ve DTO dönüşümlerini MapStruct ile gerçekleştirir.
- `security`: JWT doğrulama ve erişim kurallarını yönetir.
- `exception`: Uygulama hatalarını ve merkezi hata yönetimini içerir.
- `config`: Başlangıç verileri ve OpenAPI yapılandırmasını içerir.

```text
src/main/java/com/ege/librarysystem
├── config
├── controller
├── dto
│   ├── ApiResponse.java
│   ├── request
│   │   ├── AuthorRequest.java
│   │   ├── BookRequest.java
│   │   ├── LoginRequest.java
│   │   └── RegisterRequest.java
│   └── response
│       ├── AuthorResponse.java
│       ├── BookResponse.java
│       ├── LoanResponse.java
│       ├── LoginResponse.java
│       └── UserResponse.java
├── entity
├── exception
├── mapper
├── repository
├── security
└── service
```

## DTO ve Record Yapısı

Request ve response DTO'ları Java `record` olarak tanımlanmıştır. Böylece veri taşıyan modeller:

- Değiştirilemez (`immutable`) yapıdadır.
- Setter içermez.
- Constructor, accessor, `equals`, `hashCode` ve `toString` metotlarını otomatik kazanır.
- Lombok anotasyonlarına ihtiyaç duymaz.

Örnek:

```java
public record UserResponse(
        Long id,
        String name,
        String email,
        Role role
) {
}
```

JPA entity'leri ise Hibernate'in proxy, boş constructor ve değişebilir alan ihtiyaçları nedeniyle normal sınıf olarak bırakılmıştır. Entity sınıflarında tekrar eden getter, setter ve constructor kodları için Lombok kullanılmaktadır.

## DTO Mapping

Entity ve DTO dönüşümleri MapStruct mapper arayüzleriyle yapılır. Service katmanı iş kurallarına odaklanır; response nesnelerini oluşturma işi `mapper` paketindeki sınıflara devredilir.

Temel akış:

```text
Entity -> MapStruct Mapper -> Response DTO -> Controller -> JSON
```

Kullanılan mapper'lar:

- `AuthorMapper`
- `BookMapper`
- `LoanMapper`
- `UserMapper`

MapStruct derleme zamanında normal Java implementasyonları üretir. Bu nedenle reflection kullanmadan, alan eşlemelerini compile-time kontrol ederek çalışır.

## Veri Modeli

Uygulamanın temel entity'leri:

- `Author`: Yazar bilgilerini tutar.
- `Book`: Kitap bilgilerini ve bağlı olduğu yazarı tutar.
- `User`: Kullanıcı, rol ve hesap durumunu tutar.
- `Loan`: Kitap ödünç alma ve iade bilgilerini tutar.

Temel ilişkiler:

```text
Author 1 ---- * Book
User   1 ---- * Loan
Book   1 ---- * Loan
```

## Kurulum

Gereksinimler:

- JDK 17 veya JDK 21
- Maven
- Docker ve Docker Compose

PostgreSQL'i başlatın:

```powershell
docker compose up -d
```

Uygulamayı çalıştırın:

```powershell
mvn spring-boot:run
```

Uygulama:

```text
http://localhost:8080
```

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

Web arayüzü:

```text
http://localhost:8080/
```

## Veritabanı

Varsayılan PostgreSQL bağlantısı:

```text
Host: localhost
Port: 5432
Database: librarysystem
```

Bağlantı ve başlangıç kullanıcısı ayarları `src/main/resources/application.properties` dosyasında bulunur. `docker-compose.yml` ile `application.properties` içindeki kullanıcı adı ve parola değerleri birbiriyle uyumlu olmalıdır.

Hibernate `ddl-auto=update` ayarıyla tabloları uygulama başlangıcında oluşturur veya günceller.

## Kimlik Doğrulama ve Roller

Uygulama açılışında `application.properties` içindeki `app.admin.*` değerleri kullanılarak varsayılan admin hesabı oluşturulur.

Kullanıcı rolleri:

- `ADMIN`: Yazar, kitap ve tüm ödünç kayıtlarını yönetir.
- `USER`: Kitap ödünç alır, iade eder ve kendi kayıtlarını görüntüler.

### Kullanıcı Kaydı

```http
POST /api/auth/register
Content-Type: application/json
```

```json
{
  "name": "Test User",
  "email": "user@mail.com",
  "password": "123456"
}
```

### Giriş

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "email": "user@mail.com",
  "password": "123456"
}
```

Başarılı girişte dönen JWT, korumalı isteklerde şu başlıkla gönderilir:

```http
Authorization: Bearer <jwt-token>
```

## API Cevap Formatı

Tüm endpointler standart `ApiResponse<T>` record'unu kullanır.

Başarılı cevap:

```json
{
  "success": true,
  "message": "Books retrieved successfully",
  "data": []
}
```

Hatalı cevap:

```json
{
  "success": false,
  "message": "Book not found with id: 999",
  "data": null
}
```

Validation hatalarında `data`, alan bazlı hata mesajlarını içerir:

```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "title": "Title is required"
  }
}
```

## Endpointler

### Herkese Açık

```text
POST   /api/auth/register
POST   /api/auth/login
GET    /api/books
GET    /api/books/{bookId}
GET    /api/authors
GET    /api/authors/{authorId}
```

### Yalnızca ADMIN

```text
POST   /api/authors
PUT    /api/authors/{authorId}
DELETE /api/authors/{authorId}

POST   /api/books
PUT    /api/books/{bookId}
DELETE /api/books/{bookId}

GET    /api/admin/loans
GET    /api/admin/loans/active
GET    /api/admin/loans/overdue
```

### Yalnızca USER

```text
POST /api/books/{bookId}/borrow
POST /api/books/{bookId}/return
GET  /api/users/me/loans
```

## İş Kuralları

- Bir kitap yalnızca bir yazara bağlıdır.
- Kitabı bulunan bir yazar silinemez.
- Yalnızca müsait kitaplar ödünç alınabilir.
- Kullanıcı aynı kitabı eş zamanlı olarak birden fazla kez ödünç alamaz.
- Bir kullanıcı aynı anda en fazla üç aktif kitap alabilir.
- Gecikmiş teslimi bulunan kullanıcı yeni kitap alamaz.
- Varsayılan ödünç süresi 14 gündür.

## Validation Kuralları

`AuthorRequest`:

- `firstName` ve `lastName` boş olamaz.
- `birthDate` geçmiş bir tarih olmalıdır.
- `nationality` boş olamaz.

`BookRequest`:

- `title` ve `category` boş olamaz.
- `publicationYear` negatif olamaz.
- `pageCount` en az 1 olmalıdır.
- `authorId` boş olamaz.
- `available` gönderilmezse service katmanında `true` kabul edilir.

`RegisterRequest` ve `LoginRequest`:

- E-posta geçerli formatta olmalıdır.
- Parola boş olamaz.
- Kayıt parolası en az 6 karakter olmalıdır.

## Faydalı Komutlar

Projeyi temizleyip test etmek:

```powershell
mvn clean test
```

Projeyi derlemek:

```powershell
mvn clean compile
```

PostgreSQL'i başlatmak:

```powershell
docker compose up -d
```

PostgreSQL'i durdurmak:

```powershell
docker compose down
```

PostgreSQL verilerini de silmek:

```powershell
docker compose down -v
```
