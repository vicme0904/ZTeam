package zteam.characters.player;
import zteam.characters.GameCharacter;

/** Represents a playable archer with a double-shot special ability. */
public class archer extends GameCharacter {

    //Constructor
    /**
     * Creates an archer with fixed attributes and full health.
     *
     * @param name the archer's name
     * @throws IllegalArgumentException if the name is null or blank
     */
    public archer(String name){
        super(name, 100, 20, 10);
    }

    /**
     * Attacks twice, if the target survives the first shot.
     *
     * @param target the character receiving the shots
     * @return the total health actually removed from the target
     * @throws IllegalArgumentException if the target is null or this archer
     * @throws IllegalStateException if either character is defeated
     */
    @Override
    public int useSpecialAbility(GameCharacter target) {
        if (target == null) {
            throw new IllegalArgumentException("The special ability must have a target.");
        }
        if (target == this) {
            throw new IllegalArgumentException("Archer cannot attack itself.");
        }
        if (!isAlive()) {
            throw new IllegalStateException( "Defeated characters cannot use abilities.");
        }

        int totalDamage = attack(target);

        if (target.isAlive()) {
            totalDamage += attack(target);
        }

        return totalDamage;
    }

}
