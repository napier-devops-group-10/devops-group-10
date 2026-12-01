package com.napier.sem;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for REQ-18: Top N Populated Capital Cities in the World.
 */
public class Requirement18Test {

    @Test
    public void getTopCapitalCitiesInWorldNullConnectionTest() {
        Requirement18 req18 = new Requirement18(null);
        assertTrue(req18.getTopCapitalCitiesInWorld(5).isEmpty());
    }

    @Test
    public void getTopCapitalCitiesInWorldInvalidParamsTest() {
        Requirement18 req18 = new Requirement18(null);
        assertTrue(req18.getTopCapitalCitiesInWorld(0).isEmpty());
        assertTrue(req18.getTopCapitalCitiesInWorld(-3).isEmpty());
    }

    @Test
    public void printReportEmptyOrNullTest() {
        Requirement18 req18 = new Requirement18(null);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));
            req18.printReport(null, 5);
            req18.printReport(new ArrayList<>(), 5);
            assertTrue(output.toString().contains("No capital cities found."));
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void printReportValidListTest() {
        Requirement18 req18 = new Requirement18(null);
        ArrayList<City> cities = new ArrayList<>();

        City c = new City();
        c.setName("Seoul");
        c.setCountryCode("KOR");
        c.setDistrict("Seoul");
        c.setPopulation(9981619);
        cities.add(c);
        cities.add(null);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));
            req18.printReport(cities, 1);
            String printed = output.toString();
            assertTrue(printed.contains("REPORT: REQ-18 - Top 1 Populated Capital Cities in the World"));
            assertTrue(printed.contains("Seoul"));
            assertTrue(printed.contains("KOR"));
        } finally {
            System.setOut(originalOut);
        }
    }
}