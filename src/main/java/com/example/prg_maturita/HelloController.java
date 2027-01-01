package com.example.prg_maturita;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.control.Button;

import java.util.ArrayList;

public class HelloController {
    @FXML
    private Label welcomeText;
    @FXML
    private GridPane deska;


    //listy/pole
    Tile[][] tiles = new Tile[8][8];
    int[][] directions = new int[4][7]; //0=leva nahhore / 1=vpravo nahore / 2=vlevo dole / 3=vpravo dole
    ArrayList<Tile> jumpableTiles = new ArrayList<>();
    ArrayList<Tile> forcedTiles = new ArrayList<>();

    //políčka
    private Tile checkerTile;
    private Tile destinationTile;

    //stavy hry
    private int NORMAL = 0; // normální tah, hraac hybe figurkama a nikoho nepreskakuje
    private int FORCED_PICK_PIECE = 1; // detekovan forced jump, hrac musi vybrtat se kterou figurkou chce jump provest
    private int FORCED_PICK_TARGET = 2; // hrac uz figurku vybral, ted vybira kam s figurkou bude tahnout
    private int GAME_OVER = 3; // hrac uz figurku vybral, ted vybira kam s figurkou bude tahnout
    private int gameState = NORMAL; //

    //ai
    private AIChooserI ai;          // aktualne zvolena AI; null = hraji dva lide
    public static int AI_NONE = 0;      // dva lide
    public static int AI_DEFENCE = 1;   // DefenceAI
    public static int AI_ATTACK = 2;         // AttackAI
    public static int AI_ADVANCED = 3;         // AdvancedAI

    //private boolean LIGHT = false;
    //private boolean DARK = true;
    //private boolean playerColour = LIGHT;


    /// /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    //vygeneruje policka do listu tiles
    public void generateTiles() {
        int id = 0;
        boolean isDark;

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                isDark = false;

                if ((col + row + 1) % 2 == 0) {
                    isDark = true;
                }
                tiles[row][col] = new Tile(row * 8 + col, row, col, isDark);

            }
        }

    }

    //zobrazi policka
    public void displayTiles() {
        for (Tile[] row : tiles) {
            for (Tile t : row) {

                Button btn = t.getButton();
                btn.setOnAction(e -> handleTileClick(t));
                deska.add(btn, t.getCol(), t.getRow());
            }
        }

    }

    //vypne svetle policka/tlacitka
    public void disableLightTiles() {
        for (Tile[] row : tiles) {
            for (Tile t : row) {
                Button btn = t.getButton();
                if (!t.getDarkTile()) {
                    btn.setDisable(true);
                    btn.setStyle("-fx-opacity: 1.0;");
                }

            }
        }
    }

    /// /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //pokud user klikme na políčko...
    @FXML
    protected void handleTileClick(Tile tile) {
        //System.out.println("Tile Clicked");
        //tile.outlineTile();
        if (gameState == FORCED_PICK_PIECE) { // hrac musi vybrat s jakou figurkou udela forced jump - // presmerovani z startturn

            if (forcedTiles.contains(tile)) { // pokud klikl na jeden z forced podsvicenych figurek
                checkerTile = tile;
                clearAllOutlines(); // odoutlinene vsechny popdsvicene figurky
                checkerTile.outlineTile();
                addJumpableForcedTiles(checkerTile); // spocita a prida do jumpable tiles cile/mozna policka
                outlineTiles(jumpableTiles); // otlninene policka kam muze hrac tahnout
                gameState = FORCED_PICK_TARGET; // zmeni se stav tahu
            }
            // pokud klikl na neco jineho nic se nestane

        } else if (gameState == FORCED_PICK_TARGET) { // hrac musi vybrat na jeke policko udela forced jump

            if (jumpableTiles.contains(tile)) { // pokud klikne na policko
                jumpTile(checkerTile, tile); // tile je cil kam chci  skocit, checker tile pocatek aka figurka se kterou chci skocit
            } else { // pokud ne - zpatky na forced pick piece
                clearAllOutlines();
                //jumpableTiles.clear();
                //checkerTile = null;
                outlineTiles(forcedTiles);
                gameState = FORCED_PICK_PIECE;
            }

        } else if (gameState == NORMAL) { // NORMAL - jen hybe jakoukoli figurkou

            if (jumpableTiles.contains(tile)) { //pokud klikne na označené pole

                clearAllOutlines();
                moveTile(checkerTile, tile); // tile je cil kam chci presunout, checker tile je pocatek aka figurka kterou chci presunout
                endTurn();

            } else { //pokud klikne an neoznacenou fugurku nebo na prazdny tile
                clearAllOutlines();
                if (tile.getTileState()!=0 && tile.getDarkPlayer() == playerDark){ // pokud polico neni prazdne a zaroven je to figurka hrace na tahu
                    tile.outlineTile(); // take se outlninne
                }

                jumpableTiles.clear(); // vymaze stare cile
                checkerTile = null;

                if (tile.getTileState() != 0 && tile.getDarkPlayer() == playerDark) { //pokiud tile neni prazdny a je to moje figurka
                    checkerTile = tile;
                    addJumpableTiles(checkerTile);
                    outlineTiles(jumpableTiles);
                }
            }

        } else if (gameState == GAME_OVER) { // pokud hra byla ukoncena
            // nic neudelej
        }


    }

    public void startGame(int aiTyp) {
        chooseAi(aiTyp); // podle vybrane ai vytvori instanci AI
        startTurn(); // zacne hru/prvni kolo
    }

    public void startTurn() { //zzz
        //clearAllOutlines();
        //jumpableTiles.clear();
        checkerTile = null;

        findForcedTiles(); // prohleda pole a nalezy da do pole forcedtiles

        if (forcedTiles.isEmpty()) { // pokud nic nenaslo
            gameState = NORMAL; // normalni tah
        } else {// pokud ano
            outlineTiles(forcedTiles); // zobrazi to hracovi
            gameState = FORCED_PICK_PIECE; // hrac musi vybrat figurku se kterou forced jump udela
        }

        checkForGameOver();

        aiPlayIfNeeded();

        ///mozne volani metody pro spusteni ai
    }

    public void chooseAi(int typ) {
        if (typ == AI_DEFENCE) {
            ai = new DefenceAI(this);
        } else if (typ == AI_ATTACK) {
            ai = new AttackAI(this);
        } else if (typ == AI_ADVANCED) {
            // ai = new AdvancedAI(this);
        } else {
            ai = null; // AI_NONE: hraji dva lide
        }
    }

    private void aiPlayIfNeeded() {
        if (ai == null || playerDark) { // pokud je ai null nebo je na tahu tmavy hrac
            return; // ai hrat nema
        }

        Tile[] tah = ai.chooseMove(); // {odkud, kam}

        if (tah == null) {
            System.out.println("AI tah nevybralo: pouziti zalohy");
            tah = findAnyMove(); // AI nic nevybrala -> metoda najde prvni legalni tah
            System.out.println("zaloha vybrala tah: " + tah[0].getId() + " -> " + tah[1].getId()+ ")");
        }

        handleTileClick(tah[0]); // "klik" na figurku
        handleTileClick(tah[1]); // "klik" na cil
    }

    private Tile[] findAnyMove() {
        if (gameState == FORCED_PICK_PIECE) {
            for (Tile piece : forcedTiles) {
                addJumpableForcedTiles(piece);
                if (!jumpableTiles.isEmpty()) {
                    Tile cil = jumpableTiles.get(0);
                    jumpableTiles.clear();
                    return new Tile[]{piece, cil};
                }
            }
        } else if (gameState == NORMAL) {
            for (Tile[] row : tiles) {
                for (Tile t : row) {
                    if (t.getTileState() != 0 && t.getDarkPlayer() == playerDark) {
                        addJumpableTiles(t);
                        if (!jumpableTiles.isEmpty()) {
                            Tile cil = jumpableTiles.get(0);
                            jumpableTiles.clear();
                            return new Tile[]{t, cil};
                        }
                    }
                }
            }
        }
        return null;
    }


    public boolean hasAnyMove() { // zkontroluje a returne, jestli ma hrac na tahu mozne tahy
        for (Tile[] row : tiles) { // v kazde radce
            for (Tile t : row) { // pro kazde policko v radce
                if (t.getTileState()!=0 && t.getDarkPlayer() == playerDark) { // pokud je to figurka hrace na tahu
                    addJumpableTiles(t); // pokud ma dana figurka mozny skok ulozi ji do listu jumpabletiles
                    if(!jumpableTiles.isEmpty()) { // pokud  jumpabletiles neni prazdne - musi se kontrolovat hned za ddjumpable prtotoze na zacatku addjumpable se list opet vymaze, takze pri dalsim cyklu by byla ulozen jen nejnovejsi policko
                        jumpableTiles.clear(); // vymaze se list
                        return true; // vrati true = hrac ma mozne tahy a na return false nedojde
                    }

                }
            }
        }

        return false; // hrac nema skoky
    }


    public void checkForGameOver(){ // nacte udaje ze hry do metody engame ktera ji popripade ukonci
        int pocetDark = 0;
        int pocetLight = 0;

        for (Tile[] row : tiles) {
            for (Tile t : row) {
                if (t.getTileState() != 0) {//pokud policko je figurka a neni prazdne
                    if (t.getDarkPlayer()) { // pokud je figurka tmaveho hrace
                        pocetDark++; // pripocteme bod pro tmaveho hrace
                    } else if (!t.getDarkPlayer()) { // pokud e figurka svetleho hrace
                        pocetLight++; // pripocteme bod pro svetleho hrace
                    }
                }
            }
        }

        endGame(pocetDark, pocetLight);

    }

    public void endGame(int pocetDark, int pocetLight) { // ukonci hru, pokud jsou splneny podminky
        if (pocetDark == 0) { // pokud tmavy hrac nema zadne figurky nebo tmavy hrac nemuze udělat zadne dalsi tahy
            //System.out.println("HRA SKONČILA: VYHRÁL SVĚTLÝ HRÁČ!");
            gameEndAlert("VYHRÁL SVĚTLÝ HRÁČ!");
            //System.exit(0);
            gameState = GAME_OVER; // hra prejde do stavu gameover == nic se nebude dít
        }
        if (pocetLight == 0) { // pokud svetly hrac nema zadne figurky nebo svetly hrac nemuze udělat zadne dalsi tahy
            //System.out.println("HRA SKONČILA: VYHRÁL TMAVÝ HRÁČ!");
            gameEndAlert("VYHRÁL TMAVÝ HRÁČ!");
            //System.exit(0);
            gameState = GAME_OVER; // hra prejde do stavu gameover == nic se nebude dít
        }


        if (gameState != GAME_OVER && forcedTiles.isEmpty() && !hasAnyMove()) { // pokud nnei konec hry a forced tiles je prazdne a hrac nema zadne mozne skoky
            if (playerDark) { // pokud je na tahu tmavy hrac
                gameEndAlert("VYHRÁL SVĚTLÝ HRÁČ!"); // prohraje tmavy hrac = kontrola se delala pro tmaveho hrace
            } else { // pokud je na tahu svetly hrac
                gameEndAlert("VYHRÁL TMAVÝ HRÁČ!"); // prohraje svetly hrac = kontrola se delala pro svetleho hrace
            }
            gameState = GAME_OVER; // hra prejde do stavu gameover == nic se nebude dít
        }




    }


    private void gameEndAlert(String endMessage) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("KONEC HRY");
        alert.setHeaderText(null);
        alert.setContentText(endMessage);
        alert.showAndWait();
        //Platform.runLater(() -> alert.showAndWait()); // pokud by se okno snazilo spustit pri vykreslovani desky, program spadne. s platformou ale pocka na dokresleni desky - vyuziti jen pri testovami
    }


    public void outlineTiles(ArrayList<Tile> list) {
        for (Tile t : list) {
            t.outlineTile();
        }
    }


    public void clearAllOutlines(){
        //for(Tile jumpable : jumpableTiles){
        //    jumpable.clearOutlineTile();
        //}
        //for (Tile forced : forcedTiles) {
        //    forced.clearOutlineTile();
        //}
        for(Tile[] row : tiles){
            for (Tile t : row) {
                if(t.getDarkTile()){
                    t.clearOutlineTile();
                }

            }

        }
    }

    public void endTurn(){
        playerDark = !playerDark; // zmeni hrace
        startTurn(); // zacne dalsi kolo
    }


    /*
    public void jumpTile(Tile from, Tile to) {// pro preskoceni figurky
        clearAllOutlines(); // odoutlinene cilova policka
        jumpableTiles.clear(); // pro jistotu vymaze jumppabvle tiles

        Tile sebrany = tiles[(from.getRow() + to.getRow()) / 2][(from.getCol() + to.getCol()) / 2]; // operace vzdy vrati cislo mezi zacatkem a cilem

        moveTile(from, to);            // BOD 3: kámen se přesune

        sebrany.setTileState(0);       // přeskočený soupeř zmizí
        sebrany.setDarkPlayer(null);
        sebrany.updateTileImage();

        // overuje jestli ta sama figurka musi skakat znovu
        forcedTiles.clear();
        addJumpableForcedTiles(to); // ulozi forced tiles do seznamu jumpableTiles pokud nejaky je
        if (!jumpableTiles.isEmpty()) { // pokud jumpabletiles neni prazny aka pokud figurka musi skakat znovu
            jumpableTiles.clear(); // znovu vymaze policka z jumpable tiles

            forcedTiles.add(to); // prida figurku do seznamu forcedtiles
            outlineTiles(forcedTiles); // oznaci ji
            gameState = FORCED_PICK_PIECE;// prepna na game mod kde hrac musi vybrat s jakou figurkou skoci
        } else { // pokud nema dalsi forced jumps
            endTurn(); // konec tahu, zacne dalsi kolo
        }
    }

    */
    public void jumpTile(Tile from, Tile to) {// pro preskoceni figurky
        clearAllOutlines(); // odoutlinene cilova policka
        jumpableTiles.clear(); // pro jistotu vymaze jumppabvle tiles

        Tile sebrany = findJumpedTile(from, to); // metoda vrati ktere policko se preskocilo, takze sebrany je bud preskocene policko nebo null(to by se ale stat nemelo)

        moveTile(from, to); // presunuti figurky

        // odstraneni preskocene figurky
        sebrany.setTileState(0); // nastaveni figurky na prazdne policko
        sebrany.setDarkPlayer(null); // nepatri zadnemu hraci
        sebrany.updateTileImage(); // aktualizuje se grafika policka


        // overuje jestli ta sama figurka musi skakat znovu
        forcedTiles.clear();

            //overeni povyseni
        if (!(from.getTileState() == 1 && to.getTileState() == 2)){ // pokud figurka nebyla povýšena (! pokud na policku from byla kámen a po skoku je na policku to dámou)
            addJumpableForcedTiles(to); // ulozi forced tiles do seznamu jumpableTiles pokud nejaky forced tile je
        }

        if (!jumpableTiles.isEmpty()) { // pokud jumpabletiles neni prazny aka pokud figurka musi skakat znovu
            jumpableTiles.clear(); // znovu vymaze policka z jumpable tiles

            forcedTiles.add(to); // prida figurku do seznamu forcedtiles
            outlineTiles(forcedTiles); // oznaci ji
            gameState = FORCED_PICK_PIECE;// prepna na game mod kde hrac musi vybrat s jakou figurkou skoci
            aiPlayIfNeeded(); // pokud je hrac na tahu AI, ai je zavolana znovu a znovu bude skakat
        } else { // pokud nema dalsi forced jumps
            endTurn(); // konec tahu, zacne dalsi kolo
        }
    }

    public Tile findJumpedTile(Tile from, Tile to) { // najde a vrati preskocenou figurku pri skoku

        // do kterych stran se jde po diagonalech - nahoru/dolu, doleva/doprava
        int smerRadek = -1; // jde se radkem nahoru
        if (to.getRow() > from.getRow()) { // pokud je ale to smerem dolu
            smerRadek = 1; // jde se radkem dolu
        }

        int smerSloupec = -1; // jde se doleva
        if (to.getCol() > from.getCol()) { // pokud je ale to smerem doprava
            smerSloupec = 1; // jde se doprava
        }

        // jde se postupne polickama od from az k cili/to
        int r = from.getRow() + smerRadek; // z vypocitaneho smeru nacteme prvni row ktery se bude kontrolovat
        int c = from.getCol() + smerSloupec; // z vypocitaneho smeru nacteme prvni col ktery se bude kontrolovat

        while (r != to.getRow()) { // dokud nebude kontrolovane policko cil-to
            if (tiles[r][c].getTileState() == 0) { // pokud je policko prazdne
                r += smerRadek; // z vypocitaneho smeru aktualizujeme kontrolovany radek a sloupec na dalsi v smeru a zopakujeme cyklus
                c += smerSloupec;
            }else{// pokud neni policko prazdne
                return tiles[r][c]; // vrati ten tile, tutis preskocenou figurku
            }

        }
        return null; // pokud se ale nic nenajde, vrati null, tedy nic
    }


    public void moveTile(Tile from, Tile to) { // pro klasicke pohnuti figurky

        to.setTileState(from.getTileState());
        to.setDarkPlayer(from.getDarkPlayer());
        //to.updateTileImage();

        from.setTileState(0);
        from.setDarkPlayer(null);

        to.updateTileImage();
        from.updateTileImage();

        if (to.getRow() == 0 || to.getRow() == 7) { // pokud figurka dojde na konec desky k protihraci -> promeni se v damu
            to.setTileState(2); // tile state se zmeni na damu
            to.updateTileImage(); // aktualizuje se grafika
        }
    }


    boolean playerDark = true;
    public void calculateDirections(Tile tile){
        // cele pole directions se predem nastavi na -1, aby jsme dobre poznali pole ktere nema zadnou hodnotu/neprobejl na miste zapis
        for (int[] direction : directions) { // pro kazde direction
            java.util.Arrays.fill(direction, -1); // zaplni se -1
        }

        //leva nahore, prava nahore, leva dole, prava dole
        int[] krok = {-9, -7, 7, 9}; // o kolik se zmeni id
        int[] sloupec = {-1, 1, -1, 1}; // o kolik se zmeni sloupec

        for (int strana = 0; strana < 4; strana++) { //pro každou diagonalni stranu
            int id = tile.getId();// nacte se id aktualniho tilu
            int col = tile.getCol();//nacte se col tilu pro kontrolu

            for (int mistoVListu = 0; mistoVListu < 7; mistoVListu++) { // pro kazde misto 1-7 v jedne strane
                id = id + krok[strana]; //vypocita id
                col = col + sloupec[strana];

                if (id<0 || id>63 || col<0 || col>7) { // pokud je id mimo desku
                    //nic se nestane
                }else{ // pokud je validni
                    directions[strana][mistoVListu] = id; // ulozi se do directions
                }

            }
        }

    }

    public Tile getTileById(int id) { // returne tile s timto id
        return tiles[id / 8][id % 8]; //vypocita row a col na desce z id
    }


    public void addJumpableForcedTiles(Tile tile) { // zkontroluje  jestli dany tile musi udelat forced jump
        jumpableTiles.clear();
        calculateDirections(tile);  // spocita directions pro tuhle figurku
        boolean barvaHrace = tile.getDarkPlayer();

        if(tile.getTileState() == 1){ // pokud kamen
            // tmavy hrac jde nahoru (0 a 1)  svetly dolu (2 a 3)
            int prvniStrana = 0; // pokud tmavy
            if (!barvaHrace) {
                prvniStrana = 2; // pokud svetly
            }

            for (int strana = prvniStrana; strana < prvniStrana + 2; strana++) {// projde jen 2 strany podle počáteční - od 0 nebo 2 - zavisi na barve hráče
                int id1 = directions[strana][0]; // sousedni policko
                int id2 = directions[strana][1]; // policko za sousednim polickem

                if (id1!=-1 && id2!=-1) { // pokud jsou id na desce
                    Tile sousedni= getTileById(id1);
                    Tile zaSousednim = getTileById(id2);

                    // pukud je sousedni policko figruka a je soupere && pokud je policko za nim volne
                    if ((sousedni.getTileState()!=0 && sousedni.getDarkPlayer()!=barvaHrace) && (zaSousednim.getTileState()==0)) {
                        jumpableTiles.add(zaSousednim); // prida se do jumpable tiles - pouziva se primo pro zobrazeni-handletileclick, nebo neprimo pro zjisteni jestli ma figurka forced jump-findForcedTiles
                    }
                }
            }

        }else if(tile.getTileState() == 2){ // pokud dama
            ///

            int[][] mojeDirections = new int[4][7];
            for (int s = 0; s < 4; s++) {
                mojeDirections[s] = directions[s].clone();
            }



            ArrayList<Tile> vysledky = new ArrayList<>(); // vlastni seznam pro vysledne policka, protoze rekurze nize vymaze sdileny jumpableTiles


            for (int strana=0; strana<4; strana++) { // pro vsechny 4 diagonaly
                int p = 0; // zalozime id proi policko konkretni v diagonale

                // 1 - prekrocit prazdna policka
                while (p<7 && directions[strana][p] != -1 && getTileById(directions[strana][p]).getTileState()==0) { // dokud policko neni mimo desku a je to prazdne policko aka nema figurku
                    p++; // dalsi policko
                }

                // 2 - na místě p je první figurka (nebo konec desky)
                if (p < 7 && directions[strana][p] != -1) { // pokud policko neni mimo desku
                    Tile figurka = getTileById(directions[strana][p]); // ulozime figurku

                    if (figurka.getDarkPlayer() != barvaHrace) { // pokud to je soupeř
                        p++; // posuneme na dalsi policko

                        // 3 - kazde dalsi policko je cil skoku - dokud nenarazi na dalsi figurku
                        ArrayList<Tile> cile = new ArrayList<>(); // sem se ukladaji vsechna volna policka a nevede od nich dalsi forced skok
                        ArrayList<Tile> cileSForcedSkokem = new ArrayList<>(); // sem se ukladaji vsechna volna policka a vede od nich dalsi forced skok

                        while (p<7 && directions[strana][p] != -1 && getTileById(directions[strana][p]).getTileState() == 0) { // dokud policko neni mimo desku a je prazdne aka nema figurku
                            cile.add(getTileById(directions[strana][p])); // prida se do jumpable tiles /-jumpablleTiles.
                            Tile cil =  getTileById(directions[strana][p]);

                            int figurkaStav = figurka.getTileState();
                            Boolean figurkaBarva = figurka.getDarkPlayer();

                            tile.setTileState(0);                 // dama opustila start
                            tile.setDarkPlayer(null);
                            figurka.setTileState(0);              // preskoceny soupeř zmizel
                            figurka.setDarkPlayer(null);
                            cil.setTileState(2);                  // dama stoji na cili
                            cil.setDarkPlayer(barvaHrace);

                            addJumpableForcedTiles(cil);          // REKURZE: najde skoky dámy z cíle
                            boolean muzeSkakatDal = !jumpableTiles.isEmpty();

                            // vratime vse zpet
                            cil.setTileState(0);
                            cil.setDarkPlayer(null);
                            figurka.setTileState(figurkaStav);
                            figurka.setDarkPlayer(figurkaBarva);
                            tile.setTileState(2);
                            tile.setDarkPlayer(barvaHrace);

                            calculateDirections(tile);            // directions zpet patri nasi dame

                            if (muzeSkakatDal) {
                                cileSForcedSkokem.add(cil);
                            }

                            p++; // jde se na dalsi policko
                        }

                        // 4 - pokud nektery cil vede k dalsimu branni, musi se vybrat z nich
                        if (!cileSForcedSkokem.isEmpty()) {
                            vysledky.addAll(cileSForcedSkokem);
                        } else {
                            vysledky.addAll(cile);
                        }


                    }
                }
            }

            // az ted zapiseme vysledek do sdileneho seznamu
            jumpableTiles.clear();
            jumpableTiles.addAll(vysledky);

        }

    }


    public void findForcedTiles() { // projde celou desku a ulozi tile ktery musi udelat forced jump
        forcedTiles.clear();

        for (Tile[] row : tiles) { // projde row
            for (Tile t : row) { // projde col

                if (t.getTileState()!=0 && t.getDarkPlayer()==playerDark) { // pokud je to figurka a je hrace na tahu
                    addJumpableForcedTiles(t); // pridaji se policka do jumpable tiles - pouziva se na zjisteni jestli ma figurrka forced jump
                    if (!jumpableTiles.isEmpty()) { // pokud jumpable tiles nejsou prazda - neboli jestli ma policko forced jumable tiles
                        jumpableTiles.clear(); // list se vycisti
                        forcedTiles.add(t); // policko od ktereho se to pocita se prida do forced tiles - figurka
                    }
                }
            }
        }
    }






    public void addJumpableTiles(Tile tile) {
        jumpableTiles.clear();
        calculateDirections(tile);

        boolean barvaHrace = tile.getDarkPlayer();

        if(tile.getTileState() == 1) { // pokud kamen
            // tmavy hrac jde nahoru (0 a 1)  svetly dolu (2 a 3)
            int prvniStrana = 0; // pokud tmavy
            if (!barvaHrace) {
                prvniStrana = 2; // pokud svetly
            }

            for (int strana = prvniStrana; strana < prvniStrana + 2; strana++) { // projde jen 2 strany podle počáteční - od 0 nebo 2 - zavisi na barve hráče
                int id1 = directions[strana][0]; // prvni policko v tom smeru

                if (id1 != -1) { // pokud je id na desce
                    Tile to = getTileById(id1);

                    // pukud je sousedni policko figruka a je soupere && pokud je policko za nim volne
                    if (to.getTileState() == 0) {
                        jumpableTiles.add(to); // pridani do jumpable tiles
                    }
                }

            }

        }if(tile.getTileState() == 2){
            ///
            for (int strana = 0; strana < 4; strana++) { // vsechyn 4 diagonalni strany
                for (int p = 0; p < 7; p++) { // policko po policku od figurky dal
                    int id = directions[strana][p]; // nacte konkretni policko z diagonalu

                    if (id == -1) { // pokud je policko mimo konec desky || hlavně pokud nebylo vyplneno tudiz je -1
                        break; // konec for cyklu
                    }

                    Tile to = getTileById(id); // ullozi se do to poloicko

                    if (to.getTileState() != 0) { // pokud to neni volne policko
                        break; // konci se for cyklus
                    }

                    jumpableTiles.add(to); // ulozi se
                }
            }
        }




    }

    /*
    public void addJumpableForcedTiles(Tile tile) {
        //jumpableTiles.clear(); - nemusi byt tady, je uz v hasforcedjump
        hasForcedJump(tile);
    }
    */

    private void setPiece(int row, int col, int state, Boolean dark) {
        tiles[row][col].setTileState(state);
        tiles[row][col].setDarkPlayer(dark);
        tiles[row][col].updateTileImage();
    }

    private void clearBoard() {
        for (Tile[] row : tiles) {
            for (Tile t : row) {
                if (t.getDarkTile()) {
                    setPiece(t.getRow(), t.getCol(), 0, null);
                }
            }
        }
    }

    @FXML
    public void initialize() {
        generateTiles();
        displayTiles();
        disableLightTiles();

        //zkouska ai
        //chooseAi(AI_ATTACK);





        //zkouska
        // DOČASNÝ TEST (později smazat)

        /*
        //test defenceai forced pic piece/target
        clearBoard();
        setPiece(2, 3, 1, false);   // svetly kamen (AI)
        setPiece(3, 2, 1, true);    // tmavy kamen, preskoci se na (4,1)
        setPiece(3, 4, 1, true);    // tmavy kamen, preskoci se na (4,5)
        setPiece(5, 2, 1, true);    // tmavy kamen, ktery by sebral kamen na (4,1)
        playerDark = false;         // na tahu je svetly = AI
        chooseAi(AI_DEFENCE);
        startTurn();

        //test blok
        clearBoard();
        setPiece(1, 0, 1, true);     // tmavý kámen v rohu
        setPiece(0, 1, 1, false);    // světlý kámen, který ho blokuje
        Platform.runLater(this::startTurn);

        //test posledni figurka
        clearBoard();
        setPiece(5, 2, 1, true);     // tmavý kámen
        setPiece(4, 3, 1, false);    // světlý kámen, který se bere

        //test nekolikanasobne brani
        tiles[4][3].setTileState(1);
        tiles[4][3].setDarkPlayer(false);
        tiles[4][3].updateTileImage();

        tiles[1][2].setTileState(0);          // uvolníme (1,2), aby se dalo skákat dál
        tiles[1][2].setDarkPlayer(null);
        tiles[1][2].updateTileImage();
        */

        //test nekolikanasobneho brani damy
        /*
        clearBoard();
        setPiece(7, 0, 2, true);    // tmavá dáma
        setPiece(4, 3, 1, false);   // S
        setPiece(1, 4, 1, false);   // Z
        */

        startTurn();
    }


    public int[][] getDirections() {
        return directions;
    }

    public void setDirections(int[][] directions) {
        this.directions = directions;
    }

    public ArrayList<Tile> getJumpableTiles() {
        return jumpableTiles;
    }

    public void setJumpableTiles(ArrayList<Tile> jumpableTiles) {
        this.jumpableTiles = jumpableTiles;
    }

    public ArrayList<Tile> getForcedTiles() {
        return forcedTiles;
    }

    public void setForcedTiles(ArrayList<Tile> forcedTiles) {
        this.forcedTiles = forcedTiles;
    }

    public Tile[][] getTiles() {
        return tiles;
    }

    public void setTiles(Tile[][] tiles) {
        this.tiles = tiles;
    }

    public int getGameState() {
        return gameState;
    }

    public void setGameState(int gameState) {
        this.gameState = gameState;
    }

    public int getGAME_OVER() {
        return GAME_OVER;
    }

    public void setGAME_OVER(int GAME_OVER) {
        this.GAME_OVER = GAME_OVER;
    }

    public int getFORCED_PICK_TARGET() {
        return FORCED_PICK_TARGET;
    }

    public void setFORCED_PICK_TARGET(int FORCED_PICK_TARGET) {
        this.FORCED_PICK_TARGET = FORCED_PICK_TARGET;
    }

    public int getFORCED_PICK_PIECE() {
        return FORCED_PICK_PIECE;
    }

    public void setFORCED_PICK_PIECE(int FORCED_PICK_PIECE) {
        this.FORCED_PICK_PIECE = FORCED_PICK_PIECE;
    }

    public int getNORMAL() {
        return NORMAL;
    }

    public void setNORMAL(int NORMAL) {
        this.NORMAL = NORMAL;
    }

    public boolean isPlayerDark() {
        return playerDark;
    }

    public void setPlayerDark(boolean playerDark) {
        this.playerDark = playerDark;
    }
}
