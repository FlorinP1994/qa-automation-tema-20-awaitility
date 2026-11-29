
package com.hapifyme.api.utils;

public class DataGenerator {

    private DataGenerator() {
    }

    public static String uniqueEmail() {
        return "test_user_" + System.currentTimeMillis()
                + "@example.com";
    }

    public static String firstName() {
        return "Florin";
    }

    public static String lastName() {
        return "Tester";
    }

    public static String updatedFirstName() {
        return "FlorinUpdated";
    }

    public static String updatedLastName() {
        return "TesterUpdated";
    }

    public static String password() {
        return "Password123!";
    }
}
