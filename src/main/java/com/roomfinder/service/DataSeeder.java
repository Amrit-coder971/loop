package com.roomfinder.service;
import com.roomfinder.model.Listing;
import com.roomfinder.repository.ListingRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Sample data for development only. Replace with real collected listings. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final ListingRepository repo;
    public DataSeeder(ListingRepository repo) { this.repo = repo; }
    @Override public void run(String... args) {
        if (repo.count() == 0) seedSamples();
        migrateImages();
    }

    private void seedSamples() {
        repo.save(l("Single room near campus", "Butwal", "Traffic Chowk", "Single room", 4500, 1, 1, 120, 27.7010, 83.4470, "Wi-Fi,Water,Attached bath", true, 4.2, "Ram Sharma", "9800000001", 1));
        repo.save(l("Sunny 2BHK flat", "Butwal", "Golpark", "Flat", 14000, 2, 1, 700, 27.6950, 83.4520, "Wi-Fi,Water,Parking,Balcony", true, 4.5, "Sita Karki", "9800000002", 2));
        repo.save(l("Student room with shared kitchen", "Butwal", "Devinagar", "Shared room", 3000, 1, 1, 100, 27.7100, 83.4400, "Water,Kitchen", false, 3.8, "Hari Thapa", "9800000003", 3));
        repo.save(l("Lakeside studio", "Pokhara", "Lakeside", "Studio", 12000, 1, 1, 350, 28.2100, 83.9570, "Wi-Fi,Water,Furnished,Balcony", true, 4.7, "Maya Gurung", "9800000004", 4));
        repo.save(l("Family flat in Chipledhunga", "Pokhara", "Chipledhunga", "Flat", 18000, 3, 2, 950, 28.2150, 83.9850, "Parking,Water,CCTV,Lift", true, 4.4, "Bishnu Adhikari", "9800000005", 5));
        repo.save(l("Room in Baneshwor", "Kathmandu", "Baneshwor", "Single room", 9000, 1, 1, 130, 27.6890, 85.3420, "Wi-Fi,Water,Attached bath", false, 4.0, "Anita Shrestha", "9800000006", 6));
    }
    /** Switches older online placeholder URLs to the local files in static/images. */
    private void migrateImages() {
        for (Listing x : repo.findAll()) {
            if (x.getImageUrl() != null && x.getImageUrl().startsWith("http")) {
                x.setImageUrl("/images/room-" + ((x.getId() - 1) % 6 + 1) + ".jpg");
                repo.save(x);
            }
        }
    }

    private Listing l(String t, String c, String a, String type, int p, int bd, int ba, int sz, double lat, double lng,
                      String am, boolean v, double r, String o, String ph, int img) {
        Listing x = new Listing();
        x.setTitle(t); x.setCity(c); x.setArea(a); x.setRoomType(type); x.setPrice(p); x.setBedrooms(bd); x.setBathrooms(ba);
        x.setSizeSqft(sz); x.setLat(lat); x.setLng(lng); x.setAmenities(am); x.setVerified(v); x.setRating(r);
        x.setOwnerName(o); x.setOwnerPhone(ph); x.setImageUrl("/images/room-" + img + ".jpg");
        x.setDescription("Clean, well-lit place in " + a + ", " + c + ". Quiet street, close to shops and public transport. Contact the owner to arrange a visit.");
        return x;
    }
}
