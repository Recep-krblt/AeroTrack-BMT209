================================================================================
AeroTrack: Akıllı Hava Limanı Bagaj ve Transfer Takip Sistemi
BMT-209 Nesne Yönelimli Programlama · 2026-2027 Güz Dönemi
================================================================================

1. GRUP ÜYELERİ (Şube 2)
------------------------
- Öğrenci 1: Yusuf Kıraç (25181616755)
  Sorumluluk: exception.*, model.*, util.BagajHesaplayici
- Öğrenci 2: Recep Karabulut (24181616068)
  Sorumluluk: service.*, util.DosyaIslemleri, util.KonsolYardimcisi, app.AeroTrackApp, data/*

2. SUNUM VİDEOSU VE DEPO BAĞLANTILARI
-------------------------------------
- YouTube Liste Dışı Video Bağlantısı: [YOUTUBE_LISTE_DISI_BAGLANTISI_YUKLEME_SONRASI_EKLENECEK]
- GitHub Deposu: https://github.com/Recep-krblt/AeroTrack-BMT209

3. KULLANILAN JAVA SÜRÜMÜ
-------------------------
- Java / JDK Sürümü: JDK 26.0.2 (javac 26.0.2)
- Harici kütüphane bağımlılığı yoktur; standart JDK kütüphaneleri ile çalışır.

4. DERLEME VE ÇALIŞTIRMA ADIMLARI
---------------------------------
Proje kök klasörü (src ve data klasörlerinin bulunduğu dizin) içinde aşağıdaki
komutları sırasıyla çalıştırınız.

A) Windows PowerShell:
   New-Item -ItemType Directory -Force -Path out | Out-Null
   javac -encoding UTF-8 -d out src\exception\*.java src\model\*.java src\util\*.java src\service\*.java src\app\*.java
   java -cp out app.AeroTrackApp

B) Linux / macOS (Bash):
   mkdir -p out
   javac -encoding UTF-8 -d out src/exception/*.java src/model/*.java src/util/*.java src/service/*.java src/app/*.java
   java -cp out app.AeroTrackApp

Not: Derleme çıktıları geçici "out" klasöründe tutulur; teslim .zip arşivinde
yalnızca src/ altındaki .java dosyaları yer alır (.class dosyaları bulunmaz).

C) Otomatik Doğrulama Testleri (32 test, harici kütüphane gerektirmez):
   javac -encoding UTF-8 -cp out -d out test\AeroTrackTestRunner.java
   java -cp out AeroTrackTestRunner

5. KLASÖR VE VERİ DOSYASI YAPISI
--------------------------------
- src/exception/ : Checked ve unchecked özel istisna sınıfları
- src/model/     : Bagaj ve Ucus kalıtım hiyerarşileri, interface'ler, Comparator'lar
- src/service/   : Singleton merkez, generic TransferKuyrugu, Thread ve Runnable sınıfları
- src/util/      : Hesaplama, dosya okuma-yazma ve konsol giriş/tablo yardımcıları
- src/app/       : AeroTrackApp (main metodu ve 10 maddeli konsol menüsü)
- test/          : AeroTrackTestRunner.java (32/32 doğrulama testi)
- data/          : Göreli yol ve File.separator ile okunan/yazılan veri dosyaları
                   (ucuslar.txt, bagajlar.txt, gun_sonu_raporu.txt)
================================================================================
