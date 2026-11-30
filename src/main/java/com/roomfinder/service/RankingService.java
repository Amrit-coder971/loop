package com.roomfinder.service;
import com.roomfinder.model.Listing;
import java.util.*;
import org.springframework.stereotype.Service;

/** Weighted multi-criteria ranking: budget fit + distance to landmark + amenity match. */
@Service
public class RankingService {
    public static final double W_BUDGET = 0.40, W_DIST = 0.35, W_AMENITY = 0.25;
    // Approximate coordinates; verify and replace with your own landmarks.
    public static final Map<String, double[]> LANDMARKS = new LinkedHashMap<>();
    static {
        LANDMARKS.put("Butwal Multiple Campus", new double[]{27.7006, 83.4483});
        LANDMARKS.put("Prithvi Narayan Campus, Pokhara", new double[]{28.2096, 83.9856});
        LANDMARKS.put("Tri-Chandra Campus, Kathmandu", new double[]{27.7090, 85.3170});
    }
    public record Scored(Listing listing, double score, double km) {}

    public List<Scored> rank(List<Listing> listings, Integer budget, String landmark, Collection<String> wanted) {
        double[] pt = landmark == null ? null : LANDMARKS.get(landmark);
        List<Scored> out = new ArrayList<>();
        for (Listing l : listings) {
            double km = pt == null ? 0 : haversine(pt[0], pt[1], l.getLat(), l.getLng());
            double b = budgetFit(l.getPrice(), budget);
            double d = pt == null ? 0.5 : 1.0 / (1.0 + km);
            double a = amenityMatch(l.getAmenities(), wanted);
            out.add(new Scored(l, Math.round((W_BUDGET * b + W_DIST * d + W_AMENITY * a) * 100.0) / 100.0, km));
        }
        out.sort(Comparator.comparingDouble(Scored::score).reversed());
        return out;
    }
    static double budgetFit(int price, Integer budget) {
        if (budget == null || budget <= 0) return 0.5;
        if (price <= budget) return 1.0 - 0.4 * price / budget;       // within budget, cheaper scores higher
        return Math.max(0, 0.6 - 2.0 * (price - budget) / budget);    // over budget, penalised fast
    }
    static double amenityMatch(String have, Collection<String> wanted) {
        if (wanted == null || wanted.isEmpty()) return 0.5;
        Set<String> h = new HashSet<>(Arrays.asList(have.toLowerCase().split("\\s*,\\s*")));
        long hit = wanted.stream().filter(w -> h.contains(w.toLowerCase())).count();
        return (double) hit / wanted.size();
    }
    static double haversine(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371, dLat = Math.toRadians(lat2 - lat1), dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
