# Poliklinik Sıra ve Randevu Sistemi

**BPR217 Ödev 4** | MEHMETCAN SÜTSATAN | Öğrenci No: 250053429

Bir ilçe hastanesinin polikliniklerinde hasta kaydı, randevu oluşturma, bölüm bazlı sıra yönetimi ve tahmini bekleme süresi hesabını yapan Java konsol uygulamasıdır. Hastalar kayıt yaptırır, bir bölüme randevu alır ve o bölümün sırasına girer. Doktor sıradaki hastayı çağırır, muayene bitince randevu kapanır. Hastane, hangi bölümde kaç kişinin beklediğini ve tahmini bekleme süresini görebilir.

## Ödev Kısıtları

Bu projede aşağıdakiler **kullanılmamıştır**:

- Lambda ifadeleri ve anonim sınıflar
- `Comparator.comparing`
- `computeIfAbsent` / `merge`
- Stream API (`stream()`, `collect`)
- Dosya işlemleri

Tüm sıralamalar ayrı `Comparator` sınıflarıyla yapılır. Koleksiyon değişkenleri arayüz tipleriyle (`List`, `Set`, `Map`) tanımlanmıştır.

## Proje Yapısı

| Dosya / Sınıf | Görevi |
|---|---|
| `Main` | Programın giriş noktası, 8 adımlık senaryoyu çalıştırır |
| `Poliklinik` | Hasta kaydı, randevu, kuyruk ve raporlama işlemlerini yönetir |
| `Hasta` | Hasta bilgileri (numara, ad soyad, doğum yılı) |
| `Randevu` | Hasta, bölüm, saat ve durum bilgisini tutar |
| `Bolum` (enum) | Bölümler, görünen adları ve muayene süreleri |
| `RandevuDurumu` (enum) | Randevunun durumu ve `kapandiMi()` kontrolü |
| `Kuyruk<T>` | Kendi yazdığımız generic FIFO kuyruğu |
| `Yardimci` | Generic `listeyiYazdir` metodu |
| `SaateGoreKarsilastirici` | Randevuları saate göre sıralar |
| `BolumVeSaateGoreKarsilastirici` | Önce bölüme, sonra saate göre sıralar |

## Sınıfların Ayrıntıları

### `Bolum` (enum)

| Sabit | Görünen ad | Muayene süresi (dk) |
|---|---|---|
| `DAHILIYE` | Dahiliye | 15 |
| `GOZ` | Göz | 10 |
| `ORTOPEDI` | Ortopedi | 20 |
| `KBB` | Kulak Burun Boğaz | 12 |

`toString()` görünen adı döndürür. Sabitlerin tanım sırası, `BolumVeSaateGoreKarsilastirici` içindeki bölüm sıralamasını belirler.

### `RandevuDurumu` (enum)

`BEKLIYOR`, `MUAYENEDE`, `TAMAMLANDI`, `GELMEDI`

`kapandiMi()` metodu `TAMAMLANDI` ve `GELMEDI` için `true`, diğerleri için `false` döndürür.

### `Hasta`

- `hastaNo`: 6 haneli olmalı (100000–999999)
- `adSoyad`: boş olamaz
- `dogumYili`: 1900–2026 arası (sınırlar dahil)
- Geçersiz değerde yapıcı `IllegalArgumentException` fırlatır.
- `equals` ve `hashCode` yalnızca hasta numarasına göre çalışır. Bu sayede aynı numaralı iki hasta `Set` içinde tek kayıt sayılır.

### `Randevu`

- Saat `"09:30"` biçiminde olmalıdır: 5 karakter, ortada `:`, baştaki `0` zorunlu. Ek olarak saat 00–23, dakika 00–59 aralığı kontrol edilir. Biçim uygun değilse `IllegalArgumentException` fırlatılır.
- Baştaki `0` zorunlu olduğu için saatler `String.compareTo` ile doğru sıralanır (aksi halde `"9:30"`, `"10:00"`'dan sonra gelirdi).
- Başlangıç durumu `BEKLIYOR`'dur.
- `durumGuncelle(yeniDurum)`: randevu zaten kapanmışsa `IllegalStateException` fırlatır.

### `Kuyruk<T>`

İçeride bir `List<T>` kullanan generic kuyruk.

| Metot | Görevi |
|---|---|
| `void ekle(T eleman)` | Elemanı sıranın sonuna ekler |
| `T siradakiniAl()` | İlk elemanı çıkarıp döndürür, sıra boşsa `IllegalStateException` fırlatır |
| `T ilkineBak()` | İlk elemanı çıkarmadan döndürür, sıra boşsa `null` döndürür |
| `boolean bosMu()` | Sıra boş mu |
| `int boyut()` | Sıradaki eleman sayısı |

### `Poliklinik`

Üç koleksiyon alanı vardır:

```java
private Set<Hasta> kayitliHastalar = new HashSet<>();
private List<Randevu> randevular = new ArrayList<>();
private Map<Bolum, Kuyruk<Randevu>> bekleyenler = new HashMap<>();
```

| Metot | Görevi |
|---|---|
| `boolean hastaKaydet(Hasta)` | Hasta zaten kayıtlıysa `false` döndürür |
| `int kayitliHastaSayisi()` | Kayıtlı hasta sayısını döndürür (`Main` için eklendi) |
| `Randevu randevuOlustur(Hasta, Bolum, String)` | Kayıtsız hastada `IllegalArgumentException` fırlatır. Randevuyu listeye ve bölümün kuyruğuna ekler, kuyruk yoksa `containsKey` ile kontrol edip oluşturur |
| `Randevu siradakiniCagir(Bolum)` | Sıradaki randevuyu alır, durumu `MUAYENEDE` yapar, hastanın adını yazdırır. Bekleyen yoksa mesaj yazıp `null` döndürür |
| `Map<Bolum, Integer> bolumBazindaBekleyenSayisi()` | Tüm bölümleri içerir, kuyruğu olmayan bölüm 0 olur |
| `Bolum enKalabalikBolum()` | En çok bekleyeni olan bölüm. Eşitlikte enum sırasında önce gelen, hiç bekleyen yoksa `null` |
| `int tahminiBeklemeDakikasi(Bolum)` | Bekleyen sayısı × muayene süresi, kuyruğu olmayan bölüm için 0 |
| `void randevulariSiraliYazdir(Comparator<Randevu>)` | Listenin kopyasını sıralayıp yazdırır, asıl liste oluşturulma sırasını korur |

### Karşılaştırıcılar

- `SaateGoreKarsilastirici`: saatleri `compareTo` ile karşılaştırır.
- `BolumVeSaateGoreKarsilastirici`: önce `getBolum().compareTo(...)` ile enum tanım sırasına göre (Dahiliye, Göz, Ortopedi, KBB), bölüm aynıysa saate göre karşılaştırır.

### `Yardimci`

```java
public static <T> void listeyiYazdir(String baslik, List<T> liste)
```

Başlığı ve listenin elemanlarını numaralı olarak yazdırır. `Main` içinde hem `List<Hasta>` hem `List<Randevu>` ile çağrılır.

## Derleme ve Çalıştırma

Gereksinim: JDK 8 veya üzeri (elmas operatörü `<>` ve `List.sort` kullanıldığı için).

Tüm `.java` dosyaları aynı klasördeyse:

```bash
javac *.java
java Main
```

Sınıfları tek dosyada tutuyorsan yalnızca `Main` sınıfı `public` olmalı ve dosya adı `Main.java` olmalıdır.

## Main Programının Akışı

1. Başlık satırını yazdırır.
2. `Bolum.values()` ile tüm bölümleri ve muayene sürelerini yazdırır.
3. 9 hasta kaydeder, ardından aynı numaralı (100001) yeni bir `Hasta` nesnesini kaydetmeyi dener. Sonuç `false`, küme boyutu 9 olarak kalır.
4. 4 bölümde toplam 12 randevu oluşturur. Kayıtsız bir hastaya randevu vermeyi deneyip hatayı yakalar.
5. Bölüm başına bekleyen sayısını, en kalabalık bölümü ve tahmini bekleme sürelerini yazdırır.
6. Dahiliye ve Ortopedi'den sıradaki hastayı çağırır. Birini `TAMAMLANDI`, diğerini `GELMEDI` yapar. Kapanmış randevuyu güncellemeyi deneyip hatayı yakalar. Ardından 5. adımdaki bilgileri tekrar yazdırır.
7. Randevuları iki karşılaştırıcıyla ayrı ayrı sıralı yazdırır.
8. `Yardimci.listeyiYazdir` metodunu bir `List<Hasta>` ve bir `List<Randevu>` ile çağırır.

## Beklenen Çıktıdan Örnekler

Çağrılardan önce:

| Bölüm | Bekleyen | Tahmini süre |
|---|---|---|
| Dahiliye | 3 | 45 dk |
| Göz | 3 | 30 dk |
| Ortopedi | 4 | 80 dk |
| Kulak Burun Boğaz | 2 | 24 dk |

En kalabalık bölüm: **Ortopedi**

Dahiliye'den Ali Yılmaz, Ortopedi'den Elif Şahin çağrıldıktan sonra:

| Bölüm | Bekleyen | Tahmini süre |
|---|---|---|
| Dahiliye | 2 | 30 dk |
| Göz | 3 | 30 dk |
| Ortopedi | 3 | 60 dk |
| Kulak Burun Boğaz | 2 | 24 dk |

En kalabalık bölüm: **Göz** (Göz ile Ortopedi 3'er kişiyle eşit, enum sırasında Göz önce gelir).

## Tasarım Notları

- **FIFO sıra:** Kuyruk, randevunun oluşturulma sırasına göre çalışır. Çağrı sırası saate göre değildir.
- **Çağrılan randevu kuyruktan çıkar:** Bekleyen sayısına girmez, ancak `randevular` listesinde kalır.
- **Önce doğrulama:** `randevuOlustur` içinde `Randevu` önce oluşturulur. Geçersiz saat durumunda ne listeye ne kuyruğa bir şey eklenmiş olur.
- **Harita yazdırma:** `HashMap` sırası garanti edilmediği için bekleyen sayıları `Bolum.values()` üzerinde dönülerek yazdırılır.
- **Hasta eşitliği:** Aynı numaralı iki `Hasta` nesnesi eşit kabul edilir, bu yüzden tekrar kayıt reddedilir.
