AeroTrack - Akıllı Hava Limanı Bagaj ve Transfer Takip Sistemi
BMT-209 Nesne Yönelimli Programlama Dönem Projesi (2026-2027 Güz)

Grup Üyeleri (Şube 2)
- Yusuf Kıraç (25181616755)
  exception.*, model.*, util.BagajHesaplayici
- Recep Karabulut (24181616068)
  service.*, util.DosyaIslemleri, util.KonsolYardimcisi, app.AeroTrackApp, test/*, data/*

Bağlantılar
- YouTube Liste Dışı Video: [YOUTUBE_LISTE_DISI_BAGLANTISI_YUKLEME_SONRASI_EKLENECEK]
- GitHub Deposu: https://github.com/Recep-krblt/AeroTrack-BMT209

Java Sürümü
JDK 26.0.2 (javac 26.0.2). Harici kütüphane kullanılmamıştır.

Derleme ve Çalıştırma
Proje kök klasöründe (src ve data klasörlerinin bulunduğu dizin) aşağıdaki komutları çalıştırın:

Windows (PowerShell):
  New-Item -ItemType Directory -Force -Path out | Out-Null
  javac -encoding UTF-8 -d out src\exception\*.java src\model\*.java src\util\*.java src\service\*.java src\app\*.java
  java -cp out app.AeroTrackApp

Linux / macOS (Bash):
  mkdir -p out
  javac -encoding UTF-8 -d out src/exception/*.java src/model/*.java src/util/*.java src/service/*.java src/app/*.java
  java -cp out app.AeroTrackApp

Testleri Çalıştırma (32 test):
  javac -encoding UTF-8 -cp out -d out test\AeroTrackTestRunner.java
  java -cp out AeroTrackTestRunner

Klasör Yapısı
- src/exception/ : Özel hata sınıfları
- src/model/     : Bagaj ve Ucus sınıfları, arayüzler ve Comparator sınıfları
- src/service/   : HavalimaniMerkezi, TransferKuyrugu ve Thread/Runnable sınıfları
- src/util/      : Ücret hesaplama, dosya okuma-yazma ve konsol yardımcıları
- src/app/       : AeroTrackApp (main metodu ve 10 maddeli konsol menüsü)
- test/          : AeroTrackTestRunner.java
- data/          : ucuslar.txt, bagajlar.txt, gun_sonu_raporu.txt (göreli yol)
