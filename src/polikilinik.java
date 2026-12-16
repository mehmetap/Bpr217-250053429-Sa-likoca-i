import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

class Poliklinik {
    private Set<Hasta> kayitliHastalar = new HashSet<>();
    private List<Randevu> randevular = new ArrayList<>();
    private Map<Bolum, Kuyruk<Randevu>> bekleyenler = new HashMap<>();

    // Hasta zaten kayıtlıysa false döndürür (equals/hashCode hasta numarasına göre)
    public boolean hastaKaydet(Hasta hasta) {
        return kayitliHastalar.add(hasta);
    }

    // Main'in küme boyutunu yazdırabilmesi için eklendi
    public int kayitliHastaSayisi() {
        return kayitliHastalar.size();
    }

    public Randevu randevuOlustur(Hasta hasta, Bolum bolum, String saat) {
        if (!kayitliHastalar.contains(hasta)) {
            throw new IllegalArgumentException("Hasta kayıtlı değil: " + hasta);
        }
        // Önce randevu oluşturulur; saat/bölüm geçersizse hiçbir koleksiyon değişmez
        Randevu randevu = new Randevu(hasta, bolum, saat);
        randevular.add(randevu);

        if (!bekleyenler.containsKey(bolum)) {
            bekleyenler.put(bolum, new Kuyruk<Randevu>());
        }
        bekleyenler.get(bolum).ekle(randevu);
        return randevu;
    }

    public Randevu siradakiniCagir(Bolum bolum) {
        if (!bekleyenler.containsKey(bolum) || bekleyenler.get(bolum).bosMu()) {
            System.out.println(bolum + " bölümünde bekleyen hasta yok");
            return null;
        }
        Randevu randevu = bekleyenler.get(bolum).siradakiniAl();
        randevu.durumGuncelle(RandevuDurumu.MUAYENEDE);
        System.out.println("Sıradaki hasta: " + randevu.getHasta().getAdSoyad());
        return randevu;
    }

    public Map<Bolum, Integer> bolumBazindaBekleyenSayisi() {
        Map<Bolum, Integer> sonuc = new HashMap<>();
        Bolum[] tumBolumler = Bolum.values();
        for (int i = 0; i < tumBolumler.length; i++) {
            Bolum bolum = tumBolumler[i];
            if (bekleyenler.containsKey(bolum)) {
                sonuc.put(bolum, bekleyenler.get(bolum).boyut());
            } else {
                sonuc.put(bolum, 0);
            }
        }
        return sonuc;
    }

    // En çok bekleyeni olan bölüm; eşitlikte enum sırasında önce gelen, hiç bekleyen yoksa null
    public Bolum enKalabalikBolum() {
        Map<Bolum, Integer> sayilar = bolumBazindaBekleyenSayisi();
        Bolum enKalabalik = null;
        int enCok = 0;
        Bolum[] tumBolumler = Bolum.values();
        for (int i = 0; i < tumBolumler.length; i++) {
            int sayi = sayilar.get(tumBolumler[i]);
            if (sayi > enCok) {   // kesin büyük: eşitlikte önceki bölüm korunur
                enCok = sayi;
                enKalabalik = tumBolumler[i];
            }
        }
        return enKalabalik;
    }

    public int tahminiBeklemeDakikasi(Bolum bolum) {
        if (!bekleyenler.containsKey(bolum)) {
            return 0;
        }
        return bekleyenler.get(bolum).boyut() * bolum.getMuayeneDakikasi();
    }

    // Asıl liste oluşturulma sırasını korur; kopya sıralanıp yazdırılır
    public void randevulariSiraliYazdir(Comparator<Randevu> karsilastirici) {
        List<Randevu> kopya = new ArrayList<>(randevular);
        kopya.sort(karsilastirici);
        Yardimci.listeyiYazdir("Sıralı randevular", kopya);
    }
}