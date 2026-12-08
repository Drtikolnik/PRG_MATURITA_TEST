package com.example.prg_maturita;

import java.util.ArrayList;

public class DefenceAI {

    HelloController c = new HelloController();

    Tile[][] tahyProKamen = new Tile[24][2]; // 0=from / 1=to    //24 = maximální počet tahů 12 kamenu, tedy kdyby každy  kamen mohl udělat tah, kazdy by svoje 2 tahy mel ulozene
    Tile[][] tahyProDamu = new Tile[0000][0000]; // 0=from / 1=to    //24 = maximální počet tahů 12 kamenu, tedy kdyby každy  kamen mohl udělat tah, kazdy by svoje 2 tahy mel ulozene

    Tile[] finalTah =  new Tile[2]; // 0=from / 1=to

    public boolean isEndangered(Tile to, Tile from,  boolean playerDark) {
        //krok 1: pokud policko ma na horni nebo dolni (podle barvy hrace ktery kontrolu zavola) diagonale bude na prvni dalsi pozici figurka, na te diagonaly opacne diagonale je v bezpeci (např. pokud je hned nad polickem figurka ktera neni from, rekneme ze na diagonale 0, diagonala 3 by se nemusela kontrolovat / nebo kdyby byla na diagobale 1, diagonala 2 by se nemusela kontrolovat)
        //krok2: kontrola kamene: pokud kontrolovane policko diagonalne sousedi s kamenem protivníka (pouze z opačné strany desky, např pokud kontrolu zavolal svetly hrac, bude se kontrolovat pouze diagonala 2 a 3) returne se true = figurka by byla v nebezpeci
        //krok 3 : kontrola damy: pokud kontrolovane policko ma na kontrolovane diagonale primou cestu k dame (na diagonale od policka neni nic jineho nez prazdne policka a potom dama) returne se true
        // na komec se returnne false, pokud by ani jedna z techto kontrol nevratila true

        //int prvniStrana = 0; // pokud tmavy
        //if (!playerDark) {
        //    prvniStrana = 2; // pokud svetly
        //}

        if()



        return false;
    }

    public void chooseFinalTah(){

    }



    public void chooseMove(){

        if(c.getGameState() == c.getNORMAL()){

            for (Tile[] row : c.getTiles()) { // projde row
                for (Tile t : row) { // projde col

                    if(t.getDarkPlayer() != c.isPlayerDark()){ // pokud není políčko stejného hráče jako hráče na tahu
                        continue; /// zdroj continue: ai??? // ttoto policko se preskoci a program pokracuje na dalsi
                    }

                    c.calculateDirections(t);

                    if(t.getTileState() == 1){ // pokud je políčko kámen
  ////
                        boolean barvaHrace = t.getDarkPlayer(); // ulozi se dark player do barva hrace pro zjednoduseni
                        int i = 0; // zalozi se i, ktery urcuje na jakou pozici se ulozi tah = urcuje pozici tahu v listu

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
                                    tahyProKamen[i][0] = t; //odkud
                                    tahyProKamen[i][1] = to; // kam

                                    i++;

                                }





                            }

                        }
////

                    }if(t.getTileState() == 2){ // pokud je políčko dáma


                    }

                }
            }



        }

        if(c.getGameState() == c.getFORCED_PICK_PIECE()){

        }

        if(c.getGameState() == c.getFORCED_PICK_TARGET()){

        }

        if(c.getGameState() == c.getGAME_OVER()){
            // nic neudelej
        }



    }









}
