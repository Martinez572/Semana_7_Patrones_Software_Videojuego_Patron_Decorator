package model;

// Decorador de poder mágico - aumenta ataque y defensa
public class PowerDecorator extends EquipmentDecorator {
    private String powerName;

    public PowerDecorator(Hero hero, String powerName) {
        super(hero);
        this.powerName = powerName;
    }

    @Override
    public int getAttack() { return hero.getAttack() + 15; }

    @Override
    public int getDefense() { return hero.getDefense() + 8; }

    @Override
    public String getDescription() {
        return hero.getDescription() + " | Poder: " + powerName;
    }
}