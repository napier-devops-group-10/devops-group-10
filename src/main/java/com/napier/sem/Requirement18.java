package com.napier.sem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * REQ-18: The top N populated capital cities in the world where N is provided by the user.
 */
public class Requirement18 {

    private final Connection con;

    /**
     * Constructs a Requirement18 report generator with an active database connection.
     *
     * @param con Active JDBC database connection to the world database.
     */
    public Requirement18(Connection con) {
        this.con = con;
    }

    /**
     * Retrieves the top N most populated capital cities in the world.
     *
     * @param n Number of top capital cities to retrieve (must be greater than 0).
     * @return List of City objects ordered by population descending.
     */
    public ArrayList<City> getTopCapitalCitiesInWorld(int n) {
        ArrayList<City> cities = new ArrayList<>();

        if (con == null || n <= 0) {
            System.out.println("Invalid input parameters or database connection is null.");
            return cities;
        }

        String sql = "SELECT city.Name AS Name, city.CountryCode AS CountryCode, city.District AS District, city.Population AS Population "
                + "FROM city "
                + "JOIN country ON city.ID = country.Capital "
                + "ORDER BY city.Population DESC "
                + "LIMIT ?";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, n);
            try (ResultSet rset = stmt.executeQuery()) {
                while (rset.next()) {
                    City city = new City();
                    city.setName(rset.getString("Name"));
                    city.setCountryCode(rset.getString("CountryCode"));
                    city.setDistrict(rset.getString("District"));
                    city.setPopulation(rset.getInt("Population"));
                    cities.add(city);
                }
            }
        } catch (SQLException e) {
            System.out.println("Failed to get top capital cities in world: " + e.getMessage());
        }

        return cities;
    }

    /**
     * Prints a formatted report of the top N populated capital cities in the world.
     *
     * @param cities List of capital cities to display.
     * @param n      Requested number of top capital cities.
     */
    public void printReport(ArrayList<City> cities, int n) {
        if (cities == null || cities.isEmpty()) {
            System.out.println("No capital cities found.");
            return;
        }

        System.out.println("================================================================================================================");
        System.out.println(" REPORT: REQ-18 - Top " + n + " Populated Capital Cities in the World");
        System.out.println("================================================================================================================");
        System.out.printf("%-35s %-15s %-25s %-15s%n",
                "Name", "Country Code", "District", "Population");
        System.out.println("----------------------------------------------------------------------------------------------------------------");

        for (City c : cities) {
            if (c != null) {
                System.out.printf("%-35s %-15s %-25s %,15d%n",
                        c.getName(),
                        c.getCountryCode(),
                        c.getDistrict(),
                        c.getPopulation());
            }
        }
        System.out.println("================================================================================================================");
    }
}