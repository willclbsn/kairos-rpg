package kairos.content;

public sealed interface Equipment extends Loot permits Weapon, Armor {

    Tier tier();

    String nameKey();

    int price();
}
