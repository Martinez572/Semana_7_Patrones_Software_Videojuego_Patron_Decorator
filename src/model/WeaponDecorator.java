package model;

// Decorador de arma - aumenta ataque
public class WeaponDecorator extends EquipmentDecorator {
    private String weaponName;
    private int attackBonus;

    public WeaponDecorator(Hero hero, String weaponName, int attackBonus) {
        super(hero);
        this.weaponName = weaponName;
        this.attackBonus = attackBonus;
    }

    @Override
    public int getAttack() { return hero.getAttack() + attackBonus; }

    @Override
    public String getDescription() {
        return hero.getDescription() + " | Arma: " + weaponName;
    }
}