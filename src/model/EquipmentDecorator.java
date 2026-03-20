package model;

// Decorador abstracto - envuelve a cualquier Hero
public abstract class EquipmentDecorator implements Hero {
    protected Hero hero; // el héroe que estamos decorando

    public EquipmentDecorator(Hero hero) {
        this.hero = hero;
    }

    @Override
    public String getName() { return hero.getName(); }

    @Override
    public int getAttack() { return hero.getAttack(); }

    @Override
    public int getDefense() { return hero.getDefense(); }

    @Override
    public int getHealth() { return hero.getHealth(); }

    @Override
    public String getDescription() { return hero.getDescription(); }
}