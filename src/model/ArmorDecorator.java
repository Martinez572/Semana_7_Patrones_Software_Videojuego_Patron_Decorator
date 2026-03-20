package model;

// Decorador de armadura - cada pieza da bonificaciones distintas
public class ArmorDecorator extends EquipmentDecorator {
    private String pieceName;
    private String pieceType;
    private int defenseBonus;
    private int healthBonus;

    public ArmorDecorator(Hero hero, String pieceType, String pieceName, int defenseBonus, int healthBonus) {
        super(hero);
        this.pieceType = pieceType;
        this.pieceName = pieceName;
        this.defenseBonus = defenseBonus;
        this.healthBonus = healthBonus;
    }

    @Override
    public int getDefense() { return hero.getDefense() + defenseBonus; }

    @Override
    public int getHealth() { return hero.getHealth() + healthBonus; }

    @Override
    public String getDescription() {
        return hero.getDescription() + " | " + pieceType + ": " + pieceName;
    }
}