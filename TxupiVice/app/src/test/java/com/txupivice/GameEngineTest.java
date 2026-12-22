package com.txupivice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.txupivice.data.Dex;
import com.txupivice.data.DexLoader;
import com.txupivice.data.Evolution;
import com.txupivice.data.FormDef;
import com.txupivice.data.GameState;
import com.txupivice.data.Pet;
import com.txupivice.data.StatType;
import com.txupivice.data.Stats;
import com.txupivice.game.BattleEngine;
import com.txupivice.game.BattleState;
import com.txupivice.game.Food;
import com.txupivice.game.FriendCode;
import com.txupivice.game.GameEngine;
import com.txupivice.game.GameEvent;
import com.txupivice.game.Move;
import com.txupivice.game.Outcome;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameEngineTest {
    private Dex dex;

    @Before
    public void setUp() throws Exception {
        String json = new String(Files.readAllBytes(Paths.get("src/main/assets/txupis.json")), StandardCharsets.UTF_8);
        dex = DexLoader.parse(json);
    }

    @Test
    public void dexIsConsistent() {
        assertEquals(3, dex.lines.size());
        for (FormDef f : dex.forms.values()) {
            for (Evolution e : f.evolutions) {
                assertTrue(f.id + " -> " + e.to + " no existe", dex.hasForm(e.to));
                assertEquals(f.id + " -> " + e.to + " debe ser la etapa siguiente", f.stage + 1, dex.form(e.to).stage);
            }
            if (f.stage < 4) {
                assertTrue(f.id + " necesita una evolución por defecto al final",
                        !f.evolutions.isEmpty() && f.evolutions.get(f.evolutions.size() - 1).requirement.isEmpty());
            }
        }
    }

    @Test
    public void eggHatchesAfterOneMinute() {
        GameState gs = new GameState();
        gs.pet = GameEngine.newPet(dex.line("txupiko"));
        gs.lastUpdate = 0;
        List<GameEvent> events = new ArrayList<>();
        GameEngine.catchUp(gs, dex, 61_000, events);
        assertEquals("txupiko_bebe", gs.pet.formId);
        assertTrue(gs.discovered.contains("txupiko_bebe"));
        assertEquals(GameEvent.Type.EVOLVED, events.get(0).type);
    }

    private Pet rookie(Stats s, int mistakes) {
        Pet p = new Pet("txupiko", "txupiko_novato");
        p.stats = s;
        p.careMistakes = mistakes;
        return p;
    }

    @Test
    public void rookieBranchesByDominantStat() {
        FormDef r = dex.form("txupiko_novato");
        assertEquals("txupiko_veloz", GameEngine.chooseEvolution(rookie(new Stats(5, 5, 40, 5), 0), r, dex).id);
        assertEquals("txupiko_listo", GameEngine.chooseEvolution(rookie(new Stats(5, 5, 5, 40), 0), r, dex).id);
        assertEquals("txupiko_fuerte", GameEngine.chooseEvolution(rookie(new Stats(5, 40, 5, 5), 0), r, dex).id);
        assertEquals("txupiko_gamberro", GameEngine.chooseEvolution(rookie(new Stats(40, 5, 5, 5), 5), r, dex).id);
        assertEquals("txupiko_gamberro", GameEngine.chooseEvolution(rookie(new Stats(2, 2, 2, 2), 0), r, dex).id);
    }

    @Test
    public void ignoringHungerCausesCareMistake() {
        Pet p = new Pet("txupiko", "txupiko_novato");
        p.hunger = 0;
        List<GameEvent> events = new ArrayList<>();
        for (int i = 0; i <= GameEngine.CALL_TIMEOUT; i++) GameEngine.advanceMinute(p, dex, events);
        assertEquals(1, p.careMistakes);
        assertTrue(p.isCalling());
        GameEngine.feed(p, dex, Food.COMIDA);
        assertTrue(!p.isCalling());
    }

    @Test
    public void trainingRaisesStatAndSpendsEnergy() {
        Pet p = new Pet("txupiko", "txupiko_novato");
        p.energy = 2;
        Outcome o = GameEngine.train(p, dex, StatType.VELOCIDAD, 3);
        assertTrue(o.ok);
        assertEquals(GameEngine.trainingGain(2, 3), p.stats.velocidad);
        assertEquals(1, p.energy);
    }

    @Test
    public void cannotTrainWithoutEnergy() {
        Pet p = new Pet("txupiko", "txupiko_novato");
        p.energy = 0;
        Outcome o = GameEngine.train(p, dex, StatType.FUERZA, 3);
        assertTrue(!o.ok);
        assertEquals(0, p.stats.fuerza);
    }

    @Test
    public void battlesAlwaysEnd() {
        Random rng = new Random(42);
        Pet p = rookie(new Stats(20, 20, 20, 20), 0);
        for (int n = 0; n < 50; n++) {
            BattleState b = new BattleState(BattleEngine.fighter(dex.form(p.formId), "Yo", p.stats),
                    BattleEngine.randomEnemy(dex, p, rng), false);
            int rounds = 0;
            while (!b.finished && rounds < 200) {
                Move m = b.player.charge >= 3 ? Move.ESPECIAL : Move.NORMAL[rng.nextInt(3)];
                BattleEngine.round(b, m, rng);
                rounds++;
            }
            assertTrue("El combate no termina", b.finished);
        }
    }

    @Test
    public void friendCodeRoundTrip() {
        Pet p = new Pet("txupon", "txupon_veloz");
        p.stats = new Stats(10, 20, 30, 40);
        String code = FriendCode.encode("Ane", p);
        FriendCode.FriendTxupi f = FriendCode.decode("Mira mi Txupi: " + code + " ¡a ver si me ganas!", dex);
        assertNotNull(f);
        assertEquals("txupon_veloz", f.formId);
        assertEquals(new Stats(10, 20, 30, 40), f.stats);
        assertEquals("Ane", f.owner);
    }

    @Test
    public void saveRoundTrip() throws Exception {
        GameState gs = new GameState();
        gs.pet = new Pet("txupeta", "txupeta_bebe");
        gs.pet.stats = new Stats(1, 2, 3, 4);
        gs.pet.poop = 2;
        gs.discovered.add("txupeta_huevo");
        String json = gs.toJson().toString();
        GameState back = GameState.fromJson(new JSONObject(json));
        assertEquals(json, back.toJson().toString());
    }
}
