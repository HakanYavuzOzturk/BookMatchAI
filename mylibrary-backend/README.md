# MyLibrary Backend

Spring Boot tabanlı kütüphane yönetim sistemi backend uygulaması.

## Özellikler

- Kullanıcı kayıt ve giriş sistemi (JWT tabanlı)
- PDF kitap yükleme
- OpenAI (ChatGPT 4o) ile otomatik kitap özeti oluşturma
- Kitap arama ve filtreleme
- Kullanıcı okuma tercihlerine göre kitap önerileri
- Kütüphane yönetimi

## Teknolojiler

- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- MySQL
- JWT (JSON Web Token)
- Apache PDFBox
- OpenAI API (ChatGPT 4o)
- Maven

## Kurulum

### Gereksinimler

- Java 17+
- MySQL
- Maven
- OpenAI API Key

### Adımlar

1. MySQL'de veritabanı oluşturun:
```sql
CREATE DATABASE mylibrary_db;
```

2. `application.properties` dosyasında gerekli ayarları yapın:
   - MySQL kullanıcı adı ve şifre
   - OpenAI API Key

3. Projeyi derleyin ve çalıştırın:
```bash
mvn clean install
mvn spring-boot:run
```

## API Endpoints

### Authentication
- `POST /api/auth/signup` - Yeni kullanıcı kaydı
- `POST /api/auth/signin` - Kullanıcı girişi

### Books
- `POST /api/books/upload` - Kitap yükleme (Multipart form-data)
- `GET /api/books` - Tüm kitapları listele
- `GET /api/books/my-books` - Kullanıcının kitaplarını listele
- `GET /api/books/{id}` - Kitap detayı
- `GET /api/books/search?query=` - Kitap arama
- `GET /api/books/category/{category}` - Kategoriye göre kitaplar
- `GET /api/books/categories` - Tüm kategoriler
- `GET /api/books/recommendations` - Önerilen kitaplar
- `DELETE /api/books/{id}` - Kitap silme
- `GET /api/books/download/{fileName}` - PDF indirme

## Proje Yapısı

```
src/main/java/com/mylibrary/
├── config/         # Yapılandırma sınıfları
├── controller/     # REST kontrolörleri
├── dto/           # Veri transfer objeleri
├── entity/        # JPA varlıkları
├── repository/    # Veritabanı erişim katmanı
├── security/      # Güvenlik yapılandırmaları
├── service/       # İş mantığı katmanı
└── util/          # Yardımcı sınıflar
```

## Güvenlik

- JWT tabanlı kimlik doğrulama
- BCrypt şifre hashleme
- CORS yapılandırması
- Yetki bazlı erişim kontrolü

## Notlar

- PDF dosyaları `./uploads` klasörüne kaydedilir
- OpenAI API anahtarınızı güvenli bir şekilde saklayın
- Production ortamında JWT secret key'i değiştirin 