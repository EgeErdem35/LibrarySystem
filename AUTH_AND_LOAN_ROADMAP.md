# Auth and Loan Implementation Roadmap

Bu dosya, LibrarySystem projesine User/Admin authentication, JWT authorization ve kitap alma/iade ozellikleri eklenirken takip edilecek yol haritasidir.

## Hedef

Projede iki rol olacak:

- `ADMIN`
- `USER`

Admin ve user ayni authentication sistemi ile giris yapacak. Ikisi de login olduktan sonra JWT token alacak. Token icindeki role gore endpoint yetkileri belirlenecek.

## Genel Tasarim

Tek bir `User` entity'si kullanilacak. Admin ayri bir entity olmayacak; `role = ADMIN` olan kullanici admin kabul edilecek.

```text
User
- id
- name
- email
- password
- role
- enabled
```

Roller enum ile tutulacak:

```text
Role
- ADMIN
- USER
```

Kitap alma/iade islemleri icin yeni bir entity eklenecek:

```text
Loan
- id
- user
- book
- borrowedAt
- dueDate
- returnedAt
- status
```

Loan status enum:

```text
LoanStatus
- ACTIVE
- RETURNED
- OVERDUE
```

## Authentication Akisi

Login endpoint'i hem admin hem user icin ayni olacak.

```http
POST /api/auth/login
```

Request:

```json
{
  "email": "admin@mail.com",
  "password": "123456"
}
```

Response:

```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "jwt-token",
    "role": "ADMIN"
  }
}
```

Sonraki isteklerde token su sekilde gonderilecek:

```http
Authorization: Bearer jwt-token
```

## Authorization Kurallari

Herkesin veya login olan kullanicilarin gorebilecegi endpointler:

```text
GET /api/books
GET /api/books/{bookId}
GET /api/authors
GET /api/authors/{authorId}
```

Sadece `ADMIN` yapabilecek:

```text
POST /api/books
PUT /api/books/{bookId}
DELETE /api/books/{bookId}

POST /api/authors
PUT /api/authors/{authorId}
DELETE /api/authors/{authorId}
```

Sadece login olmus `USER` kitap alabilir ve iade edebilir:

```text
POST /api/books/{bookId}/borrow
POST /api/books/{bookId}/return
GET /api/users/me/loans
```

Admin loan kayitlarini gorebilir:

```text
GET /api/admin/loans
GET /api/admin/loans/active
GET /api/admin/loans/overdue
```

## Kitap Alma Kurallari

Ilk versiyonda kurallar:

- Kitap `available = true` olmali.
- User ayni kitabi aktif olarak zaten almamis olmali.
- User ayni anda maksimum 3 aktif kitap alabilmeli.
- User'in gecikmis teslimi varsa yeni kitap alamamali.
- Teslim suresi varsayilan olarak 14 gun olmali.

Kitap odunc alindiginda:

- `Loan` kaydi olusturulur.
- `borrowedAt` simdiki zaman olur.
- `dueDate` 14 gun sonrasi olur.
- `status = ACTIVE` olur.
- `book.available = false` yapilir.

Kitap iade edildiginde:

- Aktif loan kaydi bulunur.
- `returnedAt` simdiki zaman olur.
- `status = RETURNED` olur.
- `book.available = true` yapilir.

## Yarin Uygulama Sirasi

1. `User` entity'si olustur.
2. `Role` enum olustur.
3. `UserRepository` ekle.
4. `Loan` entity'si olustur.
5. `LoanStatus` enum olustur.
6. `LoanRepository` ekle.
7. Spring Security dependency'lerini ekle.
8. JWT dependency ve helper siniflarini ekle.
9. `AuthController`, `AuthService`, login request/response DTO'larini yaz.
10. Sifreleri `BCryptPasswordEncoder` ile hashle.
11. Security config icinde endpoint yetkilerini ayarla.
12. JWT filter ile token dogrulama yap.
13. Admin icin varsayilan kullanici olusturma mekanizmasi ekle.
14. Book ve Author endpointlerini role gore koru.
15. Kitap alma endpointini yaz.
16. Kitap iade endpointini yaz.
17. User'in kendi loan kayitlarini listeleme endpointini yaz.
18. Admin loan listeleme endpointlerini yaz.
19. Swagger'a JWT Authorize destegi ekle.
20. README'ye yeni auth ve loan kullanim akisini ekle.

## DTO Onerileri

```text
LoginRequest
- email
- password

LoginResponse
- token
- tokenType
- userId
- name
- email
- role

UserResponse
- id
- name
- email
- role

LoanResponse
- id
- book
- user
- borrowedAt
- dueDate
- returnedAt
- status
```

## Dikkat Edilecekler

- Password veritabaninda duz metin tutulmayacak.
- JWT secret `application.properties` icinden okunacak.
- Endpointler `ApiResponse` formatini kullanmaya devam edecek.
- Hatalar `GlobalExceptionHandler` icinden standart sekilde donecek.
- Mevcut Book/Author servisleri gereksiz refactor edilmeden korunacak.
- Once calisan temel auth kurulacak, sonra loan davranisi eklenecek.

## Yarin Kullanilabilecek Prompt

```text
AUTH_AND_LOAN_ROADMAP.md dosyasindaki plana gore projeye User/Admin authentication, JWT authorization ve kitap alma/iade sistemini ekleyelim. Once mevcut kodu incele, sonra plana uygun sekilde entity, repository, service, controller, security config ve Swagger JWT destegini uygula. Mevcut ApiResponse formatini ve proje mimarisini koru. Kodlama bittikten sonra compile/test calistir ve hangi endpointlerin eklendigini ozetle.
```

## Acik Kararlar

Yarin implementasyona baslamadan once netlestirilebilecek noktalar:

- User register endpoint'i herkese acik olacak mi, yoksa user'i admin mi olusturacak?
- Admin hesabi otomatik seed edilecek mi?
- Maksimum aktif kitap limiti kesin olarak 3 mu olacak?
- Teslim suresi kesin olarak 14 gun mu olacak?
- Geciken kitaplar otomatik `OVERDUE` yapilacak mi, yoksa hesaplama response aninda mi olacak?
