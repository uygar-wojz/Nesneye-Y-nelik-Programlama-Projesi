# Kargo Takip ve Yönetim Sistemi

Java standart kütüphanesiyle geliştirilmiş konsol ve Swing uygulaması. İki arayüz aynı müşteri kayıtlarını, kargoları ve hareket geçmişini kullanır.

## Çalıştırma

| Amaç | Windows | Terminal |
|---|---|---|
| Konsol | `Konsol.cmd` | `java -cp KargoTakip.jar arayuz.KonsolUygulamasi` |
| Swing | `Baslat.cmd` | `java -jar KargoTakip.jar` |
| Derleme ve sekiz test | `Derle.cmd` | Windows PowerShell'de `.\Derle.cmd sessiz` |

ZIP'i önce çıkarın. Windows x64 paketinin içindeki `runtime` klasörü uygulamayı çalıştırmaya yeter. Küçük pakette Java 11 veya üzeri kurulu olmalıdır. Yeniden derleme için iki pakette de tam JDK gerekir. Taşınabilir pakette Eclipse Temurin 25.0.3 ile oluşturulan özel çalışma ortamının bildirimleri `runtime/NOTICE` ile `runtime/legal` altındadır.

VS Code'da proje kökünü açın. Çalıştır ve Hata Ayıkla bölümünde Swing veya konsol yapılandırmasını seçin. Kod değişirse `Derle.cmd` tüm sınıfları derler, sekiz testi çalıştırır ve başarılı olursa JAR'ı yeniler. Testlerin kendi geçici dosyaları vardır.

## Uçtan uca örnek

1. Görevli adını yazın. **Kargo Görevlisi** ile panele girin. Konsolda ana menüden 2'yi seçin ve adınızı girin.
2. **Müşteri Ekle** ile aşağıdaki iki örneği kaydedin. Konsolda görevli menüsünde 1'i, sonra tür için 1 veya 2'yi seçin.

| Tür | Ad soyad | Telefon | Şehir | Adres |
|---|---|---|---|---|
| Gönderici | Deniz Kaya | 05550000001 | Malatya | Örnek Mahallesi 1 |
| Alıcı | Ece Demir | 05550000002 | Ankara | Örnek Mahallesi 2 |

3. **Kargo Oluştur** ekranında kayıtlı kişileri seçin veya telefonlarını yazın. Konsolda görevli menüsünde 3'ü seçin. Paket açıklamasına “Kitap” yazın ve onaylayın. Otomatik üretilen takip numarasını not edin.
4. **Kargoları Listele** ile aktif gönderiyi seçin. **Durumu Güncelle** düğmesine basın, “Araç şubeden çıktı” yazın ve onaylayın. Konsolda aktif gönderiler için 4, güncelleme için 5 kullanılır.
5. Bir sonraki güncellemeye “Dağıtım görevlisine verildi”, son güncellemeye “Alıcıya teslim edildi” yazın. Kabul edildi → Yolda → Dağıtımda → Teslim edildi sırası korunur. Sonrasında yeni hareket eklenemez.
6. Ana menüde takip numarası ile sorgulayın. Konsolda ana menüden 1'i seçin. İşlem yapan kişi, tarih, saat, açıklama ve durum bilgileri görünür. Telefon ve açık adres gösterilmez.
7. Uygulamayı tamamen kapatın. Diğer arayüzü açıp aynı numarayı sorgulayın. Dört hareket de görünmelidir.

**Kargoları Listele** ekranı **Aktif kargolar** seçili olarak açılır. Teslim işlemi onaylanınca gönderi aktif listeden çıkar. **Teslim edilenler** veya **Tümü** seçeneğiyle gönderiyi bulup hareket geçmişine bakabilirsiniz. Konsoldaki görevli menüsünde 4 aktif gönderileri, 7 teslim edilenleri, 8 tüm kayıtları gösterir. Teslim edilen kargoların geçmişi saklanır ve takip numarasıyla sorgulanabilir.

Konsol işlemini iptal etmek için `/geri`, bulunduğunuz menüden çıkmak için `0` kullanın. Swing'de açılan pencereler Escape ile kapatılabilir. Bilinmeyen takip numarası, boş açıklama, geçersiz telefon ve aynı rolde mükerrer telefon kaydı hata mesajı verir.

## Teslim geçmişini temizleme

Swing'de **Kargo Görevlisi → Kargoları Listele → Teslim edilenler → Geçmişi Temizle** yolunu izleyin. Onay penceresi silinecek kargo sayısını gösterir. **İptal** ile vazgeçebilirsiniz.

**Teslim Edilenleri Sil** düğmesi, seçili satırdan bağımsız olarak teslim edilmiş tüm kargoları ve bu kargoların hareketlerini kalıcı olarak siler. Bu kargoları artık iki arayüzde de sorgulayamazsınız. Aktif kargolar, hareketleri, göndericiler ve alıcılar korunur. Liste boşsa düğme devre dışıdır.

## Veriler ve roller

- Görevli, gönderici ve alıcı ekler, gönderi oluşturur, listeler ve durum günceller. Gönderici ve alıcı takip numarasıyla aynı salt okunur sorguyu kullanır. Servis katmanında yetkiler `YetkiKontrolu` ile sınanır.
- Bu bir yerel ders uygulamasıdır. Görevli seçimi ve adı, işlem kaydını ve rolü belirler. Parola kontrolü yoktur. Kayıtlar düz metindir. Sunumda örnek veri kullanın.
- Program kapanınca müşteri ve kargo kayıtları korunur. Telefonlarda boşluklar silinir, 10 veya 11 rakam kabul edilir. Başındaki sıfır saklandığı için kayıtlı biçimi kullanın. Aynı kişi her iki rolde de yer alabilir.
- JAR, yanındaki `veri` klasörünü kullanır. Kaynaktan çalıştırırken çalışma dizini proje kökü olmalıdır. Aynı klasördeki iki uygulamanın aynı anda değişiklik yapmasını önlemek için bir oturum kilidi kullanılır. Kilit uygulama kapandığında kalkar.
- Yedeklemek için uygulamayı kapatıp `veri` klasörünün tamamını birlikte kopyalayın. Her ZIP kendi boş veri alanıyla gelir. Paylaşmadan önce kişisel kayıtları çıkarın.

| Dosya | İçerik |
|---|---|
| `veri/gondericiler.log` | Göndericilerin adı, telefonu, şehri ve adresi |
| `veri/alicilar.log` | Alıcıların adı, telefonu, şehri ve adresi |
| `veri/kargolar.log` | Takip numarası, gönderici, alıcı ve paket bilgileri |
| `veri/hareketler.log` | Tarih ve saat, takip numarası, durum, işlemi yapan ve açıklama |

Program eski kargo dosyalarındaki eksik müşteri kayıtlarını ilk açılışta tamamlar. Kargolara ait önceki bilgiler saklanır. Kayıt hatasında uygulamayı kapatın, tüm veri klasörünü yedekleyin ve hata iletisindeki dosyayı inceleyin.

## Kod yapısı ve sunum notları

- **Kapsülleme** — `Kargo` geçmiş listesini kopyalar. Dışarıya değiştirilemeyen bir liste sunar. Yeni hareket ancak geçiş ve tarih kontrollerinden sonra kabul edilir.
- **Kalıtım** — `Musteri` ile `KargoGorevlisi`, `Kullanici` sınıfından türetilir. `Gonderici` ve `Alici` müşteri bilgilerini ortak sınıftan alır.
- **Çok biçimlilik** — Yetki kontrolü, `Kullanici` nesnesinde `kargoYonetebilirMi()` çağrısı yapar. Sonuç çalışırken gerçek kullanıcı türüne bağlıdır.
- **Soyutlama** — Servisler `KargoDeposu`, `MusteriDeposu` ve `TakipNoUretici` arayüzleri ile çalışır. Uygulamada dosya depoları, testlerde gerektiğinde bellek depoları kullanılır.
- **Durum kuralları** — `KargoDurumu.sonrakiDurum()` sıradaki geçişi belirler. `Kargo.hareketEkle()` sırayı ve tarihi tekrar denetler. Dosyaya yazılamayan bir değişiklik uygulamanın belleğindeki geçerli kaydı bozmaz.
- **Giriş noktaları** — `gui.AnaPencere` ve `arayuz.KonsolUygulamasi`, `servis.UygulamaServisleri` ile aynı altyapıyı açar. Aynı takip numarası iki arayüzde de kullanılabilir.

Sınıflar ve aralarındaki ilişkiler [UML diyagramında](belgeler/UML.pdf) yer alır. [PlantUML metni](belgeler/UML.puml) beş görünümün düzenlenebilir kaynağıdır. Uygulamayı çalıştırmak için UML aracı gerekmez.
