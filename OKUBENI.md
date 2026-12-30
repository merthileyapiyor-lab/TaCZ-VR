# TACZ VR Compat (Vivecraft x TACZ)

Minecraft **Forge 1.19.2** modu (1.20.1 sürümü ayrı jar). Vivecraft ile VR'da TACZ silahlarını gerçek silah gibi elinde tutmanı sağlar.

## Kontroller (Quest varsayılan tuşları)

| Ne | Nasıl |
|---|---|
| Ateş | Sağ tetik |
| Nişan | Gez-arpacığı / dürbünü gözünün önüne getir |
| Reload | **A** (TACZ'ın normal animasyonlu reload'u, her silahta) |
| Şarjörü çıkar | **A**'ya bas ya da sol elin boşken silahın şarjörünü **grip** ile çek (içindeki mermiler envantere döner) |
| Yeni şarjör al | Sol elini belindeki cebe götür, **grip**'i basılı tut (elinde şarjör belirir) |
| Şarjörü tak | Şarjörü silahın şarjör yuvasına değdir (kendiliğinden oturur) |
| Mermiyi namluya sür | Namlu boşsa: sol elinle gövdenin üstünü (sürgü/kurma kolu) grip ile tut, geri çek, bırak |
| Dipçik / süngü vuruşu | Silahı hızlıca ileri it |
| İki elle tutma | Sol elini el koruyucusuna, namlu hattına yakın getir |
| Aksesuar tak | Aksesuarı (dürbün, susturucu, dipçik...) sol eline al. Silahta gideceği yerde koyu yeşil bir işaret belirir; sol elini oraya ~15 cm yaklaştır, **kendiliğinden takılır** (tuş yok, titreşim ve ses gelir). İşaret kırmızıysa o aksesuar bu silaha uymuyor. Takılı dürbünün yerine yenisini götürürsen değiştirir, eskisi eline gelir |
| Aksesuar çıkar | Sol elin boşken takılı aksesuarın yanına götür (sarı işaret), **grip**'i ~1 saniye basılı tut, sol eline gelir |
| Silahı ver | Silahı (ya da mermi/aksesuarı) arkadaşının eline uzat, **grip** |

Elle modda **A** sadece şarjörü düşürür, gerisini elinle yaparsın. Otomatik modda A normal reload yapar. İki modu `/taczvr reload` ile değiştir. İki elinde de silah varsa A ikisini de normal doldurur.

**Aksesuarı sol ele almak:** Aksesuarı hotbar'dan seç (sağ elinde olsun) ve sol elini omzunun arkasına götür. Vivecraft iki elindekini yer değiştirir. Sonra hotbar'dan silahı seç. Ya da **X** ile envanteri açıp aksesuarı kalkan yuvasına koy.

Sol elinde dürbün, mermi ya da elle tuttuğun bir şarjör varken silah "iki el" moduna geçmez, yani aksesuar takarken silah dönmez.

## Diğer özellikler

- **Elde 3D silah:** Kabza kontrolcüde, namlu kontrolcünün gösterdiği yönde. Reload, ateş ve sürgü animasyonları oynar.
- **Namludan ateş:** Mermi namludan, silahın baktığı yöne çıkar. Gez-arpacık hattı `zeroDistance` mesafesinde (25 blok) mermi yoluyla kesişir.
- **Çalışan dürbün:** Büyüten dürbünlerden bakınca merceğin içinde gerçekten yakınlaşmış görüntü ve nişangah görünür (büyütme dürbünün kendi değeri: 2.5x, 4x, 8x...). Kırmızı nokta ve holografik nişangahlar normal çalışır.
- **Eller silahın üstünde:** Kendi VR görüşünde Vivecraft'ın silahın içinde kalan eli gizlenir; yerine kabzayı (iki elle tutarken ön tutamağı da) kavrayan eller çizilir. Reload sırasında sol el TACZ animasyonuyla şarjörü taşır.
- **Kol omuza bağlı:** Başkalarının gözünde VR oyuncusunun kolu omuzdan uzanır, yumruğu kabzayı tutar (dirsekli ve dirseksiz Vivecraft modellerinde). Silah havada süzülmez, kol da silahı yutmaz. Bu görüntü izleyenin bilgisayarında çizildiği için arkadaşlarında da aynı sürüm olmalı.
- **Diğer oyuncular:** VR oyuncularının silahı elinde 3D, nişan aldığı yöne dönük görünür. Ateş edince ağız alevi ve sürgü animasyonu, reload'da TACZ reload animasyonu oynar; elle şarjör değiştirirken şarjörün çıktığını ve elindeki yeni şarjörü görürler.
- **Vuruş hissi:** Mermin bir şeye isabet edince kolun titrer ve vuruş sesi gelir; kafaya isabette daha güçlü, öldürünce uzun bir titreşim. Kapatmak için `hitFeedback = false`.
- **AK şarjörü eğilerek takılır:** AK ailesinde (`ak47`, `ak74m`, `rpk`, `svd`, silah paketlerindeki AK'lar da) şarjör gerçekteki gibi: alt ucu öne eğik yaklaştır, takılınca geriye yatır, klik. Çıkarmak için şarjörü tut ve öne devir. Hangi silahlar olduğunu `/taczvr config tiltMagazines` gösterir; `none` yazarsan bütün şarjörler düz girer.
- **Elinde iki bıçak mı var?** Bir oyuncu gövdesi ya da kaynak paketi LesRaisins / DeltaForce eşyalarını zaten elinde çiziyorsa `/taczvr config lrItemsInHand off` bizimkini gizler.
- **Elle mi, otomatik mi?** VR'da ilk açılışta mod nasıl doldurmak istediğini sorar; `/taczvr reload` yeniden sorar. **Elle** seçersen her şey elle: reload tuşu (A) sadece şarjörü düşürür, yenisini belindeki cepten alırsın (silahı tutmayan elinin tarafında; silahın mermiye ihtiyacı varsa ve envanterinde varsa orada görünür), takarsın, namlu boşsa sürgüyü çekersin. **Otomatik** seçersen silah boşalınca kendi kendine dolar.
- **Elle mermi doldurma:** Değişecek şarjörü olmayan silahlar (altıpatlar, pompalı, sürgülü) aynı cepten mermi alır: grip'i basılı tutup silaha dokundur, her dokunuşta bir mermi ya da bir avuç girer. Kapatmak için `handRounds = false`.
- **Sırttan silah çekme:** Silah elinde silah yokken o eli omzunun arkasına götür ve grip'e bas: en son tuttuğun silah titreşimle eline gelir. Hotbar'daysa o seçilir, envanterin içindeyse elindekiyle yer değiştirir. Silah eli ana elindir, solaksan sol el. Bu sırada Vivecraft'ın o eldeki sırt çantası geçişi devreye girmez. Kapatmak için `backDraw = false`.
- **VR konforu:** TACZ'ın kamerayı döndüren geri tepmesi ve yürürken silahı sallaması kapalı; silah yukarı teper ve titreşim verir. HUD nişangahı gizli, silahla savurunca blok kırma kapalı.

## Hangi parça hangi silaha uyar

VR'da elinde bir aksesuar (dürbün, susturucu, şarjör, lazer…) tutarken elinin üstünde küçük bir yazı çıkar:
- **✔ Elindeki silaha uyar** ya da **✘ Elindeki silaha uymaz**
- **Uyar:** envanterindeki uyan silahlar, hotbar numarasıyla (çantadakiler "çanta" diye)
- Hiçbirine uymuyorsa: **Envanterindeki hiçbir silaha uymaz**

Kapatmak için `attachmentHints = false`.

## Çift tabanca

İki eline de bir TACZ silahı al (sağ elde bir silah olmalı). Sol eldeki silah sol kontrolcüde durur ve **sol tetikle** ateşlenir. Tabancalar her çekişte bir, otomatik silahlar basılı tuttukça ateş eder. Sol silahın kendi şarjörü var, **A**'ya basınca ikisi birden dolar (sol olan ~1,5 sn'de). Sol elinde silah varken sol tetik ışınlanma yapmaz. Diğer oyuncular sol silahını, sesini ve alevini görür. Kapatmak için sunucu ayarında `dualWield = false`.

## TaCZ VR eşyaları

Hepsi yaratıcı envanterde kendi **TaCZ VR** sekmesinde (VR gözlüklü logo), hepsinin tarifi var. Gözlük dışında hepsi elde, yerde ve atılınca **gerçek 3D model** (pimi, kolu, sapı, anteni olan); envanterde küçük resim olarak görünür. Atılan bombalar havada takla atar, yere düşünce yan yatar.

- **El bombası** (tarif: üstte demir parçacığı, ortada demir-barut-demir, altta demir → 2 bomba): **A**'ya basınca pim çekilir ve fitil yanar (4 sn). Kolunu savurup **A**'yı bırak: bomba elinin gittiği yöne, savurma hızınla uçar, sekerek düşer. Çok beklersen elinde patlar. VR dışında baktığın yöne atılır. Blok kırmaz (`grenade breaksBlocks` ile açılabilir).
- **Flaş bombası** (barut yerine parlak taş tozu): Aynı şekilde atılır, 2,5 saniyede patlar. Gören oyuncuların ekranı bembeyaz olur, zil sesi gelir, yavaşça açılır. Ne kadar yakınsan ve ne kadar dik bakıyorsan o kadar kötü; arkanı dönersen az, duvar arkasındaysan neredeyse hiç etkilemez. VR'da iki gözün de beyazlar. Yakındaki yaratıklar 4 saniye sersemler, seni göremez. Gece görüş gözlüğü takılıyken daha da kötü.
- **Sis bombası** (barut yerine beyaz yün): 2 saniyede açılır, 20 saniye boyunca büyük bir duman bulutu çıkarır. Yaratıklar dumanın içini ve arkasını göremez, iskeletler duman arkasına ok atamaz.
- **Savaş bıçağı** (demir + çubuk, çapraz): Hızlı vurur. VR'da bıçağı ileri **saplamak** yeter; yavaş itmek saplama sayılmaz. Arkadan saplarsan **2,5 kat hasar**.
- **Sağlık iğnesi** (cam şişe + parlayan karpuz + demir parçacığı → 2): 4 kalp iyileştirir, biraz can yenileme verir. VR'da iğneyi **diğer kolunun ön koluna** ya da bir arkadaşına batır. VR dışında basılı tutup kendine, arkadaşına sağ tıklayıp ona.
- **Gece görüş gözlüğü** (demir-kızıltaş-demir, altında iki yeşil cam): Kask yerine takılır. Açıkken karanlıkta görürsün, görüntü yeşildir. Aç/kapa: **B** tuşu (Vivecraft ayarlarında kontrolcüye atanabilir) ya da VR'da **elini gözlüğe götürüp grip**.
- **Kan görüşü gözlüğü** (demir-mayalanmış örümcek gözü-demir, altında iki kırmızı cam): Kask yerine takılır. VR'da **silah elini kafanın yanına götür** (sağ elini kafanın sağına, solaksan sol elini soluna): dünya koyu kırmızıya döner, **görüş mesafen** (render distance) içindeki bütün canlılar **duvarların arkasından bile** kırmızı parlar (12 chunk = 192 blok). Elini çekince yavaşça kaybolur. Nişan alırken el yüzün önünde olduğu için kendiliğinden açılmaz. VR dışında **K** tuşunu basılı tut. Açılınca bir kalp atışı sesi gelir, kol titrer. Fikir Vampirism'in blood vision'ından, kod bu modun kendi kodudur.
- **Çift görüş gözlüğü**: Gece görüş ve kan görüşü gözlüğü bir arada. Birini takarken diğerini envanterde **üstüne bırak**, birleşirler (ya da ikisini çalışma masasına koy). VR'da **kafanın sağı** gece görüşü: elini oraya götür ve grip ile aç/kapa (ya da **B**). **Kafanın solu** kan görüşü: elini orada tuttuğun sürece (ya da **K**). İkisi aynı anda açık olabilir; kan görüşü açıkken yeşil renk çekilir, resim kararmasın diye.
- **Kanca** (üç demir, tuzak kancası, kayış): **A** / sağ tık ile elinin gösterdiği yere fırlatılır (VR dışında baktığın yere), görüş mesafen (render distance) kadar uzağa, yani görebildiğin her yere gider, tıkladığın an takılır. Bir bloğa takılınca seni oraya çeker, orada asılı kalırsın, düşme hasarı birikmez. Tekrar **A** ile bırakırsın. Elinden bırakırsan ip kopar. **Carry On** ile bir şeyi ya da birini taşırken (o zaman iki elin de boş olmak zorunda) kancanın **envanterinde** olması yeter: **A** ile uzağa nişan alırsan kanca fırlar, taşıdığınla birlikte çekilirsin, tekrar **A** bırakır. Yakındaki bir bloğa **A** her zamanki gibi taşıdığını yere koyar.
- **Telsiz** (üstte paratoner, ortada bakır-kızıltaş-bakır, altta bakır-demir-bakır): Elindeyken **kullan tuşunu basılı tut**: telsiz ağzına kalkar, konuştuğun her şeyi envanterinde telsiz olan herkes duyar, ne kadar uzakta olursa olsun. Ses telsiz gibi cızırtılı gelir, basınca ve bırakınca "klik" sesi olur, ekranda kaç kişinin duyduğu yazar. VR'da telsizi **ağzına götürmen** yeterli. Takım maçında sadece takım arkadaşların duyar. 6 bloktan yakındakiler seni zaten normal sesle duyar, telsizden ikinci kez gelmez. Telsiz sesinin seviyesini Simple Voice Chat ayarlarında "Telsiz" kaydırıcısından ayarlayabilirsin.

**Telsiz için Simple Voice Chat gerekir** (`voicechat-forge-1.19.2-2.6.17.jar`). Herkes kurmalı. İlk açılışta **V**'ye basıp Simple Voice Chat'in kurulumunu bitirin, yoksa ses kapalı sayılır. SVC olmadan mod normal çalışır, sadece telsiz konuşmaz.

## Kalkan, lazer
- **Kalkan:** Sol elindeki normal kalkanı merminin önüne tuttuğun an kurşunu durdurur, "kullanmana" gerek yok. İndirirsen mermi geçer.
- **Görünen lazer:** Silahında lazer takılıysa kırmızı ışını ve noktası herkese (sana da) görünür.

## Oyun menüsü (op / dünyayı açan / güvenilen oyuncular)

ESC menüsünün sol üstünde **⚔ Oyun** butonu çıkar (op'lara, dünyayı açan kişiye ve `config/taczvr-common.toml` içindeki `[trusted] players` listesindeki UUID'lere; varsayılan olarak listede modun yapımcısı avcibora var, silinirse yetkisi gider). Her oyunda 3 saniyelik geri sayım var (bu sürede kimse hasar almaz) ve canı 0'a inen **ölmez, eşyası gitmez**. Oyundan çıkan izleyiciye geçer, oyun bitince herkes eski oyun moduna döner ve iyileşir. **Oyunu durdur** ile istediğin an bitirebilirsin.

- **İlk düşen kaybeder:** Herkes savaşır, biri düşünce oyun biter, kazanan ekranda yazar.
- **Son kalan kazanır:** Düşen oyundan çıkar, en son ayakta kalan kazanır.
- **Takım maçı:** Oyuncular rastgele kırmızı ve mavi takıma ayrılır (isimler renkli). Takım arkadaşını vuramazsın. Düşen oyundan çıkar, bir takımda kimse kalmayınca diğeri kazanır. En az 2 oyuncu lazım.
- **3 can hakkı:** Herkesin 3 canı var. Düşünce bir can gider, hemen iyileşirsin ve 3 saniye hasar almazsın. Canı biten çıkar, son canı kalan kazanır.
- **Zombi dalgaları:** Birlikte zombilere karşı. Her dalgada zombi sayısı artar (4, 6, 8…), 4. dalgadan sonra bazıları kılıçlı. Son 2 zombi parlar. Oyuncular birbirine (ve kendi bombasıyla kendine) hasar veremez. Zorluk Barışçıl olmamalı.
  - **Yere düşme:** Canı biten ölmez, yere düşer ve sürünür. Yerdeyken hasar almaz, zombiler onu görmez, parlar. 30 saniye içinde bir arkadaşı yanında **3 saniye çömelirse** (VR'da elini ona değdirirse) ya da **sağlık iğnesini batırırsa** kalkar. Kalkamazsa oyundan çıkar ve izler. Herkes yere düşerse oyun biter. Dalga bitince yerdekiler kendiliğinden kalkar.
  - **Puan ve dükkan:** Zombi başına 25, boss 300, arkadaşını kaldırmak 50, her dalga sonu herkese dalga × 50 puan. Puanlar sağdaki tabloda. Dalga arasında (15 sn) dükkan kendiliğinden açılır (sonra **J** ile), puanla silah, mermi, bomba, iğne, bıçak alırsın. Herkes **Hazırım** derse sıradaki dalga hemen gelir. **Puanla aldığın her şey oyun bitince geri alınır**; satın aldığın silaha kendi dürbününü taktıysan dürbün sana geri verilir.
  - **Boss:** Her 5 dalgada bir netherite kasklı, kılıçlı, çok canlı bir **Dev Zombi** gelir, üstte can barı çıkar.

## Solak oyuncular

Minecraft'ta **Ana El: Sol** (Main Hand: Left) seçen oyuncular için:

- **Düz ekranda:** Birinci şahısta silah ekranın soluna aynalanır, nişangah ortada kalır.
- **Başkalarının gözünde:** TACZ solak oyuncunun silahını hiç çizmiyordu (eli boş görünüyordu). Artık silah sol elinde görünür. Bu görüntü izleyenin bilgisayarında çizilir, o yüzden herkeste aynı sürüm olmalı.
- **VR'da:** Vivecraft'ta solak modu açıksa kabzayı sol kol, ön tutamağı sağ kol tutar.

Kapatmak için `leftHandedGuns = false`.

## Atmosfer

- **Yankı:** Mağarada ve kapalı yerde silah sesi yankılanır, açıkta kuru çıkar (`gunEcho`).
- **Mermi vızıltısı:** Başkasının mermisi kafanın yakınından geçince vızıldar.
- **Ağız alevinin ışığı:** Karanlıkta ateş edince etraf bir anlığına aydınlanır (`muzzleLight`).
- **Çak bir beşlik:** VR'da elini hızla arkadaşının eline vur: şaplak sesi herkese duyulur, kıvılcım çıkar, ikinizin de kolu titrer (arkadaşın VR'sız olsa da olur) (`highFive`).

## Özel menü (izinli oyuncular)

Dünyanın/sunucunun `config/taczvr-common.toml` dosyasında `[assist] players` listesindeki oyuncular ve `[trusted] players` listesindeki UUID'ler için (op gerekmez; varsayılan olarak avcibora) ESC menüsünün sol üstünde bir buton çıkar:

- **Aim assist (kilitlenme):** Silahı kabaca yönelttiğin taraftaki (75° içinde) görünen **en yakın oyuncuya** kilitlenir; oyuncu yoksa silahın baktığı yere yakın yaratığa. Saçma olmaz, mermi uçarken hedefi takip eder, kaçan hedefi de vurur.
- **Sınırsız mermi (reload yok):** Silah hep dolu kalır.
- **Hedefleri parlat:** 96 blok içindeki canlılar duvar arkasından da parlar.

Listede olmayanlar butonu görmez. Başkasının sunucusunda o sunucunun listesi geçerlidir.

## EnhancedVisuals ile birlikte

1.20.1'de denendi; 1.19.2'de denenmedi.

EnhancedVisuals (kan sıçraması, patlama bulanıklığı, açken soluk renkler) bu efektleri bütün ekrana çizer. VR'da o "ekran" Vivecraft'ın elindeki HUD paneli olduğu için panel simsiyah oluyor, kan lekeleri de üstünde kalıyordu. TaCZ VR, VR'dayken EnhancedVisuals'ın görüntüsünü kapatır; sesleri (kalp atışı, patlama çınlaması) devam eder. Düz ekranda her şey eskisi gibi. EnhancedVisuals'ın kendisi değiştirilmez.

## LesRaisins Tactical Equipments ile birlikte

Minecraft 1.19.2'de bu kısım bir şey yapmaz: LesRaisins (ve onun üstüne kurulan paketler) sadece 1.20.1 için var.

LesRaisins Tactical Equipments (TACZ eklentisi) yüklüyse, onun bıçakları, sopası, bombaları, sağlık malzemeleri ve kalkanı VR'da elinde **3D** görünür. Kendi modu bunları birinci şahısta sadece kendi el animasyonuyla çiziyor, VR'da o çalışmadığı için eşyalar görünmüyordu. Bu mod onları VR elinde, sapı yumruğunun içinde olacak şekilde çizer; bıçak elinin baktığı yöne bakar. LesRaisins'in kendisi değiştirilmez ve bu modun içinde yoktur; ayrı olarak kurulur. Düz ekranda her şey LesRaisins'in kendi çizimidir. LesRaisins üstüne kurulan bıçak paketleri de (ör. **DeltaForce Melee Pack**) aynı şekilde VR'da elde görünür; 0.2.0 sürümünün bıçakları denendi.

**VR'da yakın dövüş:** bu silahlardan biri elindeyken kolunu salla, LesRaisins'in kendi saldırısı çalışır. Paketin hasar çarpanı, kombosu, bekleme süresi ve sesi gelir, saldırı da elinin baktığı yöne gider. Bıçağın doğrultusunda hızlıca ileri saplamak paketin **özel saldırısıdır** (DeltaForce'ta 1,5 kat hasar). Tetik de normal saldırı yapar. Vurunca kolun titrer. Vivecraft'ın sıradan yumruk vuruşu bu silahlarla kapalıdır, iki kere vurmaz. Paketin saldırıda seni ileri iten hareketi VR'da kapalıdır (mide bulandırmasın). Snap turn ve ışınlanma sallama sayılmaz. `lrMeleeSwing = false` ile eski haline döner.

## Kurulum

`mods` klasörüne şunlar:

1. `taczvr-1.19.2-1.4.15.jar` (bu mod; eski sürümü sil, iki sürüm aynı anda durmasın)
2. TACZ `tacz-1.19.2-1.1.4-hotfix` (1.19.2 için en yenisi)
3. **Vivecraft 1.19.2 Forge** — `vivecraft-1.19.2-1.3.15-forge.jar`
4. **Simple Voice Chat** — `voicechat-forge-1.19.2-2.6.17.jar` (telsiz için; olmasa da mod çalışır)

Forge 1.19.2 (43.x) gerekir. Her şey 1.20.1'deki gibi çalışır, TACZ 1.1.4'te olmayanlar hariç: lazer aksesuarı yok (lazer ışını da yok), tabanca dürbünü yok, dürbünlerin her büyütmede tek görüşü var.

**Güncelleme:** Yeni sürümler CurseForge'da ve GitHub'da (https://github.com/merthileyapiyor-lab/TaCZ-VR-releases) çıkar. Mod kendini güncellemez.

Çok oyunculu sunucuda mod **sunucuya da** kurulmalı. Mermi yönü, şarjör, aksesuar ve silah verme sunucuda işleniyor. Sunucu ve tüm oyuncular **aynı sürümü** kullanmalı. Tek oyunculuda ekstra bir şey gerekmez.

Diğer oyuncular seni silahla 3D görmek için Vivecraft kullanmalı. Mermi her durumda namludan çıkar, sunucuda Vivecraft olmasa bile.

## Gun pack'ler

TACZ gun pack'leri ayarsız çalışır: mod silah listesi tutmaz, her silahın modelindeki kemikleri (kabza, namlu ucu, nişangah, şarjör) TACZ'ın kendi birinci şahsı gibi okur. VR'da Cold War Guns, Classics Reborn, World War 2 ve Fallout fix ile denendi (218 silah): hepsi elde doğru durur, namludan nişan alır ve namlu ucundan ateş eder; ikisi hariç hepsinde şarjör elle de değişir (o ikisi **A** ile reload olur).

Bir paketin silahı elinde fazla büyük ya da küçükse `config/taczvr-client.toml` içindeki `scaleOverrides`'a kendi boyunu ekle, örneğin `"ww2:kar98k=1.2"`.

World War 2 paketinin zip'inde (1.0.4) bozuk isimli üç dosya var, TACZ açamıyor; zip'i `tacz` klasörüne çıkarınca yüklenir.

1.19.2'de paketin TACZ 1.1.4 için yapılmış olması gerekir; yeni paketlerin çoğu TACZ 1.1.5+ ister, o da sadece 1.20.1'de var.

## Hizalama ayarı (oyun içinde)

| Komut | Ne yapar |
|---|---|
| `/taczvr` | Mevcut değerleri gösterir |
| `/taczvr scale 0.3` | Silah boyutu (0.3 ≈ 80 cm AK) |
| `/taczvr grip 0 -0.01 0.03` | Kabzanın kontrolcüye göre yeri, metre (X sağ, Y yukarı, Z geri) |
| `/taczvr pitch 10` | Namluyu yukarı/aşağı eğer, derece |
| `/taczvr aimline` | Merminin gideceği yolu kırmızı çizgiyle gösterir |
| `/taczvr config` | Bütün istemci ayarlarını listeler. `/taczvr config <ayar>` birini ve ne işe yaradığını gösterir, `/taczvr config <ayar> <değer>` değiştirir (on/off, sayı ya da virgülle ayrılmış liste) |
| `/taczvr server` | Aynısı sunucu ayarları için: herkes bakabilir, sadece op'lar değiştirebilir |
| `/taczvr hands` | Silah tutarken eller: silahın üstünde (varsayılan) → Vivecraft'ın kendi elleri → hiç el yok (kendi kolları olan vücut modeli ya da paket kullananlar için, "3 kol" olmasın). Vivecraft'ta "Show Player Hands" kapalıysa silahta da el çizilmez |
| `/taczvr reset` | Varsayılanlara döner |

Tüm ayarlar `config/taczvr-client.toml` dosyasında (oyun açıkken düzenlenebilir). Her özellik oradan ayrı ayrı kapatılabilir.

## Bilinen sınırlar

- Oculus shader'larıyla dürbün görüntüsü artık paketin işi bittikten sonra çiziliyor (1.20.1'de Complementary Reimagined ile denendi, 1.19.2'de denenmedi). Kan görüşü shader'la denenmedi.
- Silah verme için elin arkadaşının eline yakınken tetik de "ver" olur (ateş etmez).
- Diğer oyuncular VR oyuncusunun şarjör değiştirmesini ve animasyonlarını görmez (silah onlara hep duruş pozunda görünür).
