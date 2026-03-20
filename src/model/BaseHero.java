package model;

// Héroe base sin equipamiento
public class BaseHero implements Hero {
    private String name;

    public BaseHero(String name) {
        this.name = name;
    }

    @Override
    public String getName() { return name; }

    @Override
    public int getAttack() { return 10; }

    @Override
    public int getDefense() { return 5; }

    @Override
    public int getHealth() { return 100; }

    @Override
    public String getDescription() { return "Héroe base sin equipamiento"; }
}