package cat.copernic.EasyTraza.config;

/**
 * Inicialitzador de dades de demostració per al sistema EasyTraza.
 * Només s'executa quan el perfil "init" està actiu.
 *
 * Crea:
 * - 6 proveïdors
 * - 3 clients
 * - 20 matèries primeres
 * - 10 productes finals
 * - 1 admin (Rafa Morante) + 2 operaris
 * - 5 albarans de proveïdor (mínim 3 línies cadascun)
 * - 5 albarans de client (mínim 5 línies cadascun)
 */

import cat.copernic.EasyTraza.enums.EstatAlbaraClient;
import cat.copernic.EasyTraza.enums.EstatLot;
import cat.copernic.EasyTraza.model.*;
import cat.copernic.EasyTraza.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
@Profile("init")
public class DataInit {

    @Bean
    CommandLineRunner initData(
            ProveidorRepository proveidorRepo,
            ClientRepository clientRepo,
            MateriaPrimeraRepository mpRepo,
            ProducteRepository producteRepo,
            UsuariRepository usuariRepo,
            LotRepository lotRepo,
            AlbaraProveidorRepository albaraProvRepo,
            LiniaAlbaraProveidorRepository liniaProvRepo,
            AlbaraClientRepository albaraClientRepo,
            LiniaAlbaraClientRepository liniaClientRepo,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // ════════════════════════════════════════════
            // 1. PROVEÏDORS (6)
            // ════════════════════════════════════════════
            Proveidor p1 = new Proveidor("B12345678", "Harinas del Mediterráneo S.L.",
                    "C/ Mallorca 45, Barcelona", "RGSA-001234");
            Proveidor p2 = new Proveidor("A87654321", "Aceites García e Hijos S.A.",
                    "Av. de la Constitución 12, Sevilla", "RGSA-005678");
            Proveidor p3 = new Proveidor("B11223344", "Lácteos Puigcerdà S.L.",
                    "C/ Major 8, Puigcerdà", "RGSA-009012");
            Proveidor p4 = new Proveidor("B55667788", "Frutas y Verduras López S.L.",
                    "Mercabarna Nave 7, Barcelona", "RGSA-003456");
            Proveidor p5 = new Proveidor("A99887766", "Especias El Moruno S.A.",
                    "Polígono Industrial Norte 3, Valencia", "RGSA-007890");
            Proveidor p6 = new Proveidor("B33445566", "Conservas Martínez Hermanos S.L.",
                    "C/ del Puerto 22, Tarragona", "RGSA-002345");

            proveidorRepo.saveAll(List.of(p1, p2, p3, p4, p5, p6));

            // ════════════════════════════════════════════
            // 2. CLIENTS (3)
            // ════════════════════════════════════════════
            Client c1 = new Client("12345678A", "Restaurant", "Can Pep",
                    "C/ Ample 15, Girona", "972123456",
                    "canpep@restaurant.cat", "RGSA-100001", "Client habitual des de 2020");
            Client c2 = new Client("87654321B", "Supermercats", "Bonàrea",
                    "Av. Catalunya 88, Lleida", "973654321",
                    "compres@bonarea.com", "RGSA-100002", "Comandes setmanals");
            Client c3 = new Client("11223344C", "Maria", "Fernández Torres",
                    "C/ Sant Joan 3, Sabadell", "937112233",
                    "maria.fernandez@gmail.com", "RGSA-100003", "Particular - pastisseria artesana");

            clientRepo.saveAll(List.of(c1, c2, c3));

            // ════════════════════════════════════════════
            // 3. MATÈRIES PRIMERES (20)
            // ════════════════════════════════════════════
            MateriaPrimera mp1  = new MateriaPrimera(null, "Farina de blat",          "Farina de blat T-55 refinada");
            MateriaPrimera mp2  = new MateriaPrimera(null, "Farina integral",         "Farina de blat integral mòlta a pedra");
            MateriaPrimera mp3  = new MateriaPrimera(null, "Sucre blanc",             "Sucre blanc granulat");
            MateriaPrimera mp4  = new MateriaPrimera(null, "Sucre moreno",            "Sucre de canya integral");
            MateriaPrimera mp5  = new MateriaPrimera(null, "Mantega",                 "Mantega sense sal 82% MG");
            MateriaPrimera mp6  = new MateriaPrimera(null, "Oli d'oliva verge extra", "AOVE de primera pressió en fred");
            MateriaPrimera mp7  = new MateriaPrimera(null, "Llevat fresc",            "Llevat de panificació fresc");
            MateriaPrimera mp8  = new MateriaPrimera(null, "Llevat sec",              "Llevat sec instantani");
            MateriaPrimera mp9  = new MateriaPrimera(null, "Llet sencera",            "Llet sencera pasteuritzada");
            MateriaPrimera mp10 = new MateriaPrimera(null, "Nata líquida",            "Nata líquida per a cuinar 35% MG");
            MateriaPrimera mp11 = new MateriaPrimera(null, "Ous frescos",             "Ous de gallina campera L");
            MateriaPrimera mp12 = new MateriaPrimera(null, "Sal marina",              "Sal marina fina");
            MateriaPrimera mp13 = new MateriaPrimera(null, "Xocolata negra",          "Xocolata negra 70% cacau");
            MateriaPrimera mp14 = new MateriaPrimera(null, "Cacau en pols",           "Cacau en pols desgrassat");
            MateriaPrimera mp15 = new MateriaPrimera(null, "Ametlles",                "Ametlla marcona crua");
            MateriaPrimera mp16 = new MateriaPrimera(null, "Avellanes",               "Avellana de Reus torrada");
            MateriaPrimera mp17 = new MateriaPrimera(null, "Canyella",                "Canyella de Ceilan mòlta");
            MateriaPrimera mp18 = new MateriaPrimera(null, "Vainilla",                "Beines de vainilla Bourbon");
            MateriaPrimera mp19 = new MateriaPrimera(null, "Gelatina",                "Gelatina en fulls de qualitat or");
            MateriaPrimera mp20 = new MateriaPrimera(null, "Maizena",                 "Midó de blat de moro refinat");

            mpRepo.saveAll(List.of(mp1, mp2, mp3, mp4, mp5, mp6, mp7, mp8, mp9, mp10,
                    mp11, mp12, mp13, mp14, mp15, mp16, mp17, mp18, mp19, mp20));

            // ════════════════════════════════════════════
            // 4. PRODUCTES FINALS (10)
            // ════════════════════════════════════════════
            Producte pr1  = new Producte(null, "Pa de pagès",           "Pa rodó tradicional de massa mare");
            Producte pr2  = new Producte(null, "Barra de pa",           "Barra de pa blanc de 250g");
            Producte pr3  = new Producte(null, "Croissant de mantega",  "Croissant artesà de mantega fullejat");
            Producte pr4  = new Producte(null, "Coca de recapte",       "Coca amb escalivada i sardina");
            Producte pr5  = new Producte(null, "Pastís de xocolata",    "Pastís de xocolata negra 70% cacau");
            Producte pr6  = new Producte(null, "Ensaïmada",             "Ensaïmada de cabell d'àngel");
            Producte pr7  = new Producte(null, "Galetes d'ametlla",     "Galetes artesanes d'ametlla marcona");
            Producte pr8  = new Producte(null, "Pa integral",           "Pa integral de motlle amb llavors");
            Producte pr9  = new Producte(null, "Magdalenes casolanes",  "Magdalenes amb llimona i vainilla");
            Producte pr10 = new Producte(null, "Tortell de reis",       "Tortell brioche amb fruita confitada");

            producteRepo.saveAll(List.of(pr1, pr2, pr3, pr4, pr5, pr6, pr7, pr8, pr9, pr10));

            // ════════════════════════════════════════════
            // 5. USUARIS: 1 ADMIN + 2 OPERARIS
            // ════════════════════════════════════════════
            String hashPass = passwordEncoder.encode("password123");

            Usuari admin = new Usuari(null, "44556677R", "Rafa", "Morante",
                    "rafa.morante@easytraza.cat", hashPass,
                    "C/ dels Àngels 5, Barcelona", "933001122", null,
                    true, true);

            Usuari op1 = new Usuari(null, "33445566M", "Jordi", "Vila Puig",
                    "jordi.vila@easytraza.cat", hashPass,
                    "C/ de Sants 120, Barcelona", "933112233", null,
                    false, true);

            Usuari op2 = new Usuari(null, "22334455L", "Laura", "Martí Soler",
                    "laura.marti@easytraza.cat", hashPass,
                    "Av. Diagonal 300, Barcelona", "933445566", null,
                    false, true);

            usuariRepo.saveAll(List.of(admin, op1, op2));

            // ════════════════════════════════════════════
            // 6. ALBARANS DE PROVEÏDOR (5) amb mínim 3 línies
            //    Per cada línia cal crear un Lot associat.
            // ════════════════════════════════════════════

            // --- Albarà Proveïdor 1 (Harinas del Mediterráneo) - 3 línies ---
            AlbaraProveidor ap1 = new AlbaraProveidor(null, LocalDate.of(2026, 5, 1), p1);
            ap1 = albaraProvRepo.save(ap1);

            Lot lot1 = crearLot("LOT-FAR-001", EstatLot.OBERT, mp1, p1,
                    LocalDate.of(2026, 11, 1), LocalDate.of(2026, 5, 5), null);
            Lot lot2 = crearLot("LOT-FIN-001", EstatLot.EN_ESTOC, mp2, p1,
                    LocalDate.of(2026, 10, 15), null, null);
            Lot lot3 = crearLot("LOT-MAI-001", EstatLot.EN_ESTOC, mp20, p1,
                    LocalDate.of(2027, 3, 1), null, null);
            lotRepo.saveAll(List.of(lot1, lot2, lot3));

            liniaProvRepo.saveAll(List.of(
                    crearLiniaProveidor("LOT-FAR-001", mp1, 500.0, "kg", ap1, lot1),
                    crearLiniaProveidor("LOT-FIN-001", mp2, 200.0, "kg", ap1, lot2),
                    crearLiniaProveidor("LOT-MAI-001", mp20, 100.0, "kg", ap1, lot3)
            ));

            // --- Albarà Proveïdor 2 (Aceites García) - 4 línies ---
            AlbaraProveidor ap2 = new AlbaraProveidor(null, LocalDate.of(2026, 5, 5), p2);
            ap2 = albaraProvRepo.save(ap2);

            Lot lot4 = crearLot("LOT-OLI-001", EstatLot.OBERT, mp6, p2,
                    LocalDate.of(2027, 5, 5), LocalDate.of(2026, 5, 6), null);
            Lot lot5 = crearLot("LOT-OLI-002", EstatLot.EN_ESTOC, mp6, p2,
                    LocalDate.of(2027, 6, 1), null, null);
            Lot lot6 = crearLot("LOT-SAL-001", EstatLot.EN_ESTOC, mp12, p2,
                    LocalDate.of(2028, 1, 1), null, null);
            Lot lot7 = crearLot("LOT-VIN-001", EstatLot.EN_ESTOC, mp18, p2,
                    LocalDate.of(2027, 12, 1), null, null);
            lotRepo.saveAll(List.of(lot4, lot5, lot6, lot7));

            liniaProvRepo.saveAll(List.of(
                    crearLiniaProveidor("LOT-OLI-001", mp6, 100.0, "litres", ap2, lot4),
                    crearLiniaProveidor("LOT-OLI-002", mp6, 100.0, "litres", ap2, lot5),
                    crearLiniaProveidor("LOT-SAL-001", mp12, 50.0, "kg", ap2, lot6),
                    crearLiniaProveidor("LOT-VIN-001", mp18, 2.0, "kg", ap2, lot7)
            ));

            // --- Albarà Proveïdor 3 (Lácteos Puigcerdà) - 4 línies ---
            AlbaraProveidor ap3 = new AlbaraProveidor(null, LocalDate.of(2026, 5, 8), p3);
            ap3 = albaraProvRepo.save(ap3);

            Lot lot8  = crearLot("LOT-MAN-001", EstatLot.OBERT, mp5, p3,
                    LocalDate.of(2026, 8, 8), LocalDate.of(2026, 5, 10), null);
            Lot lot9  = crearLot("LOT-LLE-001", EstatLot.OBERT, mp9, p3,
                    LocalDate.of(2026, 6, 8), LocalDate.of(2026, 5, 9), null);
            Lot lot10 = crearLot("LOT-NAT-001", EstatLot.EN_ESTOC, mp10, p3,
                    LocalDate.of(2026, 6, 15), null, null);
            Lot lot11 = crearLot("LOT-OUS-001", EstatLot.OBERT, mp11, p3,
                    LocalDate.of(2026, 6, 1), LocalDate.of(2026, 5, 9), null);
            lotRepo.saveAll(List.of(lot8, lot9, lot10, lot11));

            liniaProvRepo.saveAll(List.of(
                    crearLiniaProveidor("LOT-MAN-001", mp5, 80.0, "kg", ap3, lot8),
                    crearLiniaProveidor("LOT-LLE-001", mp9, 300.0, "litres", ap3, lot9),
                    crearLiniaProveidor("LOT-NAT-001", mp10, 50.0, "litres", ap3, lot10),
                    crearLiniaProveidor("LOT-OUS-001", mp11, 500.0, "unitats", ap3, lot11)
            ));

            // --- Albarà Proveïdor 4 (Especias El Moruno) - 3 línies ---
            AlbaraProveidor ap4 = new AlbaraProveidor(null, LocalDate.of(2026, 5, 10), p5);
            ap4 = albaraProvRepo.save(ap4);

            Lot lot12 = crearLot("LOT-CAN-001", EstatLot.OBERT, mp17, p5,
                    LocalDate.of(2027, 5, 10), LocalDate.of(2026, 5, 11), null);
            Lot lot13 = crearLot("LOT-SUC-001", EstatLot.OBERT, mp3, p5,
                    LocalDate.of(2027, 11, 1), LocalDate.of(2026, 5, 12), null);
            Lot lot14 = crearLot("LOT-SUC-002", EstatLot.EN_ESTOC, mp4, p5,
                    LocalDate.of(2027, 10, 1), null, null);
            lotRepo.saveAll(List.of(lot12, lot13, lot14));

            liniaProvRepo.saveAll(List.of(
                    crearLiniaProveidor("LOT-CAN-001", mp17, 10.0, "kg", ap4, lot12),
                    crearLiniaProveidor("LOT-SUC-001", mp3, 300.0, "kg", ap4, lot13),
                    crearLiniaProveidor("LOT-SUC-002", mp4, 150.0, "kg", ap4, lot14)
            ));

            // --- Albarà Proveïdor 5 (Conservas Martínez) - 5 línies ---
            AlbaraProveidor ap5 = new AlbaraProveidor(null, LocalDate.of(2026, 5, 15), p6);
            ap5 = albaraProvRepo.save(ap5);

            Lot lot15 = crearLot("LOT-XOC-001", EstatLot.OBERT, mp13, p6,
                    LocalDate.of(2027, 5, 15), LocalDate.of(2026, 5, 16), null);
            Lot lot16 = crearLot("LOT-CAC-001", EstatLot.EN_ESTOC, mp14, p6,
                    LocalDate.of(2027, 8, 1), null, null);
            Lot lot17 = crearLot("LOT-AME-001", EstatLot.OBERT, mp15, p6,
                    LocalDate.of(2027, 2, 1), LocalDate.of(2026, 5, 17), null);
            Lot lot18 = crearLot("LOT-AVE-001", EstatLot.EN_ESTOC, mp16, p6,
                    LocalDate.of(2027, 4, 1), null, null);
            Lot lot19 = crearLot("LOT-GEL-001", EstatLot.EN_ESTOC, mp19, p6,
                    LocalDate.of(2027, 12, 31), null, null);
            lotRepo.saveAll(List.of(lot15, lot16, lot17, lot18, lot19));

            liniaProvRepo.saveAll(List.of(
                    crearLiniaProveidor("LOT-XOC-001", mp13, 40.0, "kg", ap5, lot15),
                    crearLiniaProveidor("LOT-CAC-001", mp14, 25.0, "kg", ap5, lot16),
                    crearLiniaProveidor("LOT-AME-001", mp15, 30.0, "kg", ap5, lot17),
                    crearLiniaProveidor("LOT-AVE-001", mp16, 20.0, "kg", ap5, lot18),
                    crearLiniaProveidor("LOT-GEL-001", mp19, 5.0, "kg", ap5, lot19)
            ));

            // ════════════════════════════════════════════
            // 7. ALBARANS DE CLIENT (5) amb mínim 5 línies
            // ════════════════════════════════════════════

            // --- Albarà Client 1 (Restaurant Can Pep) - 5 línies ---
            AlbaraClient ac1 = new AlbaraClient(null,
                    LocalDateTime.of(2026, 5, 20, 8, 30), c1, EstatAlbaraClient.PENDENT);
            ac1 = albaraClientRepo.save(ac1);

            liniaClientRepo.saveAll(List.of(
                    crearLiniaClient(pr1, op1, 20.0, ac1),
                    crearLiniaClient(pr2, op1, 40.0, ac1),
                    crearLiniaClient(pr3, op2, 30.0, ac1),
                    crearLiniaClient(pr4, op1, 10.0, ac1),
                    crearLiniaClient(pr8, op2, 15.0, ac1)
            ));

            // --- Albarà Client 2 (Supermercats Bonàrea) - 6 línies ---
            AlbaraClient ac2 = new AlbaraClient(null,
                    LocalDateTime.of(2026, 5, 21, 7, 0), c2, EstatAlbaraClient.PENDENT);
            ac2 = albaraClientRepo.save(ac2);

            liniaClientRepo.saveAll(List.of(
                    crearLiniaClient(pr1, op1, 50.0, ac2),
                    crearLiniaClient(pr2, op2, 100.0, ac2),
                    crearLiniaClient(pr3, op1, 60.0, ac2),
                    crearLiniaClient(pr5, op2, 20.0, ac2),
                    crearLiniaClient(pr7, op1, 40.0, ac2),
                    crearLiniaClient(pr9, op2, 80.0, ac2)
            ));

            // --- Albarà Client 3 (Maria Fernández) - 5 línies ---
            AlbaraClient ac3 = new AlbaraClient(null,
                    LocalDateTime.of(2026, 5, 22, 10, 15), c3, EstatAlbaraClient.LLIURAT);
            ac3 = albaraClientRepo.save(ac3);

            liniaClientRepo.saveAll(List.of(
                    crearLiniaClient(pr5, op1, 2.0, ac3),
                    crearLiniaClient(pr6, op2, 3.0, ac3),
                    crearLiniaClient(pr7, op1, 5.0, ac3),
                    crearLiniaClient(pr9, op2, 6.0, ac3),
                    crearLiniaClient(pr10, op1, 1.0, ac3)
            ));

            // --- Albarà Client 4 (Restaurant Can Pep) - 5 línies ---
            AlbaraClient ac4 = new AlbaraClient(null,
                    LocalDateTime.of(2026, 5, 25, 9, 0), c1, EstatAlbaraClient.PENDENT);
            ac4 = albaraClientRepo.save(ac4);

            liniaClientRepo.saveAll(List.of(
                    crearLiniaClient(pr1, op2, 25.0, ac4),
                    crearLiniaClient(pr3, op1, 20.0, ac4),
                    crearLiniaClient(pr5, op2, 5.0, ac4),
                    crearLiniaClient(pr6, op1, 8.0, ac4),
                    crearLiniaClient(pr10, op2, 3.0, ac4)
            ));

            // --- Albarà Client 5 (Supermercats Bonàrea) - 7 línies ---
            AlbaraClient ac5 = new AlbaraClient(null,
                    LocalDateTime.of(2026, 5, 27, 6, 45), c2, EstatAlbaraClient.LLIURAT);
            ac5 = albaraClientRepo.save(ac5);

            liniaClientRepo.saveAll(List.of(
                    crearLiniaClient(pr1, op1, 60.0, ac5),
                    crearLiniaClient(pr2, op2, 120.0, ac5),
                    crearLiniaClient(pr4, op1, 15.0, ac5),
                    crearLiniaClient(pr5, op2, 10.0, ac5),
                    crearLiniaClient(pr8, op1, 30.0, ac5),
                    crearLiniaClient(pr9, op2, 50.0, ac5),
                    crearLiniaClient(pr10, op1, 5.0, ac5)
            ));

            System.out.println("══════════════════════════════════════════════════════");
            System.out.println("  ✅  DADES INICIALS CARREGADES CORRECTAMENT");
            System.out.println("  - 6 proveïdors");
            System.out.println("  - 3 clients");
            System.out.println("  - 20 matèries primeres");
            System.out.println("  - 10 productes finals");
            System.out.println("  - 3 usuaris (1 admin + 2 operaris)");
            System.out.println("  - 5 albarans de proveïdor (19 lots creats)");
            System.out.println("  - 5 albarans de client (28 línies)");
            System.out.println("══════════════════════════════════════════════════════");
        };
    }

    // ── Mètodes auxiliars ────────────────────────────────────────────

    private static Lot crearLot(String idLot, EstatLot estat,
                                MateriaPrimera mp, Proveidor prov,
                                LocalDate caducitat, LocalDate obertura,
                                LocalDate acabament) {
        Lot lot = new Lot();
        lot.setIdLot(idLot);
        lot.setEstat(estat);
        lot.setMateriaPrimera(mp);
        lot.setProveidor(prov);
        lot.setDataCaducitat(caducitat);
        lot.setDataObertura(obertura);
        lot.setDataAcabament(acabament);
        return lot;
    }

    private static LiniaAlbaraProveidor crearLiniaProveidor(
            String idLot, MateriaPrimera mp, Double quantitat,
            String unitats, AlbaraProveidor albara, Lot lot) {
        LiniaAlbaraProveidor linia = new LiniaAlbaraProveidor();
        linia.setIdLot(idLot);
        linia.setMateriaPrimera(mp);
        linia.setQuantitat(quantitat);
        linia.setUnitats(unitats);
        linia.setAlbaraProveidor(albara);
        linia.setLot(lot);
        return linia;
    }

    private static LiniaAlbaraClient crearLiniaClient(
            Producte producte, Usuari operari,
            Double quantitat, AlbaraClient albara) {
        LiniaAlbaraClient linia = new LiniaAlbaraClient();
        linia.setProducte(producte);
        linia.setOperari(operari);
        linia.setQuantitat(quantitat);
        linia.setAlbaraClient(albara);
        return linia;
    }
}
