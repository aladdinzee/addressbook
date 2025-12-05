package com.aadin.addressbook.service;

import com.aadin.addressbook.model.Contact;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ContactManager {
    private List<Contact> contacts = new ArrayList<>();
    private File dataFile = new File("contacts.txt");
    private int nextId = 1;

    public ContactManager() {
        loadFromFile();
        updateNextId();
    }

    private void updateNextId() {
        int max = 0;
        for (Contact c : contacts) {
            if (c.getId() > max) max = c.getId();
        }
        nextId = max + 1;
    }

    private void loadFromFile() {
        contacts.clear();
        if (!dataFile.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                contacts.add(Contact.fromFileLine(line));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(dataFile))) {
            for (Contact c : contacts) {
                bw.write(c.toFileLine());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Contact addContact(String name, String phone, String email) {
        Contact c = new Contact(nextId++, name, phone, email);
        contacts.add(c);
        saveToFile();
        return c;
    }

    public List<Contact> getAllContacts() {
        return new ArrayList<>(contacts);
    }

    public boolean updateContact(int id, String name, String phone, String email) {
        for (Contact c : contacts) {
            if (c.getId() == id) {
                c.setName(name);
                c.setPhone(phone);
                c.setEmail(email);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public boolean deleteContact(int id) {
        boolean removed = contacts.removeIf(c -> c.getId() == id);
        if (removed) saveToFile();
        return removed;
    }
}
