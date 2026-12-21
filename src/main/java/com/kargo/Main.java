package com.kargo;

import com.kargo.exception.InvalidParcelException;
import com.kargo.model.City;
import com.kargo.model.Parcel;
import com.kargo.model.RejectedParcel;
import com.kargo.service.QueueManager;
import com.kargo.service.SortingService;

import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {
        QueueManager queueManager = new QueueManager();
        SortingService sortingService = new SortingService(queueManager);
        boolean running = true;
        while (running) {
            printMenu();
            String choice = SCANNER.nextLine().trim();
            switch (choice) {
                case "1" -> addParcel(sortingService);
                case "2" -> deliverNext(sortingService);
                case "3" -> System.out.println(sortingService.generateReport());
                case "0" -> {
                    running = false;
                    System.out.println("Cikis yapildi.");
                }
                default -> System.out.println("Gecersiz secim.");
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("--- OTOMATIK KARGO AYRISTIRMA MERKEZI ---");
        System.out.println("1) Koli ekle");
        System.out.println("2) Kuyruktan koli teslim al");
        System.out.println("3) Rapor");
        System.out.println("0) Cikis");
        System.out.print("Secim: ");
    }

    private static void addParcel(SortingService sortingService) {
        System.out.print("Barkod: ");
        String barcode = SCANNER.nextLine();
        System.out.print("Sehir " + cityList() + ": ");
        String cityName = SCANNER.nextLine();
        Optional<Double> weight = readPositiveDouble("Agirlik (kg): ");
        if (weight.isEmpty()) {
            return;
        }
        Optional<Double> width = readPositiveDouble("Genislik (cm): ");
        if (width.isEmpty()) {
            return;
        }
        Optional<Double> height = readPositiveDouble("Yukseklik (cm): ");
        if (height.isEmpty()) {
            return;
        }
        Optional<Double> length = readPositiveDouble("Uzunluk (cm): ");
        if (length.isEmpty()) {
            return;
        }
        Optional<Parcel> result = sortingService.registerParcel(
                barcode, cityName, weight.get(), width.get(), height.get(), length.get());
        if (result.isPresent()) {
            System.out.println("Kabul edildi: " + result.get());
        } else {
            String reason = sortingService.getLastRejection()
                    .map(RejectedParcel::reason)
                    .orElse("Bilinmeyen hata");
            System.out.println("Reddedildi: " + reason);
        }
    }

    private static void deliverNext(SortingService sortingService) {
        System.out.print("Kapi/sehir " + cityList() + ": ");
        String cityName = SCANNER.nextLine();
        Optional<City> city = City.fromName(cityName);
        if (city.isEmpty()) {
            System.out.println("Bilinmeyen sehir.");
            return;
        }
        try {
            Parcel parcel = sortingService.deliverNext(city.get());
            System.out.println("Teslim alindi: " + parcel);
        } catch (InvalidParcelException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private static Optional<Double> readPositiveDouble(String prompt) {
        System.out.print(prompt);
        String line = SCANNER.nextLine().trim().replace(',', '.');
        try {
            double value = Double.parseDouble(line);
            if (!Double.isFinite(value) || value <= 0) {
                System.out.println("Deger pozitif olmali.");
                return Optional.empty();
            }
            return Optional.of(value);
        } catch (NumberFormatException e) {
            System.out.println("Gecersiz sayi.");
            return Optional.empty();
        }
    }

    private static String cityList() {
        StringBuilder sb = new StringBuilder("(");
        City[] cities = City.values();
        for (int i = 0; i < cities.length; i++) {
            sb.append(cities[i].getDisplayName());
            if (i < cities.length - 1) {
                sb.append(", ");
            }
        }
        return sb.append(')').toString();
    }
}
