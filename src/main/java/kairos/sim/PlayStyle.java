package kairos.sim;

import kairos.combat.Tactic;

import java.util.function.Supplier;

enum PlayStyle {
    ATTENTIVE("sim.player.attentive", true, SimulatedPlayer::new),
    MASHER("sim.player.masher", true, ButtonMasher::new),
    CARELESS("sim.player.careless", false, ButtonMasher::new);

    private final String nameKey;
    private final boolean careful;
    private final Supplier<Tactic> tactic;

    PlayStyle(String nameKey, boolean careful, Supplier<Tactic> tactic) {
        this.nameKey = nameKey;
        this.careful = careful;
        this.tactic = tactic;
    }

    String nameKey() {
        return nameKey;
    }

    boolean careful() {
        return careful;
    }

    Tactic tactic() {
        return tactic.get();
    }
}
