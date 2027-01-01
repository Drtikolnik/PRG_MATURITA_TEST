package com.example.prg_maturita;

import java.util.ArrayList;
import java.util.Random;

public class AttackAI implements AIChooserI{

    HelloController c;
    public AttackAI(HelloController c) {
        this.c = c;
    }

    Tile[][] tahyProKamen = new Tile[24][2]; // 0=from / 1=to    //24 = maximální počet tahů 12 kamenu, tedy kdyby každy  kamen mohl udělat tah, kazdy by svoje 2 tahy mel ulozene
    Tile[][] tahyProDamu = new Tile[156][2];   // 0=from / 1=to    // 12 dam * max. 13 polí na diagonálách

    int pocetTahuKamen = 0; // pocet kolik je ulozeno tahu pro kameny / urcuje na jakou pozici se ulozi tah = urcuje pozici tahu v listu tahyProKamen
    int pocetTahuDam = 0; // pocet kolik je ulozeno tahu pro damy /  urcuje na jakou pozici se ulozi tah = urcuje pozici tahu v listu tahyProDamu

    Tile[] finalTah =  new Tile[2]; // 0=from / 1=to




    // KAMEN (krok 1): bude figurka na policku 'to' hned pred souperem, ktereho muze pristi kolo preskocit?
    public boolean hasOpponentNextTo(Tile to, Tile from, boolean playerDark) {
        int prvniStrana = 0; // pokud tmavy - tmavy jde nahoru (0 a 1)
        if (!playerDark) {
            prvniStrana = 2; // pokud svetly - svetly jde dolu (2 a 3)
        }

        c.calculateDirections(to); // POZOR: prepise c.directions, nyni patri policku 'to' - pozdeji se musi prepocitat

        for (int strana = prvniStrana; strana < prvniStrana + 2; strana++) { // jen dve "dopredne" diagonaly
            int id1 = c.directions[strana][0]; // sousedni policko
            int id2 = c.directions[strana][1]; // policko za nim

            if (id1 == -1 || id2 == -1) {
                continue; // soused nebo misto za nim je mimo desku
            }

            Tile soused = c.getTileById(id1);
            Tile za = c.getTileById(id2);

            boolean jeSoupere = soused != from && soused.getTileState() != 0 && soused.getDarkPlayer() != playerDark; // pokud policko neni from A policko neni prazdne A policko je protivnika
            boolean zaJeVolne = za.getTileState() == 0; // pokud je policko Za prázdné

            if (jeSoupere && zaJeVolne) {
                return true;
            }
        }
        return false;
    }


    // KAMEN (krok 2) i DAMA: je na diagonale 'strana' od policka 'start' soupere (nezalezi na vzdalenosti)?
    // vrati POSLEDNI VOLNE policko pred nim, nebo null, kdyz tam soupere neni (nebo cestu blokuje jina figurka)
    public Tile findApproachTile(Tile start, int strana, boolean playerDark) {
        c.calculateDirections(start); // c.directions nyni patri policku 'start'

        Tile posledniVolne = null;
        for (int p = 0; p < 7; p++) { // policko po policku od startu pryc
            int id = c.directions[strana][p];
            if (id == -1) {
                return null; // konec desky, soupere nenasla
            }
            Tile t = c.getTileById(id);

            if (t.getTileState() == 0) {
                posledniVolne = t; // volne policko, jde se dal
            } else if (t.getDarkPlayer() != playerDark) {
                return posledniVolne; // prvni figurka na ceste je soupere → vratime policko pred nim
            } else {
                return null; // vlastni figurka blokuje cestu
            }
        }
        return null;
    }


    private void ulozTahy(ArrayList<Tile[]> tahy) {
        pocetTahuKamen = 0;
        pocetTahuDam = 0;

        for (Tile[] tah : tahy) {
            if (tah[0].getTileState() == 1) { // tahne kamen
                tahyProKamen[pocetTahuKamen][0] = tah[0];
                tahyProKamen[pocetTahuKamen][1] = tah[1];
                pocetTahuKamen++;
            } else { // tahne dama
                tahyProDamu[pocetTahuDam][0] = tah[0];
                tahyProDamu[pocetTahuDam][1] = tah[1];
                pocetTahuDam++;
            }
        }
    }





    Random random = new Random();
    public void chooseFinalMove(){

        int celkem = pocetTahuKamen + pocetTahuDam;

        if (celkem == 0) {
            finalTah = null;      // zadny bezpecny tah → zalohu zvoli controller
            return;
        }

        int i = random.nextInt(celkem);   // nahodny tah z bezpecnych

        if (i < pocetTahuKamen) {
            finalTah = new Tile[]{tahyProKamen[i][0], tahyProKamen[i][1]};
        } else {
            int j = i - pocetTahuKamen;
            finalTah = new Tile[]{tahyProDamu[j][0], tahyProDamu[j][1]};
        }

        System.out.println("AI vybralo tah: " +finalTah[0].getId()+ " -> " +finalTah[1].getId()+ " (celkem moznosti: " +celkem+ ")");
    }



    // zkusebne provede skok from -> to a zjisti, jestli by figurka odtamtud mohla skocit jeste dal
    private boolean vedeKDalsimuSkoku(Tile from, Tile to) {
        Tile sebrany = c.findJumpedTile(from, to); // kdo se skokem sebere
        if (sebrany == null) {
            return false;
        }

        // zapamatujeme si puvodni stav
        int fromStav = from.getTileState();
        Boolean fromBarva = from.getDarkPlayer();
        int sebranyStav = sebrany.getTileState();
        Boolean sebranyBarva = sebrany.getDarkPlayer();

        // kamen, ktery skokem dojde na konec desky, se stane damou (stejne jako v moveTile)
        int novyStav = fromStav;
        if (to.getRow() == 0 || to.getRow() == 7) {
            novyStav = 2;
        }

        // zkusebne provedeme skok
        from.setTileState(0);
        from.setDarkPlayer(null);
        sebrany.setTileState(0);
        sebrany.setDarkPlayer(null);
        to.setTileState(novyStav);
        to.setDarkPlayer(fromBarva);

        c.addJumpableForcedTiles(to); // muze figurka z noveho mista skakat dal?
        boolean dalsiSkok = !c.getJumpableTiles().isEmpty();

        // vratime vse zpet
        to.setTileState(0);
        to.setDarkPlayer(null);
        sebrany.setTileState(sebranyStav);
        sebrany.setDarkPlayer(sebranyBarva);
        from.setTileState(fromStav);
        from.setDarkPlayer(fromBarva);

        c.getJumpableTiles().clear(); // sdileny seznam vratime prazdny
        return dalsiSkok;
    }




    public Tile[] chooseMove(){

        if (c.getGameState() == c.getNORMAL()) {

            ArrayList<Tile[]> kamenyUtok = new ArrayList<>(); // kamen: bude hned pred soupere (krok 1)
            ArrayList<Tile[]> kamenySmer = new ArrayList<>(); // kamen: jde smerem k souperovi na diagonale (krok 2)
            ArrayList<Tile[]> damyUtok = new ArrayList<>();   // dama: jde k souperovi na diagonale

            for (Tile[] row : c.getTiles()) {
                for (Tile t : row) {

                    if (t.getTileState() == 0 || t.getDarkPlayer() != c.isPlayerDark()) {
                        continue; // neni to figurka hrace na tahu
                    }
                    boolean barva = t.getDarkPlayer();

                    if (t.getTileState() == 1) { // ---------- KAMEN ----------

                        int prvniStrana = 0; // tmavy nahoru (0 a 1)
                        if (!barva) {
                            prvniStrana = 2; // svetly dolu (2 a 3)
                        }

                        // nejdriv si ulozime id obou "dopredu" policek, pomocne metody pak prepisuji c.directions
                        c.calculateDirections(t);
                        int[] prvniPolicka = { c.directions[prvniStrana][0], c.directions[prvniStrana + 1][0] };

                        for (int k = 0; k < 2; k++) {
                            if (prvniPolicka[k] == -1) {
                                continue; // mimo desku
                            }
                            Tile to = c.getTileById(prvniPolicka[k]);
                            if (to.getTileState() != 0) {
                                continue; // obsazeno
                            }

                            Tile[] tah = {t, to};
                            //vsechny.add(tah);

                            if (hasOpponentNextTo(to, t, barva)) {                 // krok 1
                                kamenyUtok.add(tah);
                            }
                            if (findApproachTile(t, prvniStrana + k, barva) != null) { // krok 2
                                kamenySmer.add(tah);
                            }
                        }

                    } else { // ---------- DAMA ----------

                        c.calculateDirections(t);
                        for (int strana = 0; strana < 4; strana++) { // vsechny 4 diagonaly

                            // policko primo pred soupere na teto diagonale (nebo null); directions zustavaji pro 't'
                            Tile priblizeni = findApproachTile(t, strana, barva);

                            for (int p = 0; p < 7; p++) { // vsechna volna policka od damy pryc
                                int id = c.directions[strana][p];
                                if (id == -1) {
                                    break; // konec desky
                                }
                                Tile to = c.getTileById(id);
                                if (to.getTileState() != 0) {
                                    break; // narazila na figurku
                                }

                                Tile[] tah = {t, to};
                                //vsechny.add(tah);

                                if (to == priblizeni) { // tohle je policko primo pred soupere
                                    damyUtok.add(tah);
                                }
                            }
                        }
                    }
                }
            }

            // vyber podle priority
            ArrayList<Tile[]> vyber = new ArrayList<>();
            if (!kamenyUtok.isEmpty()) {
                vyber.addAll(kamenyUtok);   // kameny, krok 1
            } else {
                vyber.addAll(kamenySmer);   // jinak kameny, krok 2
            }
            vyber.addAll(damyUtok);         // k tomu damy
            if (vyber.isEmpty()) {
                //nic - zalohu resi hellocontroller
            }

            ulozTahy(vyber);
            chooseFinalMove();
            return finalTah;
        }

        // ---------------- FORCED_PICK_PIECE: AI musi skakat ----------------
        if (c.getGameState() == c.getFORCED_PICK_PIECE()) {

            ArrayList<Tile[]> viceSkoku = new ArrayList<>();    // skoky, po kterych jde hned skocit dal
            ArrayList<Tile[]> vsechnySkoky = new ArrayList<>(); // vsechny povolene skoky

            ArrayList<Tile> povinne = new ArrayList<>(c.getForcedTiles()); // KOPIE figurek, ktere musi skakat

            for (Tile figurka : povinne) {
                c.addJumpableForcedTiles(figurka); // spocita cile skoku do c.jumpableTiles
                ArrayList<Tile> cile = new ArrayList<>(c.getJumpableTiles()); // KOPIE

                for (Tile cil : cile) {
                    Tile[] skok = {figurka, cil};
                    vsechnySkoky.add(skok);

                    if (vedeKDalsimuSkoku(figurka, cil)) { // metoda z minuleho kroku zustava
                        viceSkoku.add(skok);
                    }
                }
            }
            c.getJumpableTiles().clear();

            ArrayList<Tile[]> vyber = viceSkoku;
            if (vyber.isEmpty()) {
                vyber = vsechnySkoky;
            }

            ulozTahy(vyber);
            chooseFinalMove();
            return finalTah;
        }

        if(c.getGameState() == c.getFORCED_PICK_TARGET()){
            // Sem se AI nikdy nedostane: aiPlayIfNeeded() klikne na figurku i na cil v jednom zavolani,
            // takze stav FORCED_PICK_TARGET existuje jen mezi temi dvema kliky, kdy AI nic nepocita.
            //return null;
        }

        if(c.getGameState() == c.getGAME_OVER()){
            // nic neudelej
        }
        return null;
    }
}
