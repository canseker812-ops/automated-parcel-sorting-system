# Otomatik Kargo Ayrıştırma Merkezi

Java 17 ve Swing ile geliştirilen uygulama, kargaların kuyruğa alınmasını ve hedef şehre göre ayrıştırılmasını simüle eder.

## Çalıştırma

JDK 17 ve Maven kurulu bir bilgisayarda depo kökünden çalıştırın.

```shell
mvn clean test
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=com.kargo.ui.SwingMain"
```

Grafik arayüzü için masaüstü oturumu gerekir.

## Kod yapısı

| Dizin | Görev |
| --- | --- |
| [model](src/main/java/com/kargo/model/) | Kargo, şehir, ayrıştırma kapısı ve ret kayıtları |
| [service](src/main/java/com/kargo/service/) | Kuyruk yönetimi ve yönlendirme |
| [ui](src/main/java/com/kargo/ui/) | Kargo girişi, taşıma bandı ve rapor ekranları |
| [Testler](src/test/java/com/kargo/service/) | Kuyruk ve ayrıştırma servislerinin kontrolü |

[Proje sunumunu indir](docs/Kargo_Merkezi_Proje_Sunumu.pptx)

## Konsol ve testler

Grafik arayüzü olmadan çalışmak için derlemeden sonra `java -cp target/classes com.kargo.Main` komutunu kullanın. [Konsol](src/main/java/com/kargo/Main.java) ve [Swing](src/main/java/com/kargo/ui/SwingMain.java) ayrı giriş noktalarıdır.

[Test kapsamını inceleyin](docs/tests.md).
