import java.util.ArrayList;
import java.util.List;

class Kuyruk<T> {
    private final List<T> elemanlar = new ArrayList<T>();

    public void ekle(T eleman) {
        elemanlar.add(eleman);
    }

    public T siradakiniAl() {
        if (elemanlar.isEmpty()) {
            throw new IllegalStateException("Sıra boş, eleman alınamaz.");
        }
        return elemanlar.remove(0);
    }

    public T ilkineBak() {
        if (elemanlar.isEmpty()) {
            return null;
        }
        return elemanlar.get(0);
    }

    public boolean bosMu() {
        return elemanlar.isEmpty();
    }

    public int boyut() {
        return elemanlar.size();
    }
}

class Yardimci {
    public static <T> void listeyiYazdir(String baslik, List<T> liste) {
        System.out.println("--- " + baslik + " ---");
        for (int i = 0; i < liste.size(); i++) {
            System.out.println((i + 1) + ". " + liste.get(i));
        }
    }
}
