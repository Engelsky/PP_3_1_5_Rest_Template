package ru.kata.resttemplate;

import org.springframework.web.client.RestTemplate;

public class Main {


    public static void main(String[] args) {

        UserApiClient client = new UserApiClient(new RestTemplate());

        client.initSession();

        StringBuilder finalCode = new StringBuilder();

        finalCode.append(client.createUser(
                new User(3L, "James", "Brown", (byte) 23)
        ));

        finalCode.append(client.updateUser(
                new User(3L, "Thomas", "Shelby", (byte) 32)
        ));

        finalCode.append(client.deleteUser(3L));

        System.out.println("Итоговый код: " + finalCode);
    }
}