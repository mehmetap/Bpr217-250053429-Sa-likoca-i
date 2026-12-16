class Hasta {
    private final int hastaNo;
    private final String adSoyad;
    private final int dogumYili;

    public Hasta(int hastaNo, String adSoyad, int dogumYili) {
        if (hastaNo < 100000 || hastaNo > 999999) {
            throw new IllegalArgumentException("Hasta no 6 haneli olmalı (100000-999999): " + hastaNo);
        }
        if (adSoyad == null || adSoyad.trim().isEmpty()) {
            throw new IllegalArgumentException("Ad soyad boş olamaz.");
        }
        if (dogumYili < 1900 || dogumYili > 2026) {
            throw new IllegalArgumentException("Doğum yılı 1900-2026 arasında olmalı: " + dogumYili);
        }
        this.hastaNo = hastaNo;
        this.adSoyad = adSoyad;
        this.dogumYili = dogumYili;
    }

    public int getHastaNo() { return hastaNo; }
    public String getAdSoyad() { return adSoyad; }
    public int getDogumYili() { return dogumYili; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Hasta diger = (Hasta) o;
        return hastaNo == diger.hastaNo;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(hastaNo);
    }

    @Override
    public String toString() {
        return adSoyad + " (No: " + hastaNo + ", Doğum yılı: " + dogumYili + ")";
    }
}

class Randevu {
    private final Hasta hasta;
    private final Bolum bolum;
    private final String saat;
    private RandevuDurumu durum;

    public Randevu(Hasta hasta, Bolum bolum, String saat) {
        if (hasta == null) {
            throw new IllegalArgumentException("Hasta null olamaz.");
        }
        if (bolum == null) {
            throw new IllegalArgumentException("Bölüm null olamaz.");
        }
        if (!saatGecerliMi(saat)) {
            throw new IllegalArgumentException("Saat 'SS:DD' biçiminde olmalı (örn. 09:30): " + saat);
        }
        this.hasta = hasta;
        this.bolum = bolum;
        this.saat = saat;
        this.durum = RandevuDurumu.BEKLIYOR;
    }

    private static boolean saatGecerliMi(String s) {
        if (s == null || s.length() != 5 || s.charAt(2) != ':') {
            return false;
        }
        char s1 = s.charAt(0), s2 = s.charAt(1), d1 = s.charAt(3), d2 = s.charAt(4);
        if (!Character.isDigit(s1) || !Character.isDigit(s2)
                || !Character.isDigit(d1) || !Character.isDigit(d2)) {
            return false;
        }
        int saatKismi = (s1 - '0') * 10 + (s2 - '0');
        int dakikaKismi = (d1 - '0') * 10 + (d2 - '0');
        return saatKismi <= 23 && dakikaKismi <= 59;
    }

    public Hasta getHasta() { return hasta; }
    public Bolum getBolum() { return bolum; }
    public String getSaat() { return saat; }
    public RandevuDurumu getDurum() { return durum; }

    public void durumGuncelle(RandevuDurumu yeniDurum) {
        if (durum.kapandiMi()) {
            throw new IllegalStateException("Randevu zaten kapanmış (" + durum + "), durum değiştirilemez.");
        }
        this.durum = yeniDurum;
    }

    @Override
    public String toString() {
        return saat + " - " + bolum + " - " + hasta.getAdSoyad() + " [" + durum + "]";
    }
}