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

    ArrayList<Tile> endangeredTilesAtStart = new ArrayList<>(12);; // (12 je maximalni pocet figurek)

    public boolean hasAdjacentOpponentPiece(Tile to, Tile from, boolean playerDark) {
        int prvniStrana = 0; // pokud tmavy
        if (!playerDark) {
            prvniStrana = 2; // pokud svetly
        }

        c.calculateDirections(to);

        for (int strana = 0; strana < 4; strana++) { // pro všchny 4 diagonaly
            int protejsiStrana = 3 - strana; // protejsi diagonala = 0 -> 3-0 ->3 | 1 -> 3-1 -> 2

            //první políčko diagonály
            int stranaPrvniPolickoId = c.directions[strana][0]; // ulozi se id prvniho policka v kontrolovane diagonale
            if (stranaPrvniPolickoId == -1) { // pokud je id nevalidni (mimo deksu)
                continue; // preskoci na dalsi stranu
            }
            Tile stranaPrvniPolicko = c.getTileById(stranaPrvniPolickoId); // ulozi se tile podle jeho id

            //první políčko protější diagonály
            //int protejsiStranaPrvniPolickoId = c.directions[protejsiStrana][0]; // ulozi se id prvniho policka v protejsi diagonale //| dopad = prvni policko v protejsi diagonale
            //if (protejsiStranaPrvniPolickoId == -1) { // pokud je id nevalidni (mimo deksu)
            //    continue; // cyklus tuto diagonalu preskoci, je bezpecna /// preskoci na dalsi stranu
            //}
            //Tile protejsiStranaPrvniPolicko = c.getTileById(protejsiStranaPrvniPolickoId); // ulozi se tile podle jeho id


            // pokud je to na teto strane(a jeji protejsi) obklopeno figurkami, nikdo to nemuze preskocit a jde se na dalsi diagonalu
            //if(stranaPrvniPolicko.getTileState()!=0 && protejsiStranaPrvniPolicko.getTileState()!=0   &&  stranaPrvniPolicko!=from && protejsiStranaPrvniPolicko!=from ) { // pokud jsou na obou dvou protejsich diagonalach figurky, ketre ale nejsou políčko from, je to bezpecne, protoze je protivnik nemuze brat
            //    continue; // cyklus tuto diagonalu preskoci, je bezpecna
            //}


            // 1 - KAMENY
            if (strana >= prvniStrana && strana < prvniStrana + 2) { // projde jen 2 strany podle počáteční - od 0 do 1, nebo od 2 do 3 - zavisi na barve hráče
                if (stranaPrvniPolicko.getTileState() != 0 && stranaPrvniPolicko.getDarkPlayer() != playerDark && stranaPrvniPolicko != from) { // pokud políčko není prázdné a je protivníka a není from
                    return true; // vrati true, policok sousedi s figurkou
                }
            }



        }

        return false;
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








    public Tile[] chooseMove(){

        if(c.getGameState() == c.getNORMAL()){

        /*
            // prioretizuje figurky ktere jsou na zacatku tahu v ohrozeni a bude se je snazit dat pryc z cesty
            saveAllThatAreEndangeredAtStart();
            if(!endangeredTilesAtStart.isEmpty()){ // pokud je v endangered tiles záznam

            }else{ // pokud je endangered tiles prázdný

            }
        */

            //vynuluje pocet tahu z minuleho kola
            pocetTahuKamen = 0;
            pocetTahuDam = 0;

            for (Tile[] row : c.getTiles()) { // projde row
                for (Tile t : row) { // projde col

                    if(t.getTileState() == 0 || t.getDarkPlayer() != c.isPlayerDark()){ // pokud není políčko stejného hráče jako hráče na tahu
                        continue; /// zdroj continue: ai??? // ttoto policko se preskoci a program pokracuje na dalsi
                    }

                    c.calculateDirections(t);


                    if(t.getTileState() == 1){ // pokud je políčko kámen

                        boolean barvaHrace = t.getDarkPlayer(); // ulozi se dark player do barva hrace pro zjednoduseni

                        // tmavy hrac jde nahoru (0 a 1)  svetly dolu (2 a 3)
                        int prvniStrana = 0; // pokud tmavy
                        if (!barvaHrace) {
                            prvniStrana = 2; // pokud svetly
                        }

                        for (int strana = prvniStrana; strana < prvniStrana + 2; strana++) { // projde jen 2 strany podle počáteční - od 0 nebo 2 - zavisi na barve hráče
                            int id1 = c.directions[strana][0]; // prvni policko v tom smeru

                            if (id1 != -1) { // pokud je id na desce
                                Tile to = c.getTileById(id1);

                                if(to.getTileState()==0 && !isEndangered(to, t, barvaHrace)){ // pokud je policko volne a pokud figurka příští kolo na tomto políčku nebude sebrána isEndangered(kam, odkud, barva hráče)
                                    // figurka t se přida jako policko odkud se bude jybat a policko to se prida jako cilove policko

                                    tahyProKamen[pocetTahuKamen][0] = t; //odkud
                                    tahyProKamen[pocetTahuKamen][1] = to; // kam
                                    pocetTahuKamen++; // prida se pocet tahu

                                }
                                c.calculateDirections(t);// isendangered pole directions prepsal, musi se vypocitat znova na tile t


                            }

                        }


                    }if(t.getTileState() == 2){ // pokud je políčko dáma

                        boolean barvaHrace = t.getDarkPlayer(); // ulozi se dark player do barva hrace pro zjednoduseni

                        for (int strana = 0; strana < 4; strana++) { // dáma jde vsemi 4 smery
                            for (int p = 0; p < 7; p++) { // policko po policku od damy pryc

                                int id = c.directions[strana][p]; // prvni, druhe, ... policko v tom smeru
                                if (id == -1) { // konec desky
                                    break; // pokracuje se dalsim smerem
                                }

                                Tile to = c.getTileById(id);
                                if (to.getTileState() != 0) { // narazila na figurku
                                    break; // dal uz nejde, dalsi smer
                                }

                                //c.calculateDirections(t); // isEndangered prepsal c.directions, vratime diagonaly damy

                                if (!isEndangered(to, t, barvaHrace)) { // pokud nebude dama na tomto miste ohrozena

                                    tahyProDamu[pocetTahuDam][0] = t;   // odkud
                                    tahyProDamu[pocetTahuDam][1] = to;  // kam
                                    pocetTahuDam++; // prida se pocet tahu
                                }
                                c.calculateDirections(t); // isendangered pole directions prepsal, musi se vypocitat znova na tile t
                            }
                        }

                    }

                }
            }


            chooseFinalMove();
            return finalTah;
        }

        if(c.getGameState() == c.getFORCED_PICK_PIECE()){
            ArrayList<Tile[]> bezpecneSkoky = new ArrayList<>(); // {odkud, kam}, po kterych figurka nebude ohrozena
            ArrayList<Tile[]> vsechnySkoky = new ArrayList<>();  // vsechny povolene skoky

            ArrayList<Tile> povinne = new ArrayList<>(c.getForcedTiles()); // KOPIE seznamu figurek, ktere musi skakat

            for (Tile figurka : povinne) {
                c.addJumpableForcedTiles(figurka); // spocita cile skoku do c.jumpableTiles
                ArrayList<Tile> cile = new ArrayList<>(c.getJumpableTiles()); // KOPIE, sdileny seznam se pri dalsi figurce vymaze

                for (Tile cil : cile) {
                    Tile[] skok = {figurka, cil};
                    vsechnySkoky.add(skok);

                    if (jeSkokBezpecny(figurka, cil, figurka.getDarkPlayer())) {
                        bezpecneSkoky.add(skok);
                    }
                }
            }
            c.getJumpableTiles().clear(); // vratime sdileny seznam, jak byl

            ArrayList<Tile[]> vyber = bezpecneSkoky;
            if (vyber.isEmpty()) {       // zadny skok neni bezpecny, ale skocit musi
                vyber = vsechnySkoky;
            }
            if (vyber.isEmpty()) {
                return null;             // nemelo by se stat, zalohu resi controller
            }

            finalTah = vyber.get(random.nextInt(vyber.size()));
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
