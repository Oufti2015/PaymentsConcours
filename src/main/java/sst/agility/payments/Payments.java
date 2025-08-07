package sst.agility.payments;

import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvValidationException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Payments {
    enum FileType {FRIDAY, SATURDAY, SUNDAY, RESERVATION}

    private final Map<String, Participant> content = new HashMap<>();

    public static void main(String[] args) {
        Payments payments = new Payments();
        String folder = "C:\\Users\\steph\\OneDrive\\Documents\\BCA\\2024\\4C\\";

        try {
            payments.parseInscriptionsFile(new File(folder + "thursday.csv"), FileType.FRIDAY);
            payments.parseInscriptionsFile(new File(folder + "saturday.csv"), FileType.SATURDAY);
            payments.parseInscriptionsFile(new File(folder + "sunday.csv"), FileType.SUNDAY);

            payments.parseReservationsFile(new File(folder + "SmarterAgility_reservations_2486.csv"));
            payments.parseReservationsFile(new File(folder + "SmarterAgility_reservations_2487.csv"));

            payments.participants().stream().sorted().forEach(System.out::println);
        } catch (CsvValidationException | IOException e) {
            e.printStackTrace();
        }
    }

    public void parseInscriptionsFile(File csvFile, Payments.FileType type) throws CsvValidationException, IOException {
        List<String[]> records = readCSVFile(csvFile);
        FirstNameSwap fns = new FirstNameSwap();
        for (String[] partRec : records) {
            if (Objects.equals(partRec[1], "id")) continue;
            String email = partRec[25];
            Participant participant;
            if (!content.containsKey(email)) {
                participant = new Participant();
                participant.setEmail(email);
                String firstName = partRec[6];
                String lastName = partRec[5];
                if (fns.needsToBeSwap(firstName + " " + lastName)) {
                    participant.setFirstName(lastName);
                    participant.setLastName(firstName);

                } else {
                    participant.setFirstName(firstName);
                    participant.setLastName(lastName);
                }
                participant.setClub(partRec[23]);
                content.put(email, participant);
            } else {
                participant = content.get(email);
            }
            switch (type) {
                case FRIDAY:
                    participant.increaseFriday();
                    break;
                case SATURDAY:
                    participant.increaseSaturday();
                    break;
                case SUNDAY:
                    participant.increaseSunday();
                    break;
            }
        }
    }

    public void parseReservationsFile(File csvFile) throws CsvValidationException, IOException {
        List<String[]> records = readCSVFile(csvFile);
        for (String[] partRec : records) {
            if (Objects.equals(partRec[0], "#")) continue;
            String email = partRec[7];
            Participant participant;
            if (!content.containsKey(email)) {
                participant = new Participant();
                participant.setEmail(email);
                String firstName = partRec[5].split(", ")[1];
                String lastName = partRec[5].split(", ")[0];
                participant.setFirstName(firstName);
                participant.setLastName(lastName);
                participant.setClub(partRec[3]);
                content.put(email, participant);
            } else {
                participant = content.get(email);
                String type = partRec[1];
                String day = partRec[2];
                Integer count = Integer.parseInt(partRec[9]);
                if (type.startsWith("Camping")) {
                    participant.setCamping(count);
                } else if (type.startsWith("Petit") && day.equals("jeu.")) {
                    participant.setThursdayBreakfast(count);
                } else if (type.startsWith("Petit") && day.equals("sam.")) {
                    participant.setSaturdayBreakfast(count);
                } else if (type.startsWith("Petit") && day.equals("dim. (1d)")) {
                    participant.setSundayBreakfast(count);
                } else if (type.contains("Dîner (2 boulettes sauce tomate,)")) {
                    participant.setFrites(count);
                } else if (type.contains("Dîner (Menu enfant: 1 boulettes)")) {
                    participant.setFritesEnfant(count);
                } else if (type.contains("Dîner")) {
                    participant.setBarbecue(count);
                }

                String comment = partRec[4];
                if (comment != null && !comment.trim().isEmpty()) {
                    participant.setComments(comment);
                }
            }

        }
    }

    public List<Participant> participants() {
        return new ArrayList<>(content.values());
    }

    private List<String[]> readCSVFile(File csvFile) throws IOException, CsvValidationException {
        List<String[]> records = new ArrayList<>();
        CSVParser parser = new CSVParserBuilder().withSeparator(';').build();
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile));
             CSVReader reader = new CSVReaderBuilder(br).withCSVParser(parser).build()) {
            String[] values;
            while ((values = reader.readNext()) != null) {
                records.add(values);
            }
        }
        return records;
    }
}
