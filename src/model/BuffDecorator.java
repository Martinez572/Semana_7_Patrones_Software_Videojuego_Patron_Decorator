package model;

// Decorador de buff temporal - multiplica todas las estadísticas
public class BuffDecorator extends EquipmentDecorator {
    private String buffName;

    public BuffDecorator(Hero hero, String buffName) {
        super(hero);
        this.buffName = buffName;
    }

    @Override
    public int getAttack() { return (int)(hero.getAttack() * 1.5); }

    @Override
    public int getDefense() { return (int)(hero.getDefense() * 1.5); }

    @Override
    public int getHealth() { return (int)(hero.getHealth() * 1.2); }

    @Override
    public String getDescription() {
        return hero.getDescription() + " | Buff: " + buffName;
    }
}