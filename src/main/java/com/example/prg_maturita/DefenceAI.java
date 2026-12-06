package com.example.prg_maturita;

public class DefenceAI {

    HelloController c = new HelloController();




    public void chooseMove(){

        if(c.getGameState() == c.getNORMAL()){

            for (Tile[] row : c.getTiles()) { // projde row
                for (Tile t : row) { // projde col

                    if(t.getDarkPlayer() != c.isPlayerDark()){ // pokud není políčko stejného hráče jako hráče na tahu
                        continue; /// zdroj continue: ai??? // ttoto policko se preskoci a program pokracuje na dalsi
                    }

                    c.calculateDirections(t);

                    if(t.getTileState() == 1){ // pokud je políčko kámen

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
