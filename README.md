# Borsa Akıl AI — Çoklu Varlık Yatırım Araştırma Uygulaması

Android Kotlin + Jetpack Compose başlangıç projesi.

## Kapsam
- BIST hisse senetleri
- Kıymetli madenler: altın, gümüş, platin, paladyum
- Diğer emtialar: Brent petrol, doğal gaz, bakır, buğday, mısır, kahve
- Sanal portföy ekranı
- Çok faktörlü analiz mimarisi
- GitHub Actions ile debug APK derleme iş akışı

## Veri kaynakları ve entegrasyon planı
- Borsa İstanbul Kıymetli Madenler ve Kıymetli Taşlar Piyasası: https://www.borsaistanbul.com/veriler/kiymetli-madenler-ve-kiymetli-taslar-piyasasi
- BIST Emtia ve Emtia'ya Dayalı Kıymet Endeksleri: https://www.borsaistanbul.com/katilim-finans/bist-emtia-ve-emtia-dayali-kiymet-endeksleri
- BIST pay ve emtia sertifikaları / KAP bildirimleri
- TCMB EVDS: https://evds2.tcmb.gov.tr/
- TÜİK: https://data.tuik.gov.tr/
- Küresel emtia fiyatları için lisanslı sağlayıcı entegrasyonu gerekir.

Borsa İstanbul kıymetli maden verileri altın, gümüş, platin ve paladyum için TL/kg, USD/ons ve EUR/ons gibi birimlerde tarihsel sorgu ve metal fiyatları sunar. BIST emtia endeksleri bu metallerin spot fiyat hareketlerini izleyen endeksleri içerir.

## Önemli: prototip durumu
Bu commit arayüz prototipidir. Canlı veri API'leri, API anahtarı yönetimi, gerçek zamanlı fiyat, otomatik hisse/emtia sıralaması, alım-satım sinyali ve backtest henüz bağlanmamıştır. Uygulamada fiyat veya getiri uydurulmaz; veri yoksa boş gösterilir. İzleme evreni yatırım tavsiyesi değildir.

## Bilimsel analiz planı
- Hisseler: bilanço kalitesi, nakit akışı, değerleme, büyüme, momentum, likidite ve risk.
- Altın/gümüş/platin/paladyum: reel faiz, USD, enflasyon beklentileri, merkez bankası talebi, ETF akımları, vadeli pozisyonlar, arz-talep ve altın/gümüş rasyosu.
- Enerji: stoklar, üretim, kapasite, hava koşulları, jeopolitik risk ve talep.
- Tarım: ekim/hasat, hava, stok-kullanım oranı, ihracat ve lojistik.
- Tüm varlıklar: volatilite, korelasyon, maksimum düşüş, risk katkısı, pozisyon boyutlama.
- Backtest: walk-forward ve out-of-sample; işlem maliyeti, kayma, kur etkisi, rollover, temettü/kurumsal aksiyon ve veri yanlılığı kontrolleri.

## APK oluşturma
GitHub > Actions > Android APK Build > başarılı workflow > Artifacts > Borsa-Akil-AI-debug-apk.
