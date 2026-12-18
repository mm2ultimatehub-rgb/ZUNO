# ZUNO — Şarkı sözü bulma ve müzikle senkronizasyon

Bu belge, ZUNO Android uygulamasının mevcut kodunda sözlerin nasıl bulunduğunu, ses zaman çizelgesine nasıl bağlandığını ve hangi sınırların bulunduğunu açıklar.

## 1. Ses ve sözler aynı anda nasıl ilerliyor?

Sesin gerçek zaman çizelgesinin sahibi Android Media3 / ExoPlayer oynatıcısıdır. Şarkı sözü ekranı ayrı bir ses saati üretmez; oynatıcının konumunu okur ve sözlerin zaman damgalarıyla karşılaştırır.

Akış:
1. LyricsScreen, oynatılan parçanın medya kimliği ve süresini LyricsRenderViewModel.bind çağrısıyla bağlar.
2. LyricsV2, Media3 oynatıcısına Player.Listener ekler. Parça değiştiğinde, konum atlandığında, oynatma/duraklatma durumu veya hız değiştiğinde söz saati gerçek oynatıcı konumuna yeniden eşitlenir.
3. Senkronize sözler ekrandayken withFrameNanos döngüsü her çizim karesinde currentPosition, playbackParameters.speed, isPlaying ve süre bilgisini alır.
4. LyricsPlaybackClock, iki oynatıcı örneği arasındaki geçen süreyi monotonic elapsedRealtimeNanos saatiyle ölçer. Oynatma hızını hesaba katarak ara karelerin zamanını tahmin eder.
5. Hesaplanan zaman, kullanıcının söz senkron kaydırmasıyla ve söz formatına ait küçük başlangıç telafisiyle birleştirilir. LyricsV2 bu değeri satır ve kelime zaman damgalarıyla karşılaştırarak aktif satır/kelime vurgusunu belirler.

Özet: Media3 müziği ve ana zaman çizelgesini yönetir; ZUNO aynı zaman çizelgesinden söz vurgusu üretir. Söz sistemi müziği ayrı bir akış olarak çalmaz.

## 2. Senkronizasyon saati

LyricsPlaybackClock her örnekte şu değerleri alır:
- sourcePositionMs: Media3 currentPosition veya kullanıcı sürüklerken slider önizleme konumu.
- sampleTimeNanos: SystemClock.elapsedRealtimeNanos örnekleme zamanı.
- speed: Media3 playbackParameters.speed.
- isAdvancing: Oynatıcı gerçekten çalıyorsa ve slider sürüklenmiyorsa true.
- durationMs: Biliniyorsa toplam parça süresi.

İlk örnek saati gerçek oynatıcı konumuna kurar. Sonraki örneklerde geçen monotonic süre oynatma hızıyla çarpılır. Örneğin 1,5× hızda 200 ms geçerse söz saati yaklaşık 300 ms ilerler.

Oynatıcı konumu ile tahmin arasında küçük fark varsa saat yumuşak düzeltme uygular. Fark 32 ms eşiğini aştığında büyük bir sıçrama kabul edilir ve gerçek konuma döner. Duraklatma, yeniden başlatma, hız değişikliği ve geriye seek de yeniden eşitleme noktasıdır. Konum sıfırın altına inemez ve bilinen parça süresini aşamaz.

Kullanıcı slider'ı sürüklerken gerçek oynatma saati ilerletilmez; önizlenen konum kullanılır. Sürükleme bittiğinde Media3'ten alınan gerçek konum yeniden temel alınır.

## 3. Satır ve kelime vurgusu

Hazırlanan her senkron satır başlangıç ve bitiş milisaniyelerini taşır. LRC/QRC gibi satır senkronlu biçimlerde aktif satır bu aralıklarla belirlenir. Kelime zaman damgası içeren kaynaklarda her kelimenin başlangıç/bitişi de korunur; böylece vurgunun satır boyunca kelime kelime ilerlemesi mümkündür.

ZUNO zaman damgalı kaynaklarda artık sabit bir başlangıç öne alma uygulamaz; LRC, QRC, YRC ve TTML zamanları doğrudan oynatıcı konumuyla karşılaştırılır. Böylece kaynağın kendi zaman damgalarına fazladan 300 ms eklenmez. Kullanıcının global veya parça bazlı senkron ayarı bu temel konumun üzerine ayrıca uygulanır. Düz metin sözlerde zaman damgası yoktur; bu nedenle otomatik satır/kelime senkronu yapılamaz.

## 4. ZUNO şarkı sözlerini nereden buluyor?

Uzak söz isteği, parçanın medya kimliği, şarkı adı, sanatçıları, albümü ve süresi kullanılarak tanımlanır. Bu bilgiler aynı zamanda istek önbelleğinin anahtarına da katılır; böylece farklı parçaların aynı adlı söz istekleri birbirinden ayrılır.

LyricsHelper kullanıcının Ayarlar'da belirlediği sağlayıcı sırasını okur. Kapalı sağlayıcılar atlanır. Paxsenix sağlayıcıları ayrıca etkinleştirme tercihi ve yapılandırılmış API anahtarı gerektirir. Kodda yer alan sağlayıcılar arasında Better Lyrics, Better Lyrics Portato, YouLy+, Binimum, LrcRed, LRCLIB, KuGou, Megalobiz, SimpMusic, Unison, Paxsenix Apple Music / Spotify / Musixmatch ve Musixmatch bulunur. YouTube altyazı ve lyrics kaynakları da taban sağlayıcı listesinde yer alır.

Aynı anda en fazla 6 sağlayıcı çalışır. Tek sağlayıcı için zaman sınırı 8 saniye, genel getirme turu için 12 saniyedir. Aynı medya isteği eşzamanlı olarak tekrar edilirse devam eden iş paylaşılır; bulunan sonuçlar önbelleğe alınır.

Medya dosyasına gömülü yerel sözler de mevcut yerel medya akışından kullanılabilir. Uzak kaynaklar için LyricsHelper sağlayıcıların döndürdüğü söz ve kaynak bilgisini bir araya getirir.

## 5. Hangi söz sonucu seçiliyor?

Sistem yalnızca ilk yanıtı körlemesine kullanmaz. Bulunan sonuçların senkron kalitesi değerlendirilir:

| Kaynak biçimi | İç kalite puanı | Anlamı |
|---|---:|---|
| Kelime senkronlu söz | 2 | Kelime başlangıç/bitiş zamanları var |
| TTML veya satır senkronlu LRC/QRC | 1 | Satır zamanları var |
| Düz metin | 0 | Zaman damgası yok |

Kalite eşitse Ayarlar'daki sağlayıcı sırası öncelik kazanır. Bunun öncesinde, LRC içinde açıkça bulunan başlık (ti), sanatçı (ar), albüm (al) ve süre (length) etiketleri istenen parçayla karşılaştırılır. Güçlü başlık + sanatçı eşleşmesi, başka kayıt/sürüm için dönen daha yüksek senkron kalitesindeki sözün önüne geçebilir. Canlı, remix, akustik ve benzeri sürüm etiketleri de karşılaştırılır. Metadata etiketi bulunmayan sağlayıcı sonucu nötr kabul edilir; parça isteğinde sanatçı veya albüm bilgisi yoksa bu alanlar için negatif puan verilmez. Sağlayıcı adı, yazar ve kaynak bağlantısı mevcutsa sonuçla birlikte saklanır.

Bu eşleştirme yüzde yüz doğruluk garantisi vermez: birçok sağlayıcı metadata etiketi döndürmez veya yanlış metadata sağlayabilir. Yanlış söz görünürse farklı sağlayıcı denemek, parça sanatçı/albüm bilgisini kontrol etmek ya da sözleri yeniden aratmak gerekir.

## 6. Gelen sözün ekrana hazırlanması

PrepareLyricsUseCase saklanan metnin biçimini tanır:
- TTML: Zamanlı satırlar, kelime segmentleri, arka vokal/ikinci ses, çeviri, konuşmacı ve dil yönü gibi ek bilgiler ayrıştırılır.
- LRC/QRC: Satır zamanları ayrıştırılır. Kelime segmentleri varsa kelime zamanlarına dönüştürülür. Eksik satır bitişleri bir sonraki satır veya güvenli varsayılan süreyle tamamlanır.
- YRC: Satır başlangıç/süre bilgisi ve her kelimenin başlangıç/süre etiketi ayrı ayrı ayrıştırılır; kelime zamanları kaybolmadan oynatıcı zaman çizelgesine aktarılır.
- Düz metin: Boş satırlar temizlenir ve satırlar zaman damgası olmadan hazırlanır.

Kelime kaynağındaki zamanlar hazırlama aşamasında milisaniyeye dönüştürülür. Hazırlanan satırlar daha sonra LyricsV2 tarafından oynatma zaman çizelgesine bağlanır.

## 7. Doğrulama ve bilinen sınırlar

Bu değişiklik seti LyricsPlaybackClock için ara örnek interpolasyonu, duraklatıp devam etme, geriye seek, hız değişikliği ve bilinen parça süresinde sınırlandırma testleri ekler.

Kaynak veriye bağlı sınırlar:
- Sağlayıcı yalnızca düz metin veriyorsa gerçek zamanlı satır/kelime senkronu üretilemez.
- LRC çoğunlukla satır zamanlarını verir; kelime vurgusu için kelime zamanlı kaynak gerekir.
- YRC satırlarının kelime etiketleri ayrıştırma sırasında kaybolursa şarkı yalnızca satır bazında vurgulanır; bu nedenle YRC kelime zamanları için regresyon testi bulunur.
- Kaynak yanlış parçaya ait metadata döndürürse uygulama yanlış söz eşleştirebilir.
- İnternet yoksa uzak sağlayıcılara erişilemez; varsa yerel veya daha önce saklanmış söz kullanılabilir.

Doğru senkron hem Media3 oynatıcı konumunun doğru okunmasına hem de söz kaynağında yeterli zaman damgası bulunmasına bağlıdır.
