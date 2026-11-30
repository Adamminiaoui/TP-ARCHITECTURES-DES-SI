package tn.esprit.autoloc.sonardemo;

import lombok.extern.slf4j.Slf4j;

import java.util.stream.IntStream;

/** Exemples de complexité refactorisés pour l'atelier SonarQube. */
@Slf4j
public final class ComplexityExamples {

    private ComplexityExamples() {
    }

    public static void afficherEntete(String entete) {
        log.info("{}", entete);
    }

    public static void afficherErreur(String message) {
        log.error("{}", message);
    }

    public static int scenario01(int value) {
        return compter(value, 101);
    }

    public static int scenario02(int value) {
        return compter(value, 201);
    }

    public static int scenario03(int value) {
        return compter(value, 301);
    }

    public static int scenario04(int value) {
        return compter(value, 401);
    }

    public static int scenario05(int value) {
        return compter(value, 501);
    }

    public static int scenario06(int value) {
        return compter(value, 601);
    }

    public static int scenario07(int value) {
        return compter(value, 701);
    }

    public static int scenario08(int value) {
        return compter(value, 801);
    }

    public static int scenario09(int value) {
        return compter(value, 901);
    }

    public static int scenario10(int value) {
        return compter(value, 1001);
    }

    public static int scenario11(int value) {
        return compter(value, 1101);
    }

    public static int scenario12(int value) {
        return compter(value, 1201);
    }

    public static int scenario13(int value) {
        return compter(value, 1301);
    }

    public static int scenario14(int value) {
        return compter(value, 1401);
    }

    public static int scenario15(int value) {
        return compter(value, 1501);
    }

    public static int scenario16(int value) {
        return compter(value, 1601);
    }

    public static int scenario17(int value) {
        return compter(value, 1701);
    }

    public static int scenario18(int value) {
        return compter(value, 1801);
    }

    public static int scenario19(int value) {
        return compter(value, 1901);
    }

    public static int scenario20(int value) {
        return compter(value, 2001);
    }

    public static int scenario21(int value) {
        return compter(value, 2101);
    }

    public static int scenario22(int value) {
        return compter(value, 2201);
    }

    public static int scenario23(int value) {
        return compter(value, 2301);
    }

    public static int scenario24(int value) {
        return compter(value, 2401);
    }

    public static int scenario25(int value) {
        return compter(value, 2501);
    }

    private static int compter(int value, int debut) {
        return (int) IntStream.rangeClosed(debut, debut + 15)
                .filter(seuil -> value > seuil)
                .count();
    }
}
