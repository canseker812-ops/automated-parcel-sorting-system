# Servis testleri

Depo kökünde `mvn test` komutu iki test sınıfını çalıştırır.

| Test sınıfı | Kontrol edilen davranışlar |
| --- | --- |
| [QueueManagerTest](../src/test/java/com/kargo/service/QueueManagerTest.java) | FIFO sırası, kapıların bağımsızlığı, kapasite sınırı ve boş kuyruk |
| [SortingServiceTest](../src/test/java/com/kargo/service/SortingServiceTest.java) | Kargo kaydı, şehir adının normalleştirilmesi, ağırlık eşiği ve dolu kuyrukta ret |

Tek sınıf için `mvn "-Dtest=QueueManagerTest" test` kullanın. Raporlar `target/surefire-reports/` altında oluşur.

## Arayüz kontrolü

Aynı şehre iki kargo ekleyin. Kayıt sırasını ve kapı sayacını gözlemleyin. Bir kargo teslim edildiğinde ilk kaydın çıktığını, sayacın bir azaldığını ve diğer kapıların değişmediğini kontrol edin. Bu adım manuel olarak uygulanır.
