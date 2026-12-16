import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        System.out.println("BPR217 Ödev 4 | MEHMETCAN SÜTSATAN | Öğrenci No.250053429");
        System.out.println();
        System.out.println("=== Bölümler ve muayene süreleri ===");
        Bolum[] tumBolumler = Bolum.values();
        for (int i = 0; i < tumBolumler.length; i++) {
            System.out.println(tumBolumler[i] + " - " + tumBolumler[i].getMuayeneDakikasi() + " dk");
        }
        System.out.println();
        Poliklinik poliklinik = new Poliklinik();
        List<Hasta> hastaListesi = new ArrayList<>();

        Hasta aliYilmaz = new Hasta(100001, "Ali Yılmaz", 1985);
        Hasta ayseKaya = new Hasta(100002, "Ayşe Kaya", 1990);
        Hasta mehmetDemir = new Hasta(100003, "Mehmet Demir", 1978);
        Hasta zeynepCelik = new Hasta(100004, "Zeynep Çelik", 2001);
        Hasta canArslan = new Hasta(100005, "Can Arslan", 1969);
        Hasta elifSahin = new Hasta(100006, "Elif Şahin", 1995);
        Hasta burakOzturk = new Hasta(100007, "Burak Öztürk", 1982);
        Hasta selinAydin = new Hasta(100008, "Selin Aydın", 2010);
        Hasta denizKorkmaz = new Hasta(100009, "Deniz Korkmaz", 1975);

        hastaListesi.add(aliYilmaz);
        hastaListesi.add(ayseKaya);
        hastaListesi.add(mehmetDemir);
        hastaListesi.add(zeynepCelik);
        hastaListesi.add(canArslan);
        hastaListesi.add(elifSahin);
        hastaListesi.add(burakOzturk);
        hastaListesi.add(selinAydin);
        hastaListesi.add(denizKorkmaz);

        System.out.println("=== Hasta kaydı ===");
        for (int i = 0; i < hastaListesi.size(); i++) {
            poliklinik.hastaKaydet(hastaListesi.get(i));
        }
        System.out.println("Kayıtlı hasta sayısı: " + poliklinik.kayitliHastaSayisi());

        Hasta ayniNumaraliHasta = new Hasta(100001, "Ali Yılmaz (tekrar kayıt)", 1985);
        boolean tekrarKayitSonucu = poliklinik.hastaKaydet(ayniNumaraliHasta);
        System.out.println("Aynı numaralı hastayı kaydetme sonucu: " + tekrarKayitSonucu);
        System.out.println("Kümenin boyutu: " + poliklinik.kayitliHastaSayisi());
        System.out.println();
        System.out.println("=== Randevu oluşturma ===");
        List<Randevu> olusturulanRandevular = new ArrayList<>();
        olusturulanRandevular.add(poliklinik.randevuOlustur(aliYilmaz, Bolum.DAHILIYE, "09:00"));
        olusturulanRandevular.add(poliklinik.randevuOlustur(ayseKaya, Bolum.DAHILIYE, "09:15"));
        olusturulanRandevular.add(poliklinik.randevuOlustur(mehmetDemir, Bolum.DAHILIYE, "10:30"));
        olusturulanRandevular.add(poliklinik.randevuOlustur(zeynepCelik, Bolum.GOZ, "08:45"));
        olusturulanRandevular.add(poliklinik.randevuOlustur(canArslan, Bolum.GOZ, "09:30"));
        olusturulanRandevular.add(poliklinik.randevuOlustur(ayseKaya, Bolum.GOZ, "14:00"));
        olusturulanRandevular.add(poliklinik.randevuOlustur(elifSahin, Bolum.ORTOPEDI, "11:00"));
        olusturulanRandevular.add(poliklinik.randevuOlustur(burakOzturk, Bolum.ORTOPEDI, "09:45"));
        olusturulanRandevular.add(poliklinik.randevuOlustur(selinAydin, Bolum.ORTOPEDI, "10:15"));
        olusturulanRandevular.add(poliklinik.randevuOlustur(zeynepCelik, Bolum.ORTOPEDI, "15:30"));
        olusturulanRandevular.add(poliklinik.randevuOlustur(aliYilmaz, Bolum.KBB, "13:00"));
        olusturulanRandevular.add(poliklinik.randevuOlustur(denizKorkmaz, Bolum.KBB, "08:30"));
        System.out.println("Oluşturulan randevu sayısı: " + olusturulanRandevular.size());

        Hasta kayitsizHasta = new Hasta(999999, "Kayıtsız Hasta", 1970);
        try {
            poliklinik.randevuOlustur(kayitsizHasta, Bolum.GOZ, "12:00");
        } catch (IllegalArgumentException hata) {
            System.out.println("Hata yakalandı: " + hata.getMessage());
        }
        System.out.println();

        System.out.println("=== Bekleme durumu (çağrılardan önce) ===");
        bekleyenBilgileriniYazdir(poliklinik);
        System.out.println();

        System.out.println("=== Hasta çağırma ===");
        Randevu cagrilanDahiliyeRandevusu = poliklinik.siradakiniCagir(Bolum.DAHILIYE);
        Randevu cagrilanOrtopediRandevusu = poliklinik.siradakiniCagir(Bolum.ORTOPEDI);

        cagrilanDahiliyeRandevusu.durumGuncelle(RandevuDurumu.TAMAMLANDI);
        cagrilanOrtopediRandevusu.durumGuncelle(RandevuDurumu.GELMEDI);
        System.out.println("Dahiliye randevusu: " + cagrilanDahiliyeRandevusu);
        System.out.println("Ortopedi randevusu: " + cagrilanOrtopediRandevusu);

        try {
            cagrilanDahiliyeRandevusu.durumGuncelle(RandevuDurumu.MUAYENEDE);
        } catch (IllegalStateException hata) {
            System.out.println("Hata yakalandı: " + hata.getMessage());
        }
        System.out.println();

        System.out.println("=== Bekleme durumu (çağrılardan sonra) ===");
        bekleyenBilgileriniYazdir(poliklinik);
        System.out.println();

        System.out.println("=== Randevular: saate göre ===");
        poliklinik.randevulariSiraliYazdir(new SaateGoreKarsilastirici());
        System.out.println();
        System.out.println("=== Randevular: bölüme ve saate göre ===");
        poliklinik.randevulariSiraliYazdir(new BolumVeSaateGoreKarsilastirici());
        System.out.println();
        Yardimci.listeyiYazdir("Kayıtlı hastalar", hastaListesi);
        System.out.println();
        Yardimci.listeyiYazdir("Tüm randevular", olusturulanRandevular);
    }
    private static void bekleyenBilgileriniYazdir(Poliklinik poliklinik) {
        Map<Bolum, Integer> bekleyenSayilari = poliklinik.bolumBazindaBekleyenSayisi();
        Bolum[] tumBolumler = Bolum.values();

        System.out.println("Bölüm başına bekleyen sayısı:");
        for (int i = 0; i < tumBolumler.length; i++) {
            System.out.println("  " + tumBolumler[i] + ": " + bekleyenSayilari.get(tumBolumler[i]));
        }

        Bolum enKalabalikBolum = poliklinik.enKalabalikBolum();
        if (enKalabalikBolum == null) {
            System.out.println("En kalabalık bölüm: yok (bekleyen hasta bulunmuyor)");
        } else {
            System.out.println("En kalabalık bölüm: " + enKalabalikBolum);
        }

        System.out.println("Tahmini bekleme süreleri:");
        for (int i = 0; i < tumBolumler.length; i++) {
            System.out.println("  " + tumBolumler[i] + ": "
                    + poliklinik.tahminiBeklemeDakikasi(tumBolumler[i]) + " dk");
        }
    }
}
