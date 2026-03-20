package model;

// Interfaz principal - todos los héroes y decoradores la implementan
public interface Hero {
    String getName();
    int getAttack();
    int getDefense();
    int getHealth();
    String getDescription();
}