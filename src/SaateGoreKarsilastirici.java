import java.util.Comparator;

class SaateGoreKarsilastirici implements Comparator<Randevu> {
    @Override
    public int compare(Randevu birinci, Randevu ikinci) {
        return birinci.getSaat().compareTo(ikinci.getSaat());
    }
}

class BolumVeSaateGoreKarsilastirici implements Comparator<Randevu> {
    @Override
    public int compare(Randevu birinci, Randevu ikinci) {
        int sonuc = birinci.getBolum().compareTo(ikinci.getBolum());
        if (sonuc != 0) {
            return sonuc;
        }
        return birinci.getSaat().compareTo(ikinci.getSaat());
    }
}