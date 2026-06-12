/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.mycompanypart3;

import java.util.Scanner;
import java.util.regex.Pattern;
import java.io.FileWriter;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;

/**
 *
 * @author Student
 */
public class MyCompanyPart3 {
    
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int userChoice;
        boolean programOn = true;
        
        System.out.println("========================================");
        System.out.println("          WELCOME TO QUICKCHAT          ");
        System.out.println("========================================");
        
        while (programOn) {
            System.out.println("\n------------- MAIN MENU -------------");
            System.out.println("|  1. Register New Account          |");
            System.out.println("|  2. Login                         |");
            System.out.println("|  3. Exit                          |");
            System.out.println("-------------------------------------");
            System.out.print("Enter your choice: ");
            
            while (!input.hasNextInt()) {
                System.out.print("Please enter 1, 2, or 3: ");
                input.next();
            }
            userChoice = input.nextInt();
            input.nextLine();
            
            if (userChoice == 1) {
                doRegistration(input);
            } else if (userChoice == 2) {
                doLogin(input);
            } else if (userChoice == 3) {
                System.out.println("\nThanks for using QuickChat. Goodbye!");
                programOn = false;
            } else {
                System.out.println("Invalid choice. Try again.");
            }
        }
        input.close();
    }
    
    private static void doRegistration(Scanner input) {
        System.out.println("\n----------- REGISTRATION -----------");
        
        System.out.print("Enter First Name: ");
        String firstName = input.nextLine();
        
        System.out.print("Enter Last Name: ");
        String lastName = input.nextLine();
        
        System.out.print("Create Username (must contain _ and max 5 characters): ");
        String userName = input.nextLine();
        
        System.out.print("Create Password (8+ chars, 1 capital, 1 number, 1 special): ");
        String passWord = input.nextLine();
        
        System.out.print("Enter Cell Number (SA format +27 then 9 digits): ");
        String cellNum = input.nextLine();
        
        String message = UserManager.registerUser(userName, passWord, firstName, lastName, cellNum);
        System.out.println("\n" + message);
    }
    
    private static void doLogin(Scanner input) {
        System.out.println("\n----------- LOGIN -----------");
        System.out.print("Username: ");
        String userName = input.nextLine();
        System.out.print("Password: ");
        String passWord = input.nextLine();
        
        String loginMsg = UserManager.getLoginMessage(userName, passWord);
        System.out.println(loginMsg);
        
        if (UserManager.checkUserLogin(userName, passWord)) {
            System.out.println("\nYou have successfully logged in!");
            System.out.println("Welcome to QuickChat.");
            
            
            Message.senderName = UserManager.getFullName();
            
            startMessaging(input);
        }
    }
    
    
    private static void startMessaging(Scanner input) {
        System.out.print("\nHow many messages would you like to send? ");
        int totalMsgs;
        try {
            totalMsgs = Integer.parseInt(input.nextLine());
            if (totalMsgs <= 0) {
                System.out.println("Please enter a positive number.");
                return;
            }
        } catch (Exception e) {
            System.out.println("Invalid input. Returning to menu.");
            return;
        }
        
        boolean messaging = true;
        int messagesDone = 0;
        
        while (messaging) {
            System.out.println("\n----------- QUICKCHAT MENU -----------");
            System.out.println("|  1. Send Messages                  |");
            System.out.println("|  2. Show recently sent messages    |");
            System.out.println("|  3. Stored Messages                |");
            System.out.println("|  4. Quit                           |");
            System.out.println("--------------------------------------");
            System.out.print("Choose option: ");
            String choice = input.nextLine();
            
            if (choice.equals("1")) {
                messagesDone = sendAllMessages(input, totalMsgs, messagesDone);
                if (messagesDone >= totalMsgs) {
                    System.out.println("\nYou have completed all " + totalMsgs + " messages!");
                    messaging = false;
                }
            } else if (choice.equals("2")) {
                System.out.println("Coming Soon.");
            } else if (choice.equals("3")) {
                
                StoredMessagesMenu.show(input);
            } else if (choice.equals("4")) {
                System.out.println("\n-------- SESSION SUMMARY --------");
                System.out.println(Message.printMessages());
                System.out.println("Total messages sent: " + Message.returnTotalMessages());
                System.out.println("\nExiting QuickChat...");
                messaging = false;
            } else {
                System.out.println("Please enter 1, 2, 3, or 4.");
            }
        }
    }
    
   
    private static int sendAllMessages(Scanner input, int needed, int alreadyDone) {
        int remaining = needed - alreadyDone;
        System.out.println("\nYou need to send " + remaining + " more message(s).");
        
        int sentCount = 0;
        
        while (sentCount < remaining) {
            sentCount++;
            int currentNum = alreadyDone + sentCount;
            System.out.println("\n========== MESSAGE " + currentNum + " of " + needed + " ==========");
            
            
            Message newMsg = new Message(currentNum, input);
            
            
            String recipientNum;
            while (true) {
                System.out.print("Enter recipient cell number (+27831234567): ");
                recipientNum = input.nextLine();
                String validation = newMsg.checkRecipientNumber(recipientNum);
                System.out.println(validation);
                if (validation.equals("Cell phone number successfully captured.")) {
                    break;
                }
            }
            newMsg.setRecipient(recipientNum);
            
           
            String msgText;
            while (true) {
                System.out.print("Enter your message (max 250 characters): ");
                msgText = input.nextLine();
                if (msgText.length() > 250) {
                    int tooLong = msgText.length() - 250;
                    System.out.println("Message exceeds 250 characters by " + tooLong + "; please reduce the size.");
                } else if (msgText.trim().isEmpty()) {
                    System.out.println("Message cannot be empty.");
                } else {
                    System.out.println("Message ready to send.");
                    break;
                }
            }
            newMsg.setMessageText(msgText);
            
            
            String msgHash = newMsg.createHash();
            
            
            System.out.println("\n--- MESSAGE DETAILS ---");
            System.out.println("Message ID generated: " + newMsg.getMessageID());
            System.out.println("Message Hash: " + msgHash);
            System.out.println("Recipient: " + newMsg.getRecipient());
            System.out.println("Message: " + newMsg.getMessageText());
            
            
            String action = newMsg.sentMessage();
            System.out.println("\n" + action);
        }
        
        System.out.println("\nSent " + sentCount + " message(s) this round!");
        return alreadyDone + sentCount;
    }
}

 

class UserManager {
    private static String storedUsername = "";
    private static String storedPassword = "";
    private static String storedFirstName = "";
    private static String storedLastName = "";
    private static String storedCell = "";
    private static boolean userRegistered = false;
    
     
    public static boolean isValidUsername(String username) {
        if (username == null || username.length() == 0) {
            return false;
        }
         
        if (username.contains("_") && username.length() <= 5) {
            return true;
        }
        return false;
    }
    
     
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        boolean hasCapital = false;
        boolean hasNumber = false;
        boolean hasSpecial = false;
        
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (c >= 'A' && c <= 'Z') {
                hasCapital = true;
            } else if (c >= '0' && c <= '9') {
                hasNumber = true;
            } else if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'))) {
                hasSpecial = true;
            }
        }
        
        if (hasCapital && hasNumber && hasSpecial) {
            return true;
        }
        return false;
    }
    
     
    public static boolean isValidCellNumber(String cell) {
        if (cell == null) {
            return false;
        }
         
        return Pattern.matches("^\\+27[0-9]{9}$", cell);
    }
    
     
    public static String registerUser(String user, String pass, String first, String last, String cell) {
        if (!isValidUsername(user)) {
            return "Registration Failed! Username must contain _ and be max 5 characters.";
        }
        if (!isValidPassword(pass)) {
            return "Registration Failed! Password needs 8+ chars, 1 capital, 1 number, 1 special character.";
        }
        if (!isValidCellNumber(cell)) {
            return "Registration Failed! Cell number must start with +27 and have 9 digits.";
        }
        
        storedUsername = user;
        storedPassword = pass;
        storedFirstName = first;
        storedLastName = last;
        storedCell = cell;
        userRegistered = true;
        
        return "Registration Successful! Welcome " + first + " " + last + "!";
    }
    
     
    public static boolean checkUserLogin(String user, String pass) {
        if (!userRegistered) {
            return false;
        }
        if (storedUsername.equals(user) && storedPassword.equals(pass)) {
            return true;
        }
        return false;
    }
    
    
    public static String getLoginMessage(String user, String pass) {
        if (checkUserLogin(user, pass)) {
            return "Welcome " + storedFirstName + " " + storedLastName + ", it is great to see you again.";
        } else {
            return "Username or password incorrect, please try again.";
        }
    }
    
     
    public static String getFullName() {
        return storedFirstName + " " + storedLastName;
    }
}

 

class Message {
     
    private String messageId;
    private int messageNumber;
    private String recipientCell;
    private String messageContent;
    private String messageHash;
    private Scanner scannerInput;
    
     
    static int totalMessagesSent = 0;
    static String senderName = "";
    
     
    static ArrayList<String> sentMessagesArray = new ArrayList<>();
    static ArrayList<String> disregardedMessages = new ArrayList<>();
    static ArrayList<String> storedMessagesArray = new ArrayList<>();
    static ArrayList<String> messageHashArray = new ArrayList<>();
    static ArrayList<String> messageIDArray = new ArrayList<>();
    
     
    public Message(int num, Scanner scan) {
        messageNumber = num;
        scannerInput = scan;
        messageId = generateMessageId();
    }
    
     
    private String generateMessageId() {
        long randomNum = (long)(Math.random() * 9000000000L) + 1000000000L;
        return String.valueOf(randomNum);
    }
    
     
    public boolean checkMessageId() {
        if (messageId.length() <= 10) {
            return true;
        }
        return false;
    }
    
     
    public String checkRecipientNumber(String cell) {
        if (cell == null || cell.length() == 0) {
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }
        if (!cell.startsWith("+")) {
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }
        if (cell.length() > 12) {
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }
        return "Cell phone number successfully captured.";
    }
    
     
    public String createHash() {
         
        String firstTwo = messageId.substring(0, 2);
        
         
        String[] wordArray = messageContent.trim().split("\\s+");
        String firstWord = wordArray[0];
        String lastWord;
        
        if (wordArray.length > 1) {
            lastWord = wordArray[wordArray.length - 1];
        } else {
            lastWord = wordArray[0];
        }
        
        
        messageHash = (firstTwo + ":" + messageNumber + ":" + firstWord + lastWord).toUpperCase();
        return messageHash;
    }
    
     
    public String sentMessage() {
         
        String entry = messageId + "\t" + messageHash + "\t" + recipientCell + "\t" + messageContent + "\t" + senderName;
        
        System.out.println("\nWhat would you like to do?");
        System.out.println("1) Send Message");
        System.out.println("2) Disregard Message");
        System.out.println("3) Store Message to send later");
        System.out.print("Enter your choice: ");
        
        String userChoice = scannerInput.nextLine();
        
        if (userChoice.equals("1")) {
            totalMessagesSent++;
            sentMessagesArray.add(entry);
            messageHashArray.add(messageHash);
            messageIDArray.add(messageId);
            return "Message successfully sent.";
        } else if (userChoice.equals("2")) {
            disregardedMessages.add(entry);
            return "Press 0 to delete the message.";
        } else if (userChoice.equals("3")) {
            storeMessageToFile();
            storedMessagesArray.add(entry);
            messageHashArray.add(messageHash);
            messageIDArray.add(messageId);
            return "Message successfully stored.";
        } else {
            return "Invalid choice. Message not processed.";
        }
    }
    
     
    private void storeMessageToFile() {
        String jsonFormat = "{\n";
        jsonFormat = jsonFormat + "  \"messageID\": \"" + messageId + "\",\n";
        jsonFormat = jsonFormat + "  \"messageNumber\": " + messageNumber + ",\n";
        jsonFormat = jsonFormat + "  \"sender\": \"" + senderName + "\",\n";
        jsonFormat = jsonFormat + "  \"recipient\": \"" + recipientCell + "\",\n";
        jsonFormat = jsonFormat + "  \"message\": \"" + messageContent + "\",\n";
        jsonFormat = jsonFormat + "  \"hash\": \"" + messageHash + "\"\n";
        jsonFormat = jsonFormat + "},\n";
        
        try (FileWriter fileWriter = new FileWriter("stored_messages.json", true)) {
            fileWriter.write(jsonFormat);
            System.out.println("Message saved to stored_messages.json");
        } catch (IOException error) {
            System.out.println("Error saving message: " + error.getMessage());
        }
    }
    
     
    public static void loadStoredMessagesFromFile() {
        storedMessagesArray.clear();
        File file = new File("stored_messages.json");
        if (!file.exists()) {
            System.out.println("No stored messages file found.");
            return;
        }
        
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            String id = "", hash = "", recip = "", msg = "", sender = "";
            
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.contains("\"messageID\"")) {
                    id = getJsonValue(line);
                } else if (line.contains("\"sender\"")) {
                    sender = getJsonValue(line);
                } else if (line.contains("\"recipient\"")) {
                    recip = getJsonValue(line);
                } else if (line.contains("\"message\"")) {
                    msg = getJsonValue(line);
                } else if (line.contains("\"hash\"")) {
                    hash = getJsonValue(line);
                } else if (line.startsWith("}") && !id.isEmpty()) {
                     
                    storedMessagesArray.add(id + "\t" + hash + "\t" + recip + "\t" + msg + "\t" + sender);
                    if (!messageIDArray.contains(id)) {
                        messageIDArray.add(id);
                    }
                    if (!messageHashArray.contains(hash)) {
                        messageHashArray.add(hash);
                    }
                     
                    id = ""; hash = ""; recip = ""; msg = ""; sender = "";
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }
    
    
    private static String getJsonValue(String line) {
        
        int firstQuote = line.indexOf('"');
        int secondQuote = line.indexOf('"', firstQuote + 1);
        int colonPos = line.indexOf(':', secondQuote);
        if (colonPos < 0) return "";
        
        String value = line.substring(colonPos + 1).trim();
        if (value.endsWith(",")) {
            value = value.substring(0, value.length() - 1).trim();
        }
        if (value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
    
     
    public static String displayStoredSenderRecipient() {
        if (storedMessagesArray.isEmpty()) {
            return "No stored messages found.";
        }
        String result = "\n--- STORED MESSAGES: SENDER & RECIPIENT ---\n";
        for (int i = 0; i < storedMessagesArray.size(); i++) {
            String[] parts = storedMessagesArray.get(i).split("\t", -1);
            String theSender = (parts.length > 4 && !parts[4].isEmpty()) ? parts[4] : senderName;
            result = result + "Sender: " + theSender + "  |  Recipient: " + parts[2] + "\n";
        }
        return result;
    }
    
    
    public static String getLongestMessage() {
        String longest = "";
        
         
        for (int i = 0; i < sentMessagesArray.size(); i++) {
            String[] parts = sentMessagesArray.get(i).split("\t", -1);
            String text = parts.length > 3 ? parts[3] : "";
            if (text.length() > longest.length()) {
                longest = text;
            }
        }
        for (int i = 0; i < storedMessagesArray.size(); i++) {
            String[] parts = storedMessagesArray.get(i).split("\t", -1);
            String text = parts.length > 3 ? parts[3] : "";
            if (text.length() > longest.length()) {
                longest = text;
            }
        }
        for (int i = 0; i < disregardedMessages.size(); i++) {
            String[] parts = disregardedMessages.get(i).split("\t", -1);
            String text = parts.length > 3 ? parts[3] : "";
            if (text.length() > longest.length()) {
                longest = text;
            }
        }
        
        if (longest.isEmpty()) {
            return "No messages found.";
        }
        return longest;
    }
    
    
    public static String searchMessageByID(String searchID) {
         
        for (int i = 0; i < sentMessagesArray.size(); i++) {
            String[] parts = sentMessagesArray.get(i).split("\t", -1);
            if (parts[0].equals(searchID)) {
                return "Recipient: " + parts[2] + "\nMessage: " + parts[3];
            }
        }
         
        for (int i = 0; i < storedMessagesArray.size(); i++) {
            String[] parts = storedMessagesArray.get(i).split("\t", -1);
            if (parts[0].equals(searchID)) {
                return "Recipient: " + parts[2] + "\nMessage: " + parts[3];
            }
        }
        return "Message ID not found.";
    }
    
     
    public static String searchMessagesByRecipient(String searchRecipient) {
        String result = "";
        
        for (int i = 0; i < sentMessagesArray.size(); i++) {
            String[] parts = sentMessagesArray.get(i).split("\t", -1);
            if (parts[2].equals(searchRecipient)) {
                result = result + parts[3] + "\n";
            }
        }
        for (int i = 0; i < storedMessagesArray.size(); i++) {
            String[] parts = storedMessagesArray.get(i).split("\t", -1);
            if (parts[2].equals(searchRecipient)) {
                result = result + parts[3] + "\n";
            }
        }
        
        if (result.isEmpty()) {
            return "No messages found for this recipient.";
        }
        return result.trim();
    }
    
    
    public static String deleteMessageByHash(String hash) {
         
        for (int i = 0; i < storedMessagesArray.size(); i++) {
            String[] parts = storedMessagesArray.get(i).split("\t", -1);
            if (parts[1].equalsIgnoreCase(hash)) {
                String deletedText = parts[3];
                storedMessagesArray.remove(i);
                messageHashArray.remove(parts[1]);
                return "Message: \"" + deletedText + "\" successfully deleted.";
            }
        }
         
        for (int i = 0; i < sentMessagesArray.size(); i++) {
            String[] parts = sentMessagesArray.get(i).split("\t", -1);
            if (parts[1].equalsIgnoreCase(hash)) {
                String deletedText = parts[3];
                sentMessagesArray.remove(i);
                messageHashArray.remove(parts[1]);
                return "Message: \"" + deletedText + "\" successfully deleted.";
            }
        }
        return "Message hash not found.";
    }
    
     
    public static String displayFullReport() {
        if (sentMessagesArray.isEmpty() && storedMessagesArray.isEmpty()) {
            return "No messages to display.";
        }
        
        String result = "\n========== FULL MESSAGE REPORT ==========\n";
        
         
        for (int i = 0; i < sentMessagesArray.size(); i++) {
            String[] parts = sentMessagesArray.get(i).split("\t", -1);
            result = result + "Hash      : " + parts[1] + "\n";
            result = result + "Recipient : " + parts[2] + "\n";
            result = result + "Message   : " + parts[3] + "\n";
            result = result + "------------------------------------------\n";
        }
        
       
        for (int i = 0; i < storedMessagesArray.size(); i++) {
            String[] parts = storedMessagesArray.get(i).split("\t", -1);
            result = result + "Hash      : " + parts[1] + "\n";
            result = result + "Recipient : " + parts[2] + "\n";
            result = result + "Message   : " + parts[3] + "\n";
            result = result + "------------------------------------------\n";
        }
        
        return result;
    }
    
    
    public static String printMessages() {
        if (sentMessagesArray.isEmpty()) {
            return "No messages were sent this session.";
        }
        String result = "\n===== ALL SENT MESSAGES =====\n";
        for (int i = 0; i < sentMessagesArray.size(); i++) {
            String[] parts = sentMessagesArray.get(i).split("\t", -1);
            result = result + "ID: " + parts[0] + "  |  Hash: " + parts[1] + "  |  To: " + parts[2] + "  |  Msg: " + parts[3] + "\n";
        }
        return result;
    }
    
    
    public static int returnTotalMessages() {
        return totalMessagesSent;
    }
    
    
    public void setRecipient(String recip) {
        recipientCell = recip;
    }
    
    public void setMessageText(String text) {
        messageContent = text;
    }
    
    
    public String getMessageID() {
        return messageId;
    }
    
    public String getRecipient() {
        return recipientCell;
    }
    
    public String getMessageText() {
        return messageContent;
    }
    
    public String getMessageHash() {
        return messageHash;
    }
}

  

class StoredMessagesMenu {
    
    static void show(Scanner scanner) {
        
        Message.loadStoredMessagesFromFile();
        boolean inMenu = true;
        
        while (inMenu) {
            System.out.println("\n--- STORED MESSAGES MENU ---");
            System.out.println("a) Show sender & recipient of stored messages");
            System.out.println("b) Find the longest message");
            System.out.println("c) Search for a message by ID");
            System.out.println("d) Search for messages by recipient");
            System.out.println("e) Delete a message by hash");
            System.out.println("f) View full message report");
            System.out.println("q) Go back to QuickChat menu");
            System.out.print("Choose an option: ");
            
            String choice = scanner.nextLine().toLowerCase().trim();
            
            if (choice.equals("a")) {
                System.out.println(Message.displayStoredSenderRecipient());
            } else if (choice.equals("b")) {
                System.out.println("Longest message: " + Message.getLongestMessage());
            } else if (choice.equals("c")) {
                System.out.print("Enter the message ID to search for: ");
                String idToFind = scanner.nextLine().trim();
                System.out.println(Message.searchMessageByID(idToFind));
            } else if (choice.equals("d")) {
                System.out.print("Enter the recipient cell number: ");
                String recipientToFind = scanner.nextLine().trim();
                System.out.println(Message.searchMessagesByRecipient(recipientToFind));
            } else if (choice.equals("e")) {
                System.out.print("Enter the message hash to delete: ");
                String hashToDelete = scanner.nextLine().trim();
                System.out.println(Message.deleteMessageByHash(hashToDelete));
            } else if (choice.equals("f")) {
                System.out.println(Message.displayFullReport());
            } else if (choice.equals("q")) {
                inMenu = false;
                System.out.println("Returning to QuickChat menu...");
            } else {
                System.out.println("Invalid choice. Please enter a-f or q.");
            }
        }
    }
}
